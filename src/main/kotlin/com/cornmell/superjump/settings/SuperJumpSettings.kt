package com.cornmell.superjump.settings

import com.cornmell.superjump.model.Jumper
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.SerializablePersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.diagnostic.thisLogger
import kotlinx.serialization.Serializable

@Service
@State(
    name = "com.cornmell.superjump.SuperJumpSettings",
    storages = [Storage("superJump.xml")],
)
class SuperJumpSettings : SerializablePersistentStateComponent<SuperJumpSettings.State>(State(version = CURRENT_VERSION)) {
    @Serializable
    data class State(
        val jumpers: List<JumperState> = defaultJumpers(),
        val version: Int = 0, // 0 = state saved before versioning existed
        val fallbackToGit: Boolean = true,
    )

    @Volatile
    private var compiled: Pair<List<JumperState>, List<Jumper>>? = null

    val jumpers: List<JumperState>
        get() = state.jumpers

    val fallbackToGit: Boolean
        get() = state.fallbackToGit

    fun updateFallbackToGit(value: Boolean) {
        updateState { it.copy(fallbackToGit = value) }
    }

    fun updateJumpers(jumpers: List<JumperState>) {
        updateState {
            it.copy(jumpers = jumpers.toList(), version = CURRENT_VERSION)
        }
    }

    override fun loadState(state: State) {
        super.loadState(migrate(state))
    }

    /** Compiled jumpers, rebuilt only when the persisted list instance changes. */
    fun runtimeJumpers(): List<Jumper> {
        val source = state.jumpers
        compiled?.takeIf { it.first === source }?.let { return it.second }

        return toRuntimeJumpers(source).also { compiled = source to it }
    }

    companion object {
        private const val CURRENT_VERSION = 3

        private val defaultRuntime: List<Jumper> by lazy { toRuntimeJumpers(defaultJumpers()) }

        /** Jumpers for the running IDE, or the defaults when no IDE application exists (e.g. plain unit tests). */
        fun currentRuntimeJumpers(): List<Jumper> =
            if (ApplicationManager.getApplication() == null) {
                defaultRuntime
            } else {
                getInstance().runtimeJumpers()
            }

        /** Jumpers whose regexes do not compile are skipped rather than breaking every jump. */
        private fun toRuntimeJumpers(jumpers: List<JumperState>): List<Jumper> =
            jumpers.mapNotNull { jumper ->
                runCatching {
                    Jumper(
                        enabled = jumper.enabled,
                        name = jumper.name,
                        regex = Regex(jumper.regex),
                        url = jumper.url,
                        fileRegex =
                            jumper.fileRegex
                                ?.takeIf { it.isNotBlank() }
                                ?.let(::Regex),
                    )
                }.getOrNull()
            }

        /** Add one step per version here when defaults change. */
        private fun migrate(state: State): State {
            val jumpers =
                buildList {
                    var migrated = state.jumpers

                    if (state.version < 2) {
                        migrated = listOf("IP Address", "MAC Address").fold(migrated) { current, name ->
                            addNewJumper(current, name)
                        }
                        thisLogger().info("Migrating SuperJumpSettings to version 2: adding IP Address and MAC Address jumpers")
                    }

                    if (state.version < 3) {
                        migrated = listOf(
                            "Latitude and Longitude",
                            "Latitude and Longitude Degrees",
                            "Latitude and Longitude D/M",
                            "Latitude and Longitude D/M/S",
                            "Latitude and Longitude DMS",
                            "Latitude and Longitude Symbol DM",
                            "Latitude and Longitude Symbol DMS",
                            "UK Postcode",
                            "US ZIP Code",
                        ).fold(migrated) { current, name ->
                            addNewJumper(current, name)
                        }

                        thisLogger().info("Migrating SuperJumpSettings to version 3: adding latitude and longitude jumpers")
                    }

                    addAll(migrated)
                }

            return state.copy(jumpers = jumpers, version = CURRENT_VERSION)
        }

        internal fun addNewJumper(jumpers: List<JumperState>, name: String): List<JumperState> {
            if (jumpers.any { it.name.equals(name, ignoreCase = true) }) {
                return jumpers
            }

            val newJumper = defaultJumpers().first { it.name.equals(name, ignoreCase = true) }
            val insertionIndex = (jumpers.size - 1).coerceAtLeast(0)
            return buildList {
                addAll(jumpers.take(insertionIndex))
                add(newJumper)
                addAll(jumpers.drop(insertionIndex))
            }
        }

        fun getInstance(): SuperJumpSettings =
            ApplicationManager
                .getApplication()
                .getService(SuperJumpSettings::class.java)

        fun defaultJumpers(): List<JumperState> =
            listOf(
                JumperState(
                    enabled = true,
                    name = "URL",
                    regex = """(?i).*?(https?://[^\s<>"']+).*""",
                    url = $$"$1",
                ),
                JumperState(
                    enabled = true,
                    name = "Docker Hub Image",
                    regex = """(?i)^FROM\s+([a-z0-9._-]+)""",
                    url = $$"https://hub.docker.com/_/$1",
                    fileRegex = """(^|/)Dockerfile$""",
                ),
                JumperState(
                    enabled = true,
                    name = "CVE",
                    regex = """(?i)\b(CVE-\d{4}-\d{4,})\b""",
                    url = $$"https://ossindex.sonatype.org/vulnerability/$1",
                ),
                JumperState(
                    enabled = true,
                    name = "Gradle Coordinate",
                    regex = """([0-9A-Za-z-_\.]+):([0-9A-Za-z-_\.]+):([0-9A-Za-z-_\.]+)""",
                    url = $$"https://central.sonatype.com/artifact/$1/$2/$3",
                    fileRegex = """(^|/)(build.gradle|build.gradle.groovy|build.gradle.kts|settings.gradle|settings.gradle.groovy|settings.gradle.kts|groovy)$""",
                ),
                JumperState(
                    enabled = true,
                    name = "Gradle Coordinate No Version",
                    regex = """([0-9A-Za-z-_\.]+):([0-9A-Za-z-_\.]+)""",
                    url = $$"https://central.sonatype.com/artifact/$1/$2",
                    fileRegex = """(^|/)(build.gradle|build.gradle.groovy|build.gradle.kts|settings.gradle|settings.gradle.groovy|settings.gradle.kts|groovy)$""",
                ),
                JumperState(
                    enabled = true,
                    name = "Colour",
                    regex = """(?<![0-9A-Za-z])#?([0-9a-fA-F]{6})(?![0-9A-Za-z])""",
                    url = $$"https://www.colorhexa.com/$1",
                ),
                JumperState(
                    enabled = true,
                    name = "Jira Key",
                    regex = """([A-Z]{2,6}-[0-9]{2,7})""",
                    url = $$"https://somecompanyname.atlassian.net/browse/$1",
                ),
                JumperState(
                    enabled = true,
                    name = "Repository",
                    regex = """(?<![A-Za-z0-9_.-])([A-Za-z0-9][A-Za-z0-9_.-]*/[A-Za-z0-9_.-]+)""",
                    url = $$"https://github.com/$1",
                ),
                JumperState(
                    enabled = true,
                    name = "IP Address",
                    regex = """(?<![0-9A-Za-z.])((?:25[0-5]|2[0-4][0-9]|1?[0-9]{1,2})(?:\.(?:25[0-5]|2[0-4][0-9]|1?[0-9]{1,2})){3})(?![0-9A-Za-z.])""",
                    url = $$"https://whatismyipaddress.com/ip/$1",
                ),
                JumperState(
                    enabled = true,
                    name = "MAC Address",
                    regex = """(?<![0-9A-Fa-f])((?:[0-9A-Fa-f]{2}[:-]){5}[0-9A-Fa-f]{2}|(?:[0-9A-Fa-f]{4}\.){2}[0-9A-Fa-f]{4})(?![0-9A-Fa-f])""",
                    url = $$"https://maclookup.app/search/result?mac=$1",
                ),
                JumperState(
                    enabled = true,
                    name = "UK Postcode",
                    regex = """(?i)\b((?:GIR ?0AA|(?:(?:[A-PR-UWYZ][0-9][0-9]?|[A-PR-UWYZ][A-HK-Y][0-9][0-9]?|[A-PR-UWYZ][0-9][A-HJKSTUW]|[A-PR-UWYZ][A-HK-Y][0-9][ABEHMNPRVWXY])) ?[0-9][ABD-HJLNP-UW-Z]{2}))\b""",
                    url = $$"https://www.google.com/maps?q=$1",
                ),
                JumperState(
                    enabled = true,
                    name = "US ZIP Code",
                    regex = """(?<![0-9])([0-9]{5}(?:-[0-9]{4})?)(?![0-9])""",
                    url = $$"https://www.google.com/maps/search/?api=1&query=$1%2C+USA",
                ),
                JumperState(
                    enabled = true,
                    name = "Latitude and Longitude",
                    regex = """(?<![\d.])([+-]?(?:(?:[0-8]?[0-9]|90)(?:\.[0-9]+)?))\s*(?:,\s*|\s+)([+-]?(?:(?:[0-9]{1,2}|1[0-7][0-9]|180)(?:\.[0-9]+)?))(?![\d.])""",
                    url = $$"https://www.google.com/maps?q=$1,$2",
                ),
                JumperState(
                    enabled = true,
                    name = "Latitude and Longitude Degrees",
                    regex = """(?<![A-Za-z0-9])((?:[0-8]?[0-9]|90)(?:\.[0-9]+)?)[°\s]+([NnSs])\s*,?\s*((?:[0-9]{1,2}|1[0-7][0-9]|180)(?:\.[0-9]+)?)[°\s]+([EeWw])(?![A-Za-z0-9])""",
                    url = $$"https://www.google.com/maps?q=$1%C2%B0%20$2,%20$3%C2%B0%20$4",
                ),
                JumperState(
                    enabled = true,
                    name = "Latitude and Longitude Symbol DM",
                    regex = """(?<![A-Za-z0-9])((?:[0-8]?[0-9]|90)°\s*(?:[0-5]?[0-9])['′]\s*[NnSs])\s*,?\s*((?:[0-9]{1,2}|1[0-7][0-9]|180)°\s*(?:[0-5]?[0-9])['′]\s*[EeWw])(?![A-Za-z0-9])""",
                    url = $$"https://www.google.com/maps?q=$1,$2",
                ),
                JumperState(
                    enabled = true,
                    name = "Latitude and Longitude Symbol DMS",
                    regex = """(?<![A-Za-z0-9])((?:[0-8]?[0-9]|90)°\s*(?:[0-5]?[0-9])['′]\s*(?:[0-5]?[0-9](?:\.[0-9]+)?)[\"″]\s*[NnSs])\s*,?\s*((?:[0-9]{1,2}|1[0-7][0-9]|180)°\s*(?:[0-5]?[0-9])['′]\s*(?:[0-5]?[0-9](?:\.[0-9]+)?)[\"″]\s*[EeWw])(?![A-Za-z0-9])""",
                    url = $$"https://www.google.com/maps?q=$1,$2",
                ),
                JumperState(
                    enabled = true,
                    name = "Latitude and Longitude D/M",
                    regex = """(?<![A-Za-z0-9])([0-8]?[0-9]|90)d\s*([0-5]?[0-9])m\s*([NnSs])\s*,?\s*([0-9]{1,2}|1[0-7][0-9]|180)d\s*([0-5]?[0-9])m\s*([EeWw])(?![A-Za-z0-9])""",
                    url = $$"https://www.google.com/maps?q=$1%C2%B0%20$2'%20$3,$4%C2%B0%20$5'%20$6",
                ),
                JumperState(
                    enabled = true,
                    name = "Latitude and Longitude D/M/S",
                    regex = """(?<![A-Za-z0-9])([0-8]?[0-9]|90)d\s*([0-5]?[0-9])m\s*([0-5]?[0-9](?:\.[0-9]+)?)s\s*([NnSs])\s*,?\s*([0-9]{1,2}|1[0-7][0-9]|180)d\s*([0-5]?[0-9])m\s*([0-5]?[0-9](?:\.[0-9]+)?)s\s*([EeWw])(?![A-Za-z0-9])""",
                    url = $$"https://www.google.com/maps?q=$1%C2%B0%20$2'%20$3%22%20$4,$5%C2%B0%20$6'%20$7%22%20$8",
                ),
                JumperState(
                    enabled = true,
                    name = "Latitude and Longitude DMS",
                    regex = """(?<![A-Za-z0-9])((?:(?:[0-8]?[0-9]|90)°\s*(?:[0-5]?[0-9])['\s]+\s*(?:[0-5]?[0-9](?:\.[0-9]+)?)[\"\s]*(?:[NnSs]))|(?:(?:[0-8]?[0-9]|90)d\s*(?:[0-5]?[0-9])m\s*(?:[0-5]?[0-9](?:\.[0-9]+)?)s\s*[NnSs]))\s*,?\s*((?:(?:[0-9]{1,2}|1[0-7][0-9]|180)°\s*(?:[0-5]?[0-9])['\s]+\s*(?:[0-5]?[0-9](?:\.[0-9]+)?)[\"\s]*(?:[EeWw]))|(?:(?:[0-9]{1,2}|1[0-7][0-9]|180)d\s*(?:[0-5]?[0-9])m\s*(?:[0-5]?[0-9](?:\.[0-9]+)?)s\s*[EeWw]))(?![A-Za-z0-9])""",
                    url = $$"https://www.google.com/maps?q=$1,$2",
                ),
                JumperState(
                    enabled = true,
                    name = "Linux command",
                    regex = """\b([a-z]+)\b""",
                    // url = $$"https://cheat.sh/$1",
                    url = $$"https://tldr.inbrowser.app/pages/common/$1",
                    fileRegex = """(?i)(.*\.)?(console|shell|sh|bash|zsh|ksh|fish)$""",
                ),
            )
    }
}
