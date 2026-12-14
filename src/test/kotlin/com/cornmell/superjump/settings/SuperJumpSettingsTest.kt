package com.cornmell.superjump.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class SuperJumpSettingsTest {
    @Test
    fun `new jumpers are inserted before the last jumper and added only once`() {
        val macAddress = SuperJumpSettings.defaultJumpers().first { it.name == "MAC Address" }
        val ipAddress = SuperJumpSettings.defaultJumpers().first { it.name == "IP Address" }
        val existing = SuperJumpSettings.defaultJumpers().first { it.name == "URL" }
        val last = SuperJumpSettings.defaultJumpers().last()

        assertEquals(
            listOf(existing, ipAddress, last),
            SuperJumpSettings.addNewJumper(listOf(existing, last), "IP Address"),
        )
        assertEquals(
            listOf(existing, ipAddress, macAddress, last),
            listOf("IP Address", "MAC Address").fold(listOf(existing, last)) { current, name ->
                SuperJumpSettings.addNewJumper(current, name)
            },
        )
        assertEquals(
            listOf(existing, ipAddress, last),
            SuperJumpSettings.addNewJumper(listOf(existing, ipAddress, last), "IP Address"),
        )
    }

    @Test
    fun `postcode and ZIP jumpers are present in the defaults`() {
        val defaults = SuperJumpSettings.defaultJumpers()

        assertEquals(
            "https://www.google.com/maps?q=$1",
            defaults.first { it.name == "UK Postcode" }.url,
        )
        assertEquals(
            "https://www.google.com/maps?q=$1",
            defaults.first { it.name == "US ZIP Code" }.url,
        )
    }

    @Test
    fun `enabled flag of every jumper is carried into the runtime jumper`() {
        val defaults = SuperJumpSettings.defaultJumpers()

        for (enabled in listOf(true, false)) {
            val settings = SuperJumpSettings()
            settings.updateJumpers(defaults.map { it.copy(enabled = enabled) })

            val runtime = settings.runtimeJumpers()
            assertEquals(defaults.size, runtime.size)
            runtime.forEachIndexed { index, jumper ->
                assertEquals("${jumper.name} enabled=$enabled", enabled, jumper.enabled)
                assertEquals(defaults[index].name, jumper.name)
            }
        }
    }

    @Test
    fun `toggling a single jumper only changes that jumper`() {
        val defaults = SuperJumpSettings.defaultJumpers()

        for (target in defaults.indices) {
            val settings = SuperJumpSettings()
            settings.updateJumpers(defaults.mapIndexed { i, j -> j.copy(enabled = i != target) })

            settings.runtimeJumpers().forEachIndexed { i, jumper ->
                assertEquals("${jumper.name} with only ${defaults[target].name} disabled", i != target, jumper.enabled)
            }
        }
    }
}
