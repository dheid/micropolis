# Micropolis

[![Java CI](https://github.com/dheid/micropolis/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/dheid/micropolis/actions/workflows/build.yml)
[![OpenSSF Scorecard](https://api.securityscorecards.dev/projects/github.com/dheid/micropolis/badge)](https://securityscorecards.dev/viewer/?uri=github.com/dheid/micropolis)

Micropolis is the Open Source Release of the original SimCity source code. This is a Java rewrite
fork based on [MicropolisJ by Jason Long](https://github.com/SimHacker/micropolis/tree/master/micropolis-java), which was first released in Feburary 2013. MicropolisJ was
functionality-wise almost equivalent to the TCL/Tk edition

The original game, SimCity, was developed by Will Wright. Don Hopkins released [a GPL open source
version named Micropolis](https://github.com/SimHacker/micropolis) as a part of the One Laptop Per
Child (OLPC) program.

The forked version is Copyright (C) 2013 Jason Long (jason@long.name).
Portions Copyright (C) 1989-2007 Electronic Arts Inc.

# Installation

Download the installer for your system from the [latest release](https://github.com/dheid/micropolis/releases/latest).
**No Java installation is required**, the installers bundle their own Java runtime.

|        System         |                                     File                                     |
|-----------------------|------------------------------------------------------------------------------|
| Windows               | `Micropolis-x.x.x.msi` installer, or `micropolis-x.x.x-windows-portable.zip` |
| macOS (Apple Silicon) | `Micropolis-x.x.x.dmg`, or `micropolis-x.x.x-macos-portable.zip`             |
| Debian/Ubuntu         | `micropolis_x.x.x_amd64.deb`                                                 |
| Fedora/openSUSE       | `micropolis-x.x.x-1.x86_64.rpm`                                              |
| Any Linux             | `micropolis-x.x.x-linux-portable.tar.gz` (run `Micropolis/bin/Micropolis`)   |

The installers are not code-signed yet: Windows SmartScreen and macOS Gatekeeper may ask for confirmation
on the first start (macOS: right-click the app, then "Open").

The plain `micropolis-x.x.x.jar` runs on any system with Java 25 or newer: `java -jar micropolis-x.x.x.jar`.

For development, please install a JDK 25 or newer, for example [Eclipse Temurin](https://adoptium.net/).

# Building from Source

To build the project from source, you need [Apache Maven](https://maven.apache.org/) installed.

```bash
./mvnw clean package
```

After a successful build, the executable JAR file will be created in the `target/` directory:

```bash
java -jar target/micropolis-<version>.jar
```

## Building the installers

`packaging/package.sh` builds the portable archive and a native installer for the current operating
system using `jpackage` (JDK 25). The result is written to `target/dist`.

```bash
packaging/package.sh        # msi on Windows (needs WiX), dmg on macOS, deb on Linux
packaging/package.sh rpm    # other installer types, several may be given
```

# Development

The `micropolisj.engine` package contains the guts of the city simulation. It has no dependencies
on the front-end or any particular graphical system.

The `micropolisj.gui packag`e provides the user interface for the game. It renders the city, controls
the speed of the simulation, and responds to event messages from the engine.

## Localization

Unless you are an English speaker, you may like to run Micropolis in your own language. Micropolis
is designed to be run in any language, but needs translators to provide the translated text to
display.

If you want to translate the game to another language, please first determine the ISO 639-1 language
code of your target language, e.g. for Spanish use `es` (lower case). A list of language codes can
be found here: https://en.wikipedia.org/wiki/List_of_ISO_639-1_codes

1. Fork the repository on GitHub and clone it locally.

2. Create a copy of each property file in `src/main/resources/strings` and rename the copy according
   to your language code. This little bash code will help you:

```bash
export language_code=es # change this according to your language
find src/main/resources/strings -regex '.*/\([A-Za-z]*\)\.properties' -exec sh -c 'filename={}; cp $filename ${filename%.properties}_$language_code.properties' \;
```

3. Translate the lines within the new resources bundles.

4. Create a pull request.

## File Format

Save files have the following format:

| Offset |                       Content                       |
|--------|-----------------------------------------------------|
| 0x0000 | History of residential levels (240 16-bit integers) |
| 0x01E0 | History of commericial levels                       |
| 0x03C0 | History of industrial levels                        |
| 0x05A0 | History of crime levels                             |
| 0x0780 | History of pollution levels                         |
| 0x0960 | History of cash flow                                |
| 0x0B40 | Miscellaneous values                                |
| 0x0C30 | Map data (by columns, west to east)                 |

