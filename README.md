[![SuperJump](https://img.shields.io/badge/JetBrains%20Marketplace-SuperJump-blue?logo=intellijidea)](https://plugins.jetbrains.com/plugin/34717)
[![Version](https://img.shields.io/jetbrains/plugin/v/34717)](https://plugins.jetbrains.com/plugin/34717)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/34717)](https://plugins.jetbrains.com/plugin/34717)
[![Rating](https://img.shields.io/jetbrains/plugin/r/stars/34717)](https://plugins.jetbrains.com/plugin/34717)

[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![License](https://img.shields.io/github/license/jimcornmell/SuperJump)](LICENSE.txt)
[![Build](https://github.com/jimcornmell/SuperJump/actions/workflows/build.yml/badge.svg)](https://github.com/jimcornmell/SuperJump/actions/workflows/build.yml)
[![Download SuperJump From Github](https://img.shields.io/github/v/release/jimcornmell/SuperJump?label=Download%20SuperJump%20From%20Github)](https://github.com/jimcornmell/SuperJump/releases/latest)

<a href="https://paypal.me/JimCornmell">
<img src="https://img.shields.io/badge/Donate-PayPal-blue?logo=paypal" alt="Donate with PayPal">
</a>

# **SuperJump**

<!-- TOC -->

* [**SuperJump**](#superjump)
* [A Demo of SuperJump](#a-demo-of-superjump)
* [Example of usage:](#example-of-usage)
    * [**SuperJumpGit**](#superjumpgit)
    * [**SuperJump**](#superjump-1)
    * [**Markdown code blocks**](#markdown-code-blocks)
* [Requirements](#requirements)
* [Contributing](#contributing)
* [Installation](#installation)
* [Configuration](#configuration)
    * [Urls](#urls)
* [Keyboard shortcuts:](#keyboard-shortcuts)
    * [IntelliJ IDEA](#intellij-idea)
    * [IdeaVim](#ideavim)
* [Building](#building)
* [Feedback](#feedback)
* [Changelog](#changelog)
* [License](#license)

<!-- TOC -->

> [!note]
> This plugin is new, so please report any issues you find. I will try to fix them as soon as possible.

Turn any text in your IDE into a launchpad. **SuperJump** lets you jump directly to relevant websites, vulnerability
reports, library documentation, source repositories, and more — all without leaving your workflow.

**SuperJump** is a free, open-source plugin for the IntelliJ Platform that makes navigating your code faster and easier.
Jump from the text under your cursor or a selection to the destination you need, with configurable rules to suit your
workflow.

For example, if you are working on a large codebase and need to jump to a specific line in a file, you can use
**SuperJump** to quickly navigate to that location in your git repository without having to search for it manually.
This can save you a lot of time and effort, especially when working on complex projects with many files and lines of
code.

Another cool use case is if you are in a Maven dependency and want to jump to the dependency in the Maven repository,
you can use **SuperJump** to quickly navigate to that. Just open the dependency block in your `build.gradle`/
`build.gradle.kts` file and use **SuperJump** to jump to the dependency in the Maven repository.

# A Demo of SuperJump

[![Quick SuperJump Demo](https://img.youtube.com/vi/Ai-K5YxlRhU/0.jpg)](https://www.youtube.com/watch?v=Ai-K5YxlRhU&vq=hd1080)

# Example of usage:

<table>
  <tr>
    <td><a href="docs/SuperJumpColour.png"><img src="docs/SuperJumpColour.png" alt="SuperJumpColour.png" width="300"></a></td>
    <td><a href="docs/SuperJumpCVE.png"><img src="docs/SuperJumpCVE.png" alt="SuperJumpCVE.png" width="300"></a></td>
  </tr>
  <tr>
    <td><a href="docs/SuperJumpGit.png"><img src="docs/SuperJumpGit.png" alt="SuperJumpGit.png" width="300"></a></td>
    <td><a href="docs/SuperJumpRepo.png"><img src="docs/SuperJumpRepo.png" alt="SuperJumpRepo.png" width="300"></a></td>
  </tr>
</table>

## **SuperJumpGit**

This takes the current file and line number and jumps to the same file and line number in the git repository.

For example if you are in IntelliJ and editing a file called `TextToUrl.kt` in folder
`src/main/kotlin/com/cornmell/superjump`
and you are currently on line 42, **SuperJumpGit** will take you

* https://github.com/jimcornmell/SuperJump/blob/main/src/main/kotlin/com/cornmell/superjump/TextToUrl.kt#L42

Git lookup runs in the background. GitHub, GitLab (`gitlab.com` and `gitlab.*` hosts), Bitbucket Cloud,
and Azure DevOps remotes use their respective file-view URLs; other hosts use GitHub-style URLs.
SSH remotes are converted to HTTPS without carrying over the SSH port. HTTP(S) remote ports are preserved.
Detached checkouts link to the current commit. Paths and branch names are URL-encoded.

When text is selected, SuperJump matches the selection as a whole rather than using the document's caret column.
Unexpected action failures are logged as warnings; Git lookup failures show a separate error message.
Source text and destination URLs are not written to the action's informational logs.

## **SuperJump**

**SuperJump** analyzes the text under the cursor and jumps to a specific location based on the text. The following table
shows some examples of what **SuperJump** can do:

| Text                                                                              | Action                                                           | Default URL                                  | Navigate to URL                                                                  |
|-----------------------------------------------------------------------------------|------------------------------------------------------------------|----------------------------------------------|----------------------------------------------------------------------------------|
| `https://jimscosmos.com/code/`                                                    | Open the website in your default browser                         | N/A                                          | https://jimscosmos.com/code/                                                     |
| `FROM openjdk:11-jdk-slim` (in a `Dockerfile`)                                    | Jump to the Docker Hub image                                     | https://hub.docker.com/_                     | https://hub.docker.com/_/openjdk                                                 |
| `CVE-2021-44228`                                                                  | Jump to the CVE page on the configured website                   | https://ossindex.sonatype.org/vulnerability  | https://ossindex.sonatype.org/vulnerability/CVE-2021-44228                       |
| `implementation("org.eclipse.jdt:junit:3.3.0-v20070606-0010")` (in a Gradle file) | Jump to the Maven dependency                                     | https://central.sonatype.com/artifact        | https://central.sonatype.com/artifact/org.eclipse.jdt/junit/3.3.0-v20070606-0010 |
| `org.eclipse.jdt:junit:3.3.0-v20070606-0010` (in a Gradle file)                   | Jump to the Maven dependency                                     | https://central.sonatype.com/artifact        | https://central.sonatype.com/artifact/org.eclipse.jdt/junit/3.3.0-v20070606-0010 |
| `implementation("org.eclipse.jdt:junit")` (in a Gradle file)                      | Jump to the Maven dependency with no version                     | https://central.sonatype.com/artifact        | https://central.sonatype.com/artifact/org.eclipse.jdt/junit                      |
| `org.eclipse.jdt:junit` (in a Gradle file)                                        | Jump to the Maven dependency with no version                     | https://central.sonatype.com/artifact        | https://central.sonatype.com/artifact/org.eclipse.jdt/junit                      |
| `#ff0000`                                                                         | This looks like a colour so jump to some information             | https://www.colorhexa.com                    | https://www.colorhexa.com/ff0000                                                 |
| `#FFCC00`                                                                         | This looks like a colour so jump to some information             | https://www.colorhexa.com                    | https://www.colorhexa.com/ffcc00                                                 |
| `SW1A 1AA`                                                                        | Jump to the UK postcode in Google Maps                           | https://www.google.com/maps?q                | https://www.google.com/maps?q=SW1A%201AA                                         |
| `90210`                                                                           | Jump to the US ZIP code in Google Maps                           | https://www.google.com/maps?q                | https://www.google.com/maps/search/?api=1&query=90210%2C+USA                     |
| `51.5074, -0.1278`                                                                | Jump to the latitude and longitude in Google Maps                | https://www.google.com/maps?q                | https://www.google.com/maps?q=51.5074,-0.1278                                    |
| `DJ-1234`                                                                         | Jump to the Jira ticket DJ-1234 in your configured Jira instance | https://somecompanyname.atlassian.net/browse | https://somecompanyname.atlassian.net/browse/DJ-1234                             |
| `jimcornmell/lvim`                                                                | Jump to the GitHub repository `jimcornmell/lvim`                 | https://github.com                           | https://github.com/jimcornmell/lvim                                              |
| `ls` (in a shell file)                                                            | This looks like a command so jump to documentation for it.       | https://tldr.inbrowser.app/pages/common      | https://tldr.inbrowser.app/pages/common/ls                                       |

> [!note]
> Note that Google Maps uses a different URL format for US ZIP codes than it does for UK postcodes. For US ZIP codes,
> the URL uses the `search` endpoint, with `, USA` appended to the query to avoid ambiguity with UK postcodes.
>
> I recommend keeping the default Google Maps URL for US ZIP codes, although you can change this in the settings if you
> prefer. This is necessary because Google Maps doesn't provide a dedicated endpoint for US ZIP codes, making the `search`
> endpoint the most practical option.
>
> Of course, you're not obliged to use Google Maps at all if you'd prefer an alternative.

This is just a small sample of what **SuperJump** can do. You can configure the plugin to jump to any URL you want,
see <kbd>Settings/Preferences</kbd> > <kbd>Tools</kbd> > <kbd>SuperJump</kbd>

The jumpers are tried in the order shown, and the first match wins. The Dockerfile, Gradle and Linux command jumpers
only apply in matching files (or markdown blocks, see below).

> [!note]
> Any text which does not match any of the above performs a **SuperJumpGit**, i.e. it will jump to the repository
> location for the current file and line. This is configurable: untick **Fall back to jumping to Git when no regular
> expression matches** in <kbd>Settings/Preferences</kbd> > <kbd>Tools</kbd> > <kbd>SuperJump</kbd> to disable it
> (it is enabled by default).

Please raise a pull request if you have any suggestions for new features or improvements.

## **Markdown code blocks**

In markdown files (`.md`/`.markdown`), file-specific jumpers also apply inside a fenced code block (``` or `~~~`)
whose info string names the matching language, so the block behaves as if it were that file type:

| Block language               | Jumpers enabled                               |
|------------------------------|-----------------------------------------------|
| `Dockerfile`                 | Docker Hub image                              |
| `groovy`                     | Gradle coordinates                            |
| `bash`, `sh`, `zsh`, `shell` | Linux command (also `ksh`, `fish`, `console`) |

````markdown
```bash
# Matched: jumps to documentation for ls
ls -l
```

```
# Not matched: a plain block has no language
ls -l
```
````

Jumpers that are not file-specific (URLs, CVEs, colours, etc.) work anywhere. See [EXAMPLE.md](EXAMPLE.md) for more.

# Requirements

IntelliJ IDEA 2026.1 or more recent (I **try** to support releases as they come out, but I can't guarantee that it will
work on all versions). That said this project is simple and should work on any version of IntelliJ IDEA that supports
modern plugins.

* I let Toolbox automatically update my IDE, so I can test the plugin on the latest version.
* There is no special requirements for the plugin (so it **should** work with any version that the plugin installs in,
  but I make no guarantees 😃 ).

# Contributing

This is an open source project open to anyone. Contributions are extremely welcome!  Just raise a pull request or open
an issue if you have any questions or suggestions.

Please share your ideas for URL Jump patterns.

# Installation

- Using the IDE built-in plugin system:

  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>Marketplace</kbd> > <kbd>Search for "SuperJump"</kbd> >
  <kbd>Install</kbd>

- Using JetBrains Marketplace:

  Go to [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/34717) and install it by clicking the <kbd>Install
  to ...</kbd> button in case your IDE is running.

  You can also download the [latest release](https://plugins.jetbrains.com/plugin/34717/versions) from JetBrains
  Marketplace and install it manually using
  <kbd>Settings/Preferences</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install Plugin from Disk</kbd>

# Configuration

**SuperJump** can be configured by going to:

<kbd>Settings/Preferences</kbd> > <kbd>Tools</kbd> > <kbd>SuperJump</kbd>

![configuration.png](docs/configuration.png)

The defaults should work for most users, but you can configure the plugin to your liking.

There is one exception, if you want to jump to a jira ticket you need to configure the url for your jira instance.
Then you can set the url for your jira instance in the <kbd>Jira URL</kbd> field. Highlighted in the image above. **Of
course the Jira URL could link to any other ticketing system you use.**

## Urls

You can use your own urls in the settings. Just replace/add to the defaults with your own urls.

# Keyboard shortcuts:

## IntelliJ IDEA

Default keyboard shortcuts for **SuperJump** and **SuperJumpGit** are:

* **SuperJump**: <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>9</kbd>
* **SuperJumpGit**: <kbd>Ctrl</kbd> + <kbd>Shift</kbd> + <kbd>0</kbd>

You can overwrite the default keyboard shortcuts in IntelliJ IDEA by going to:

<kbd>Settings/Preferences</kbd> > <kbd>Keymap</kbd> > <kbd>Plugins</kbd> > <kbd>SuperJump</kbd>

## IdeaVim

You can map the **SuperJump** and **SuperJumpGit** actions to your preferred key combinations in your `.ideavimrc` file.
For example, I use the following mappings:

```vim
nmap gj <Action>(SuperJump)
nmap gx <Action>(SuperJumpGit)
```

# Building

It's a standard Gradle IntelliJ plugin project, so follow the instructions in
the [Gradle IntelliJ Plugin](https://plugins.jetbrains.com/docs/intellij/gradle-prerequisites.html) documentation to
build it.

Essentially, you can build the plugin by running the following commands in the project's root directory:

```bash
./gradlew buildPlugin
```

```bash
./gradlew runIde
```

# Feedback

File a bug in [GitHub Issues](https://github.com/jimcornmell/SuperJump/issues).

# Changelog

See [CHANGELOG.md](CHANGELOG.md) file.

# License

GNU GENERAL PUBLIC LICENSE - Version 3, 29 June 2007 - See [LICENSE](LICENSE.txt) file.
