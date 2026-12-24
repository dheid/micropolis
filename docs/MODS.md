# Mods

How mods work: what a mod is, which limits it has, who wins when two mods want the same, and which rules the code of
the mod support keeps. This is the document for the people who build it. The guide for the creators of mods will be
`docs/MODDING.md` ([#1566](https://github.com/dheid/micropolis/issues/1566)).

**State**: the game can read and check a mod folder with its manifest (`ModFolderReader`,
[#180](https://github.com/dheid/micropolis/issues/180)), but nothing uses the content yet, and the first group of
[balancing values](#the-balancing-values) is built. The issues are in the milestone
[Mods](https://github.com/dheid/micropolis/milestone/18), and the [table of the parts](#the-parts-and-their-issues) links
each of them. The issue of a part decides its details; this page holds what all parts share. An issue that has to
deviate from this page changes the page in the same pull request.

## Decisions

Maintainer decisions of 2026-12-24 ([#1529](https://github.com/dheid/micropolis/issues/1529)):

- **Lua**: the scripts of mods are written in Lua and run in a sandbox without access to files, the network, other
  processes or Java.
- **Offline**: the game downloads nothing for mods, neither from GitHub nor from anywhere else, and contacts no server.
  Players clone a repository with their own Git and include the folder
  ([#1560](https://github.com/dheid/micropolis/issues/1560)), or they add a mod file
  ([#1557](https://github.com/dheid/micropolis/issues/1557)).
- **No restart**: mods are added, changed and removed while the game runs.
- **Pictures with a fallback**: mods may replace pictures, and every picture a mod lacks is the shipped one.

The design that follows from them:

- **One kind of folder**: an unpacked mod file, a cloned repository and the folder a creator works in have the same
  layout, so there is one reader for all.
- **The lowest level that does the job**: [three levels](#three-levels) separate what only looks different from what
  changes the simulation.
- **Nothing changes without mods**: the golden masters stay as they are.

## The mod folder

```
my-mod/
├── mod.json        the manifest: id, name, version, authors, license, dependencies, settings; the only file a mod must have
├── graphics/
│   ├── classic/    pictures of the classic mode: tiles/, sprites/, icons/, buildings/, single/
│   └── modern/     pictures of the modern mode, the same folders
├── sounds/
│   ├── classic/    sounds of the classic mode (WAV or MP3)
│   └── modern/     sounds of the modern mode
├── music/          pieces of music (MP3)
├── texts/          texts of the game and of the mod, one properties file per bundle and language
├── languages/      a new language: its name; the translation itself is in texts/
├── balance.json    changed balancing values
├── scenarios/      scenarios: a JSON file and a city file each
├── cities/         sample cities
├── buildings/      new buildings: a JSON file and pictures each
├── scripts/        Lua scripts, starting with main.lua
└── tests/          Lua tests of the mod, which only the tools run
```

Files that replace something of the game have the name they have in the game. The reader (`ModFolderReader`) ignores
folders that start with a dot (`.git`) silently and files of an unknown type with a warning. The known types are `json`,
`lua`, `png`, `wav`, `mp3`, `properties`, `cty`, `md` and `txt`. A symbolic link must lead to a file inside the folder;
any other one is an error.

### The manifest

```json
{
  "formatVersion": 1,
  "id": "night-city",
  "name": {"en": "Night City", "de": "Stadt bei Nacht"},
  "version": "1.2.0",
  "authors": ["Ada"],
  "license": "CC-BY-4.0",
  "description": "Darker pictures for the modern mode",
  "homepage": "https://example.org/night-city",
  "gameVersion": ">=3.11",
  "dependencies": [{"id": "water-pack", "version": ">=2 <3"}],
  "conflicts": [{"id": "day-city"}],
  "loadAfter": ["sound-pack"]
}
```

|           Member            | Required |                                                                           What it holds                                                                            |
|-----------------------------|----------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `formatVersion`             | yes      | 1; a higher number is an error of its own, because the mod needs a newer game                                                                                      |
| `id`                        | yes      | tells the mod from all others                                                                                                                                      |
| `name`, `description`       | yes      | a text, or an object of texts by language tag (`pt-BR`) in which `en` must be there, because all other languages fall back to it; at most 100 and 2,000 characters |
| `version`                   | yes      | a [semantic version](https://semver.org)                                                                                                                           |
| `authors`                   | yes      | at least one name                                                                                                                                                  |
| `license`                   | yes      | an [SPDX identifier](https://spdx.org/licenses/); only its form is checked                                                                                         |
| `homepage`                  | no       | a text to show; the game never connects to it                                                                                                                      |
| `gameVersion`               | no       | the versions of the game as a range; every version without it                                                                                                      |
| `dependencies`, `conflicts` | no       | other mods by `id`, each with an optional range `version`                                                                                                          |
| `loadAfter`                 | no       | ids of mods that come first if they are active                                                                                                                     |

An unknown member is a warning, so that mods for a newer game still load. The ranges are kept as texts until
[#1531](https://github.com/dheid/micropolis/issues/1531) compares versions, so a wrong one is not reported yet. Short
texts have at most 100 characters and lists at most 100 entries.

A mod reaches the game in two ways:

- **Mod file** (`.mpmod`): a ZIP of the folder. The game unpacks it to `<player folder>/mods/<id>/`; the player folder is
  `~/.micropolis` (`PlayerFolder`).
- **Linked folder**: a cloned repository with the mod in its root, or the folder of a creator. The game reads it where it
  lies and never copies or changes it. A folder with a `mod.json` that the player put into `<player folder>/mods/` is a
  linked folder too.

The **version** of a mod is the `version` in `mod.json`. Creators tag versions in Git, and players choose one with
`git checkout` in their clone. The game does not run Git and does not read `.git`.

## From the folder to the game

```mermaid
flowchart TD
  file["Mod file (.mpmod)"] -->|"checked and unpacked"| installed["Folder in mods/"]
  installed --> reader
  linked["Linked folder: clone or work of a creator"] --> reader["One reader: manifest, limits, file types"]
  reader -->|"a list of problems"| manager["Mod manager and console"]
  reader -->|"a checked mod"| active["Active mods in the order of the player"]
  active --> content["Content: pictures, sounds, texts"]
  active --> data["Data: balance, scenarios, cities, buildings"]
  active --> scripts["Scripts: Lua sandbox"]
  content --> view["Client and front end"]
  data -->|"checked values"| engine["Engine"]
  scripts <-->|"small interfaces"| engine
```

The active mods are an immutable value with a revision. A reload builds the next value off the UI thread and swaps it in
between two steps of the simulation, so that a city never sees half a change
([#1531](https://github.com/dheid/micropolis/issues/1531), [#1532](https://github.com/dheid/micropolis/issues/1532)). A
reload happens when the window gets the focus and by **Reload Mods**; there is no file watcher and no timer (AGENTS.md 6.8).

## Three levels

|  Level  |                 What it holds                  |                     What it may do                     |
|---------|------------------------------------------------|--------------------------------------------------------|
| Content | pictures, sounds, music, texts, languages      | never changes the simulation                           |
| Data    | balancing values, scenarios, cities, buildings | changes the simulation through values that are checked |
| Scripts | Lua                                            | changes the simulation through a small API             |

A mod uses the lowest level that does the job, because content cannot break a city, checked values can only make it
unusual, and scripts need a budget and a sandbox.

## What applies to each kind of content

The player orders the active mods. For each single file or value **the last mod wins, then the shipped one**; the table
names what differs from that. "Skipped" means that the next mod in this order or the shipped file is used and the problem
is listed.

|   Kind    |                                 Where it lies                                 |                                        Who wins                                        |                      If it is broken or missing                       |                                      Mode                                       |
|-----------|-------------------------------------------------------------------------------|----------------------------------------------------------------------------------------|-----------------------------------------------------------------------|---------------------------------------------------------------------------------|
| Manifest  | `mod.json`                                                                    | one active mod per id                                                                  | the mod is not loaded                                                 | both                                                                            |
| Pictures  | `graphics/<mode>/`                                                            | last mod, picture by picture; within one mod a single building or tile beats its sheet | skipped                                                               | the one of its folder; the modern mode never shows the classic picture of a mod |
| Sounds    | `sounds/<mode>/`                                                              | last mod; only the variants of that mod play                                           | skipped                                                               | the one of its folder                                                           |
| Music     | `music/`                                                                      | last mod, piece by piece                                                               | skipped                                                               | that of the piece it replaces                                                   |
| Texts     | `texts/<bundle>.properties` (English), `texts/<bundle>_<language>.properties` | the mods in the player's language, then the mods in English, then the game             | the key is skipped                                                    | both                                                                            |
| Languages | `languages/<tag>.json` and `texts/`                                           | last mod                                                                               | the language is not offered; a missing text is English                | both                                                                            |
| Balance   | `balance.json`                                                                | last mod, value by value; a percentage changes the value of the mods before            | a value out of range is an error, an unknown key a warning            | modern only                                                                     |
| Scenarios | `scenarios/<key>.json` and `.cty`                                             | none: added to the shipped ones, with the name of the mod                              | the scenario is not offered                                           | the one its city file stores; its balancing values in the modern mode only      |
| Cities    | `cities/<name>.cty`                                                           | none: added to the shipped ones, with the name of the mod                              | the city is not offered; the normal reader of city files checks it    | the one its city file stores                                                    |
| Buildings | `buildings/<id>.json` and `.png`                                              | none: added to the tools, with the name of the mod                                     | the building is not offered; without a picture a neutral one is drawn | modern only                                                                     |
| Scripts   | `scripts/main.lua`                                                            | none: all run, in load order                                                           | the script is switched off                                            | modern only                                                                     |

The classic mode stays the original game: a mod can give it other pictures, sounds, music and texts, but its rules never
change ([GAME_DESIGN.md](GAME_DESIGN.md#rules)).

## The balancing values

A city plays with a `Tuning`, which holds the values that differ from their default. The enum `Tunable` names each value
that can be changed with its key, default and range; the engine refuses a value outside of its range when the `Tuning` is
built, so the simulation never checks one. All values are integers; what is a fraction in the code is stored per mille. The
classic mode always plays with the defaults (`CitySettings.getTuning`). A key never changes, because mods name it. The game
cannot change a value yet; `balance.json` ([#1544](https://github.com/dheid/micropolis/issues/1544)) will.

A new value is a constant of `Tunable` and a row here, in the same order; `TunableListTest` compares the two.

|            Key             | Default |    Range    |                                     What it is                                     |
|----------------------------|---------|-------------|------------------------------------------------------------------------------------|
| `toolCost.bulldozer`       | 1       | 0 to 50,000 | clearing a tile or a building, also when another tool clears the tile it builds on |
| `toolCost.decontamination` | 100     | 0 to 50,000 | clearing a radioactive tile                                                        |
| `toolCost.wire`            | 5       | 0 to 50,000 | a tile of power line                                                               |
| `toolCost.underwaterWire`  | 25      | 0 to 50,000 | a tile of power line under water                                                   |
| `toolCost.road`            | 10      | 0 to 50,000 | a tile of road                                                                     |
| `toolCost.bridge`          | 50      | 0 to 50,000 | a tile of road over water                                                          |
| `toolCost.wideRoad`        | 30      | 0 to 50,000 | a tile of wide road                                                                |
| `toolCost.rail`            | 20      | 0 to 50,000 | a tile of rail                                                                     |
| `toolCost.railTunnel`      | 100     | 0 to 50,000 | a tile of rail under water                                                         |
| `toolCost.residential`     | 100     | 0 to 50,000 | a residential zone                                                                 |
| `toolCost.commercial`      | 100     | 0 to 50,000 | a commercial zone                                                                  |
| `toolCost.industrial`      | 100     | 0 to 50,000 | an industrial zone                                                                 |
| `toolCost.fireStation`     | 500     | 0 to 50,000 | a fire station                                                                     |
| `toolCost.policeStation`   | 500     | 0 to 50,000 | a police station                                                                   |
| `toolCost.stadium`         | 5,000   | 0 to 50,000 | a stadium                                                                          |
| `toolCost.park`            | 10      | 0 to 50,000 | a tile of park                                                                     |
| `toolCost.seaport`         | 3,000   | 0 to 50,000 | a seaport                                                                          |
| `toolCost.coalPower`       | 3,000   | 0 to 50,000 | a coal power plant                                                                 |
| `toolCost.nuclearPower`    | 5,000   | 0 to 50,000 | a nuclear power plant                                                              |
| `toolCost.windPower`       | 500     | 0 to 50,000 | a wind power plant                                                                 |
| `toolCost.solarPower`      | 4,000   | 0 to 50,000 | a solar power plant                                                                |
| `toolCost.museum`          | 2,000   | 0 to 50,000 | a museum                                                                           |
| `toolCost.stage`           | 1,500   | 0 to 50,000 | an open-air stage                                                                  |
| `toolCost.largePark`       | 800     | 0 to 50,000 | a large park                                                                       |
| `toolCost.trainStation`    | 1,500   | 0 to 50,000 | a train station                                                                    |
| `toolCost.cityHall`        | 5,000   | 0 to 50,000 | a city hall                                                                        |
| `toolCost.airport`         | 10,000  | 0 to 50,000 | an airport                                                                         |

A tool that costs 0 is free. The upper end keeps the price of a stroke over the whole map within the range of an `int`.

## Failure

A broken mod is switched off with a message that names the mod, the file and the line. It never stops the game and never
damages a city:

- Reading a mod gives a value or a list of problems (`ModReading`, `ModProblem`: severity, file, line, message) and throws
  nothing unchecked, because wrong input of a creator is no programming error (AGENTS.md 5.3). Broken JSON and a value of
  the wrong type end the reading of that file; all other problems of the folder are collected.
- If a reload finds an error, the last good version of the mod stays active.
- After a start that failed, the game starts without mods and asks; `--no-mods` does the same by hand
  ([#1533](https://github.com/dheid/micropolis/issues/1533)).
- A city whose mod is missing still opens: the game names the mod, and the city keeps what it stored about it
  ([#185](https://github.com/dheid/micropolis/issues/185), [#1554](https://github.com/dheid/micropolis/issues/1554)).

## Limits

A mod comes from other people, so it is untrusted input like a city file (AGENTS.md 8). The limits are constants of one
class (`ModLimits`, to which each issue adds those it checks) and are checked before a file is read or a picture decoded; while unpacking, the bytes are counted, because the
sizes an archive claims may be wrong.

|                        What                        |           Limit           |
|----------------------------------------------------|---------------------------|
| Mod file                                           | 200 MiB                   |
| Unpacked mod                                       | 500 MiB                   |
| Files and folders of a mod, ignored files included | 5,000                     |
| One picture                                        | 4096 × 4096 pixels        |
| One JSON or Lua file                               | 1 MiB                     |
| Id of a mod                                        | `[a-z0-9][a-z0-9-]{1,39}` |

The limits of a script (instructions, memory, stored values) are decided with the sandbox
([#1547](https://github.com/dheid/micropolis/issues/1547), [#1548](https://github.com/dheid/micropolis/issues/1548),
[#1550](https://github.com/dheid/micropolis/issues/1550)).

## Rules for the code

- **Determinism**: the same city, seed, mods and actions give the same result on every platform (AGENTS.md 6.1). Scripts
  get their random numbers from the generator of the city and run at one fixed place of the schedule.
- **Home**: `micropolisj.presentation.client.mod` and packages below it, at most 30 classes each, without a UI toolkit
  and with nothing Android lacks. The front ends draw and play what these packages hand them.
- **The engine knows no mods**: it gets values and small interfaces, never a mod folder, JSON or Lua.
- **No network**: no code of the mod packages opens a connection (`ClientArchitectureTest` keeps `java.net` and the
  packages that contact a server out of them); the `homepage` of a manifest is a text to show.
- **No Java from mods**: no class loading, no `ScriptEngine`, no native code. Only the sandbox runs code of a mod, and the
  Lua library stays behind an interface of our own ([LIBRARIES.md](LIBRARIES.md)).
- **Nothing written outside**: the game writes to `<player folder>/mods/` and never to a linked folder, unless the player
  asks for it, for example to create a mod or to add a scenario to one.
- **No cost without mods**, and little with them ([#1567](https://github.com/dheid/micropolis/issues/1567)): no script
  event per tile or per frame, no lookup of a balancing value per tile.

## The parts and their issues

The order of the work is in the description of the milestone.

|            Part             |                                                                                                                                                             Issues                                                                                                                                                              |
|-----------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Folder, manifest and limits | [#180](https://github.com/dheid/micropolis/issues/180)                                                                                                                                                                                                                                                                          |
| Mod files                   | [#1530](https://github.com/dheid/micropolis/issues/1530) install, [#1557](https://github.com/dheid/micropolis/issues/1557) add and share, [#1558](https://github.com/dheid/micropolis/issues/1558) open from the file manager                                                                                                   |
| Linked folders              | [#1560](https://github.com/dheid/micropolis/issues/1560)                                                                                                                                                                                                                                                                        |
| Active mods and their order | [#1531](https://github.com/dheid/micropolis/issues/1531)                                                                                                                                                                                                                                                                        |
| Reload and safe start       | [#1532](https://github.com/dheid/micropolis/issues/1532) reload, [#1533](https://github.com/dheid/micropolis/issues/1533) start without mods                                                                                                                                                                                    |
| Mod manager and settings    | [#184](https://github.com/dheid/micropolis/issues/184) manager, [#1552](https://github.com/dheid/micropolis/issues/1552) settings of a mod                                                                                                                                                                                      |
| Pictures                    | [#1534](https://github.com/dheid/micropolis/issues/1534) layers, [#181](https://github.com/dheid/micropolis/issues/181) sheets, sprites and icons, [#1535](https://github.com/dheid/micropolis/issues/1535) single buildings and tiles, [#1536](https://github.com/dheid/micropolis/issues/1536) variants                       |
| Sounds and music            | [#1537](https://github.com/dheid/micropolis/issues/1537)                                                                                                                                                                                                                                                                        |
| Texts and languages         | [#1538](https://github.com/dheid/micropolis/issues/1538) texts, [#1539](https://github.com/dheid/micropolis/issues/1539) languages                                                                                                                                                                                              |
| Balance                     | [#182](https://github.com/dheid/micropolis/issues/182), [#1541](https://github.com/dheid/micropolis/issues/1541), [#1542](https://github.com/dheid/micropolis/issues/1542) and [#1543](https://github.com/dheid/micropolis/issues/1543) values as data, [#1544](https://github.com/dheid/micropolis/issues/1544) `balance.json` |
| Scenarios and cities        | [#1545](https://github.com/dheid/micropolis/issues/1545) definitions, [#183](https://github.com/dheid/micropolis/issues/183) own scenarios, [#1546](https://github.com/dheid/micropolis/issues/1546) from the current city, [#1540](https://github.com/dheid/micropolis/issues/1540) sample cities                              |
| Buildings                   | [#1553](https://github.com/dheid/micropolis/issues/1553) engine, [#1554](https://github.com/dheid/micropolis/issues/1554) saving, [#1555](https://github.com/dheid/micropolis/issues/1555) placing, [#1556](https://github.com/dheid/micropolis/issues/1556) pictures                                                           |
| Scripts                     | [#1547](https://github.com/dheid/micropolis/issues/1547) sandbox, [#1548](https://github.com/dheid/micropolis/issues/1548) events and state, [#1549](https://github.com/dheid/micropolis/issues/1549) actions, [#1550](https://github.com/dheid/micropolis/issues/1550) stored values                                           |
| Mods in the city file       | [#185](https://github.com/dheid/micropolis/issues/185)                                                                                                                                                                                                                                                                          |
| Tools for creators          | [#186](https://github.com/dheid/micropolis/issues/186) create, check and pack, [#1551](https://github.com/dheid/micropolis/issues/1551) console, [#1563](https://github.com/dheid/micropolis/issues/1563) editor support, [#1564](https://github.com/dheid/micropolis/issues/1564) tests without a display                      |
| Problem reports             | [#1559](https://github.com/dheid/micropolis/issues/1559)                                                                                                                                                                                                                                                                        |
| Examples, guide and website | [#1565](https://github.com/dheid/micropolis/issues/1565) examples, [#1566](https://github.com/dheid/micropolis/issues/1566) guide and template, [#1562](https://github.com/dheid/micropolis/issues/1562) page with mods                                                                                                         |
| Performance                 | [#1567](https://github.com/dheid/micropolis/issues/1567)                                                                                                                                                                                                                                                                        |

## Models

What other games taught: the stages settings, data and control of
[Factorio](https://lua-api.factorio.com/latest/auxiliary/data-lifecycle.html), the fallback of
[Luanti texture packs](https://docs.luanti.org/for-players/texture-packs/), and the sandboxed scripts of OpenRCT2 that
are reloaded while the game runs.
