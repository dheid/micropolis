<img src="packaging/icons/micropolis.svg" alt="Micropolis logo" width="96" height="96">

# Micropolis

**Build a city. Keep the lights on. Survive the monster.**

<picture>
<source media="(prefers-reduced-motion: reduce)" srcset="docs/images/banner-still.webp">
<img src="docs/images/banner.webp" alt="A city at night seen from above: lit windows, cars on winding roads and a train on its way through the shopping streets" width="960">
</picture>

Micropolis is a free, actively maintained city simulation for Windows, macOS and Linux, based on the GPL release
of the classic city-building game of 1989 ([how it compares with other versions](https://micropolis.daniel-heid.de/versions/)).
Zone land, lay roads and power lines, balance the budget – and hope the taxpayers forgive you for the nuclear plant next
to the suburbs. Fire, flood, earthquake, tornado and a very large lizard are all part of the service.

**[⬇️ Download](#-play)** · **[🎬 Watch the trailer](https://youtu.be/RXcokwQtdDw)** · [📖 Player manual](https://micropolis.daniel-heid.de/manual/) · [🌐 Homepage](https://micropolis.daniel-heid.de) · [💬 Discussions](https://github.com/dheid/micropolis/discussions)

[![Latest release](https://img.shields.io/github/v/release/dheid/micropolis?sort=semver)](https://github.com/dheid/micropolis/releases/latest)
[![Snap Store](https://img.shields.io/snapcraft/v/micropolis-java/latest/stable?label=Snap%20Store)](https://snapcraft.io/micropolis-java)
[![License: GPL v3](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)

⭐ **Do you like the game? Give it a star at the top of this page.** Stars help other players find it, and some package
managers only accept projects that have enough of them.

## ✨ Features

- **Build and run a city:** zone homes, shops and industry, connect them with roads, rails and power, and pay for it all
  from the taxes.
- **Understand it:** overlays, graphs and a query tool show what goes wrong and why, and the evaluation tells you what the
  citizens complain about.
- **Survive disasters:** fire, flood, earthquake, tornado and a monster, with a few secrets to find.
- **Start anywhere:** a tutorial in four short lessons, 24 sample cities, eight scenarios with a deadline, or an empty map.
- **Aim for something:** goals for free play, highscores, a map of the week, and challenge codes to send to a friend.
- **Go back in time:** return to any new year or to just before a disaster, and let autosave catch the rest.
- **Play it your way:** the lively modern mode or the look and rules of the original, ten languages, mouse or keyboard alone.
- **Keep it to yourself:** no account, no ads, no tracking, and it works offline.

![Happy Isle, a city of towers, power plants and fire stations, seen in the main window](docs/images/screenshot-happy-isle.png)

## 🌆 The modern mode

New cities start in the modern mode, where the city comes alive: light that follows the time of day, street lamps mirrored in
the water, smoke, surf, driving cars and [more than forty effects](https://micropolis.daniel-heid.de/manual/modern-mode/) in
all, each with a switch of its own. It brings music, sounds that belong to their place on the map, new buildings such as wind
and solar power plants, train stations and landmarks, and rules that reward good planning. The **classic mode** with the look
and the rules of the original is one setting away.

| ![A harbor city at night: lit gas tanks and factories along the quay, and the water with the reflections of their lights](website/src/screenshots/showcase-harbor-night.webp) | ![Apartment blocks, houses and parks in the warm light of dusk, with cars on winding roads beside a railway](website/src/screenshots/showcase-dusk.webp) |
|:-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------:|:--------------------------------------------------------------------------------------------------------------------------------------------------------:|
|                                                    *Night: lit windows, street lamps and the harbor mirrored in the water*                                                    |                                                 *Dusk: warm light over homes, gardens and busy streets*                                                  |
|                                              ![Water shimmering in a river with surf at its banks](website/src/clips/water.webp)                                              |                                ![A burning block whose flames light up the houses around it](website/src/clips/fire.webp)                                |
|                                                                          *Shimmering water and surf*                                                                          |                                                              *A fire that lights the night*                                                              |

See all of it in motion in the [trailer of 55 seconds](https://youtu.be/RXcokwQtdDw).

## 🎮 Play

Grab the file for your system from the **[latest release](https://github.com/dheid/micropolis/releases/latest)**. You do
**not** need to install Java – the installers bring their own.

|        System         |                                          Download                                           |
|-----------------------|---------------------------------------------------------------------------------------------|
| Windows               | `Micropolis-<version>.msi`, or the portable `…-windows-portable.zip`                        |
| macOS (Apple Silicon) | `Micropolis-<version>.dmg`, the portable `…-macos-portable.zip`, or Homebrew                |
| Debian / Ubuntu       | `apt` or the Snap Store, or `micropolis-java_<version>_amd64.deb`                           |
| Fedora / openSUSE     | `micropolis-<version>-1.x86_64.rpm`                                                         |
| Any other Linux       | `Micropolis-<version>-x86_64.AppImage`, Homebrew, or the portable `…-linux-portable.tar.gz` |
| Java 25 or newer      | `micropolis-<version>.jar`, started with `java -jar micropolis-<version>.jar`               |

**The first start shows a warning,** because the installers are not code-signed yet:

- Windows: choose "More info" → "Run anyway".
- macOS 15 or newer: close the message, then choose "Open Anyway" under System Settings → Privacy & Security.
- macOS 14: right-click the app and choose "Open".

You can [verify a download](SECURITY.md#verifying-a-download) or build the game yourself; how we plan to sign the Windows
files is in the [code signing policy](#-code-signing-policy).

The portable versions for Windows, macOS and Linux are also on **[itch.io](https://dheid.itch.io/micropolis)**, whose
[app](https://itch.io/app) installs the game and keeps it up to date.

**New here?** The game offers a tutorial of about ten minutes at the first start. The
[player manual](https://micropolis.daniel-heid.de/manual/) explains the rest, and the
[reference](docs/PLAYING.md) lists every key, option and rule.

### System requirements

A 64-bit computer with a graphical desktop, a screen of at least 1280 × 800 pixels and about 1 GB of free memory:

- Windows 10 or newer
- macOS 14 or newer on Apple Silicon
- Linux with glibc 2.39 or newer, such as Ubuntu 24.04 or Debian 13

### Linux: apt

For Ubuntu 24.04, Debian 13 or newer; `apt upgrade` then brings each new release:

```bash
sudo wget -qO /etc/apt/keyrings/micropolis.asc https://micropolis.daniel-heid.de/apt/micropolis.asc
sudo wget -qO /etc/apt/sources.list.d/micropolis.sources https://micropolis.daniel-heid.de/apt/micropolis.sources
sudo apt update && sudo apt install micropolis-java
```

The package is called `micropolis-java`, because Ubuntu already ships the C version of the game as `micropolis`; both can
be installed side by side. It replaces a `micropolis` package of version 2.5 or older downloaded from this project.

### Linux: Snap Store

Search for *Micropolis* in the App Center, open [snapcraft.io/micropolis-java](https://snapcraft.io/micropolis-java), or
run

```bash
sudo snap install micropolis-java
```

The snap updates itself. It keeps its settings and autosaves in `~/snap/micropolis-java` and can open and save cities
anywhere in your home folder except in hidden folders. For cities on USB sticks and other drives, allow it once:
`sudo snap connect micropolis-java:removable-media`. Each release also carries the `.snap` file, which
`sudo snap install --dangerous micropolis-java_<version>_amd64.snap` installs without the store (and without updates).

### Linux: AppImage

Make the downloaded file executable and start it; nothing is installed:

```bash
chmod +x Micropolis-*-x86_64.AppImage
./Micropolis-*-x86_64.AppImage
```

[AppImageUpdate](https://github.com/AppImageCommunity/AppImageUpdate) and tools built on it update it to the newest
release. It is also listed on [AppImageHub](https://appimage.github.io/Micropolis/). The portable archive is started with
`Micropolis/bin/Micropolis`.

GNOME shows a generic gear in the dock when the game runs from the AppImage, the portable archive or the JAR, because it
takes the icon from the menu entry of an installed package. The `.deb`, the `.rpm` and the snap bring that entry, and
AppImageLauncher adds one for the AppImage.

### macOS and Linux: Homebrew

`brew upgrade` then brings each new release:

```bash
brew install dheid/micropolis/micropolis-java
micropolis-java
```

Homebrew builds the game from its source in about a minute and installs Java 25 with it. There is no app in the
Applications folder, which only the `.dmg` brings. The formula lives in the project's own
[tap](https://github.com/dheid/homebrew-micropolis) until Homebrew accepts it into its main repository.

### Windows: silent install

`msiexec /i Micropolis.msi /qn` installs for the current user without dialogs. Scripts can always download the newest
version from <https://github.com/dheid/micropolis/releases/latest/download/Micropolis.msi>.

### Languages and privacy

The game speaks English, German, Spanish, French, Brazilian Portuguese, Swedish, Japanese, Simplified Chinese, Hindi and
Bengali and picks the language of your system. Missing yours? [Translating is easy](docs/TRANSLATING.md).

It works offline. Only what you send or switch on leaves your computer: a problem report, the check for updates and the
online highscore lists ([privacy](https://micropolis.daniel-heid.de/privacy/)).

## ♿ Accessibility

What the game offers today:

- **Input:** the whole game can be played with the keyboard alone ([keys](docs/PLAYING.md#keyboard)).
- **Seeing:** an interface size from 100 to 300 %, a high-contrast theme, a zoomable map, and signs or patterns beside
  colors in the newer overlays.
- **Motion and sound:** shaking and blinking can be turned off, and sound, ambience and music have a volume each.
- **Pace:** pause and five speeds, three difficulty levels, disasters that are off at first, and optional undo. The game asks
  before it starts a disaster or bulldozes a large building.

Not there yet: custom keys, color-blind palettes and scaling the text alone. Names and descriptions for screen readers are
built in, but not yet tested with a real screen reader, and there is no support for them on Linux. Our targets are in the
[UI and accessibility guidelines](docs/UI_GUIDELINES.md). Is something keeping you from playing?
[Tell us](https://github.com/dheid/micropolis/issues/new/choose).

## 🐛 Something wrong with your city?

Choose **Help → Report a Problem** in the game. You need no account, nothing is published, and **What Is Sent** shows
everything before you press **Send**: your text, a picture of the window and the city if you like, and technical details
without file paths and user names ([privacy](https://micropolis.daniel-heid.de/privacy/)).

Do you want to follow what happens? [Open an issue](https://github.com/dheid/micropolis/issues/new/choose) on GitHub, which
is public. Search the [existing issues](https://github.com/dheid/micropolis/issues) first; a 👍 on a known bug helps more than
a duplicate. The most helpful reports contain

- your Micropolis version and operating system (**Help → About → Copy Version Info** copies both),
- how you installed it (installer, portable archive, JAR),
- the steps to reproduce – and, if possible, the saved city (`.cty`) that shows the problem.

Found a **security problem**? Please don't post it publicly, see [SECURITY.md](SECURITY.md).

## 💬 Questions, ideas and cities to show

Ask in the [discussions](https://github.com/dheid/micropolis/discussions/categories/q-a) how something works,
[show the city you are proud of](https://github.com/dheid/micropolis/discussions/categories/show-and-tell), or talk about an
idea before it becomes an issue. The [milestones](https://github.com/dheid/micropolis/milestones) and the
[roadmap](docs/ROADMAP.md) show what is already planned.

## 🛠️ Hack on it

[![Java CI](https://github.com/dheid/micropolis/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/dheid/micropolis/actions/workflows/build.yml)
[![Coverage](https://img.shields.io/endpoint?url=https%3A%2F%2Fraw.githubusercontent.com%2Fdheid%2Fmicropolis%2Fbadges%2Fcoverage.json)](https://github.com/dheid/micropolis/actions/workflows/build.yml)
[![OpenSSF Scorecard](https://api.securityscorecards.dev/projects/github.com/dheid/micropolis/badge)](https://securityscorecards.dev/viewer/?uri=github.com/dheid/micropolis)
[![OpenSSF Best Practices](https://www.bestpractices.dev/projects/18223/badge)](https://www.bestpractices.dev/projects/18223)

Micropolis is written in Java, with an interface in Compose Multiplatform. You need a **JDK 25+** (for example
[Temurin](https://adoptium.net/)) and Git; the Gradle wrapper fetches Gradle itself.

```bash
git clone https://github.com/dheid/micropolis.git
cd micropolis
./gradlew shadowJar
java -jar build/libs/micropolis-*.jar
```

`./gradlew build` also runs all tests and checks. The Windows command prompt needs `gradlew` instead of `./gradlew` and the
full file name instead of `*`.

Everything else – setup, picking an issue, tests, conventions, reviews, releases – is in **[CONTRIBUTING.md](CONTRIBUTING.md)**.
New here? Look for [good first issues](https://github.com/dheid/micropolis/labels/good%20first%20issue). You can also help
without Java, for example by [translating](docs/TRANSLATING.md).

## 🔏 Code signing policy

The installers are **not code-signed yet**; every release file already has a checksum and a Sigstore signature (see
[verifying a download](SECURITY.md#verifying-a-download)). We want to sign the Windows files through the free program
for open source projects; once the project is accepted: free code signing provided by
[SignPath.io](https://about.signpath.io), certificate by [SignPath Foundation](https://signpath.org).

- Only files built from this repository by its [Package workflow](.github/workflows/package.yml) on
  GitHub-hosted runners are signed.
- Committers, reviewers and approvers of every signing request: [Daniel Heid](https://github.com/dheid).
- Privacy: this program will not transfer any information to other networked systems unless specifically
  requested by the user or the person installing or operating it.

## 📜 Credits and license

The original game was created by Will Wright. Don Hopkins released its source under the GPL as
[Micropolis](https://github.com/SimHacker/micropolis) for the One Laptop Per Child program, and Jason Long
ported it to Java as [MicropolisJ](https://github.com/SimHacker/micropolis/tree/master/micropolis-java).
This project continues that Java version and is maintained by [Daniel Heid](https://www.daniel-heid.de).
How the game got its name and came to be free is told in [docs/HISTORY.md](docs/HISTORY.md).

Micropolis is a registered trademark of Micropolis Corporation (Micropolis GmbH) and is licensed here as a courtesy
of the owner under the [Micropolis Public Name License](MicropolisPublicNameLicense.md). See
[micropolis.com](https://www.micropolis.com).

Licensed under the [GNU GPL v3](LICENSE), with additional terms for the EA-derived parts.
Copyright © 2013 Jason Long, portions © 1989–2007 Electronic Arts Inc.

The [sample cities](micropolis-presentation-client/src/main/resources/cities/SOURCE.md) and the
[scenarios](micropolis-presentation-client/src/main/resources/scenarios/SOURCE.md) come from the GPL release of the original.

The application icon is original artwork of this project (GPL-3.0). Its editable master is
[`packaging/icons/micropolis.svg`](packaging/icons/micropolis.svg); run
[`packaging/icons/generate.sh`](packaging/icons/generate.sh) to render all icon files from it.
The [Code of Conduct](CODE_OF_CONDUCT.md) applies – be nice, it's a city, not a war zone.
