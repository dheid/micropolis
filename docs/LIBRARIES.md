# Own code, JDK or library?

The rule is in [AGENTS.md section 5.7](../AGENTS.md). This file records the decision for every candidate from
[issue #154](https://github.com/dheid/micropolis/issues/154) and later ones, so that nobody has to evaluate them again without a new
reason.

|                Candidate                 |            Decision            |                                                                                                                                                                      Reason                                                                                                                                                                      |
|------------------------------------------|--------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Logging (`printStackTrace`)              | SLF4J in the client            | The JDK `System.Logger` stays in the desktop modules. Android has no `System.Logger` (D8 spike #579), so the client uses `slf4j-api` with `slf4j-jdk14` as the desktop backend (#583).                                                                                                                                                           |
| Colors (`ColorParser`)                   | `Color.decode`, partly         | The JDK has no parser for `rgba(r,g,b,a)`, which the bundles use, so that part stays.                                                                                                                                                                                                                                                            |
| Properties and strings                   | JDK (already)                  | `Properties` and `ResourceBundle` are used.                                                                                                                                                                                                                                                                                                      |
| Tile specifications (`tiles.rc`)         | keep `TileSpec` scanner        | It is a custom notation inside a properties file; Jackson, Gson or TOML would require rewriting the data file and its inheritance.                                                                                                                                                                                                               |
| Cutting long playtest errors (#171)      | Commons Lang (`abbreviate`)    | Apache 2.0, stable, very widely used, no dependencies.                                                                                                                                                                                                                                                                                           |
| Command line arguments (#171)            | picocli for the playtest       | Apache 2.0, no dependencies; it reads the start options. The game itself takes no arguments.                                                                                                                                                                                                                                                     |
| Sound                                    | keep `javax.sound`             | The JDK already plays the WAV effects; no audio library is needed.                                                                                                                                                                                                                                                                               |
| Collections and utilities                | JDK                            | `Math.clamp`, `Arrays.copyOf`, `Map.computeIfAbsent`.                                                                                                                                                                                                                                                                                            |
| Precondition checks                      | Guava `Preconditions`          | Apache 2.0, very widely used; chosen by the maintainer for all precondition checks.                                                                                                                                                                                                                                                              |
| Accessors, constructors, equality        | Lombok (compile only)          | MIT license, actively maintained; records cannot replace mutable classes and enums.                                                                                                                                                                                                                                                              |
| City file I/O                            | JDK `java.nio.file`            | The byte format is our own contract ([SAVE_FORMAT.md](SAVE_FORMAT.md)).                                                                                                                                                                                                                                                                          |
| `CityDimension`                          | record                         | Plain immutable value.                                                                                                                                                                                                                                                                                                                           |
| `CityLocation`, `CityRect`               | keep classes                   | They are mutated by the simulation and the tools.                                                                                                                                                                                                                                                                                                |
| Drag-to-scroll limits (`OverlayMapView`) | keep `Math.max/min`            | The upper limit can be below zero, where `Math.clamp` throws.                                                                                                                                                                                                                                                                                    |
| Static analysis: PMD (#133)              | add                            | Finds design, complexity, unused code and test smells that Error Prone, SpotBugs and Spotless do not report.                                                                                                                                                                                                                                     |
| Architecture rules                       | ArchUnit (test only)           | Checks layers, cycles and game rules (headless, deterministic simulation) on bytecode in every build; core library only, because the JUnit engine of ArchUnit needs JUnit Platform 1.x, which conflicts with Jupiter 6.                                                                                                                          |
| Static analysis: Checkstyle (#133)       | do not add                     | Its strength is style, which google-java-format already enforces; PMD covers the useful rest.                                                                                                                                                                                                                                                    |
| Commit hash of the build (#244)          | git-commit-id-maven-plugin     | Build only; works without the `git` binary and in source archives. Calling `git` from a script would not work on all three systems.                                                                                                                                                                                                              |
| Playtest commands and answers (#171)     | Jackson 3 (`jackson-databind`) | Apache 2.0, stable and widely used, chosen by the maintainer; records are read and written directly. A JSON-RPC library on Jackson 3 was not found; plain JSON Lines is shorter.                                                                                                                                                                 |
| Font of the interface (#291)             | The system font, no library    | The game has no font dependency (maintainer decision), so FlatLaf's bundled fonts (SIL OFL) are not used; text therefore looks slightly different on each system. A test keeps its line at least 18 px high.                                                                                                                                     |
| Font of playtest pictures (#173)         | Java's `Dialog`, no library    | Chosen by the maintainer: no dependency for a font. Panel pictures therefore differ between machines and need an installed font.                                                                                                                                                                                                                 |
| Look and feel (#289)                     | FlatLaf                        | Apache 2.0, actively maintained, widely used, no dependencies. Metal (Swing's default) looks dated; Nimbus is no longer developed and hard to theme; the system look and feel differs on each system and on Linux is Metal or an incomplete GTK imitation. Its native libraries work on Linux, macOS and Windows, and FlatLaf runs without them. |

## Website (`website/`, [#4](https://github.com/dheid/micropolis/issues/4))

The site is a Node project outside the Maven modules; `website/package-lock.json` pins its dependencies, `npm ci` installs them and
Dependabot updates them.

|        Candidate         |           Decision           |                                                                                                                                       Reason                                                                                                                                       |
|--------------------------|------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Site generator           | Astro (MIT)                  | Static HTML without client JavaScript, a fully custom start page next to Markdown pages, no front matter, an official sitemap integration, Dependabot support. Hugo (a binary that Dependabot cannot update), Jekyll (Ruby) and Starlight (a documentation theme) were not chosen. |
| README sections as pages | `marked` (MIT)               | Renders the sections of the README at build time, so that each fact has one source.                                                                                                                                                                                                |
| Pixel display font       | `@fontsource/press-start-2p` | SIL Open Font License 1.1; bundled as WOFF2 and self-hosted, nothing is loaded from another host.                                                                                                                                                                                  |
| Image formats            | `sharp` (Apache 2.0)         | Astro's image service converts the pictures of the game to AVIF and WebP, and the picture script cuts the preview picture.                                                                                                                                                         |
| Link check               | `linkinator` (MIT)           | Checks the internal links and fragments of the built site.                                                                                                                                                                                                                         |

## Assets of other projects

Assets are taken over only with a proven GPL-compatible licence ([AGENTS.md section 8](../AGENTS.md)).

### Tile sets of MicropolisCore ([#382](https://github.com/dheid/micropolis/issues/382), checked 2026-12-13)

[`content/micropolis/tilesets/`](https://github.com/SimHacker/MicropolisCore/tree/main/content/micropolis/tilesets)
in MicropolisCore holds Windows resources of eight sets (tiles, sprites, tool bar images, scenario pictures, icons).

|                                          Set                                          |                     Licence                     |  Decision   |
|---------------------------------------------------------------------------------------|-------------------------------------------------|-------------|
| `classic`, `classic95`                                                                | none proven for the files in this folder        | do not take |
| `ancientasia`, `medievaltimes`, `wildwest`, `futureusa`, `futureeurope`, `mooncolony` | none; graphics sets of the publisher of SimCity | do not take |

- Origin: added in commit `ee9e1b1` (February 2024) without a note on source or licence. The MicropolisCore
  maintainer calls them "Maxis" packs from their own archives
  ([SimHacker/MicropolisCore#9](https://github.com/SimHacker/MicropolisCore/issues/9)). Maxis published SimCity.
- The GPL release by Electronic Arts is the source code of the Unix version; these Windows files are not part of it,
  so the licence of the MicropolisCore repository does not show that they are free.
- The classic graphics of this game do not come from this folder.
- The PNG tile sets of [SimHacker/MicropolisCore#3](https://github.com/SimHacker/MicropolisCore/pull/3) mostly carry the
  same themes and no licence of their own either: do not take them.

The themes (ancient Asia, medieval, wild west, future, moon colony) are free to use as ideas for own graphics, see
[ROADMAP.md](ROADMAP.md).

### Manual of the GPL release ([#287](https://github.com/dheid/micropolis/issues/287), checked 2026-12-14)

**Decision (2026-12-15, [#287](https://github.com/dheid/micropolis/issues/287)): no text of this manual is taken over.**
The player manual on the website ([#126](https://github.com/dheid/micropolis/issues/126),
[#127](https://github.com/dheid/micropolis/issues/127)) is written anew from the engine code; the pages below only served
as an outline and a checklist of topics, so the notices of Electronic Arts do not have to be repeated in the manual. A
single short factual sentence may still be reused if it is checked against the engine, names its source in the file, is
listed here and keeps the notices and the mark as modified; none is used so far.

|                  Pages                   |                                           Use                                            |
|------------------------------------------|------------------------------------------------------------------------------------------|
| `intro`, `tutorial`, `reference`         | outline of the manual chapters of [#126](https://github.com/dheid/micropolis/issues/126) |
| `inside`, scenarios and disasters        | outline for [#127](https://github.com/dheid/micropolis/issues/127)                       |
| `credits`                                | the names may be taken over, keep the roles                                              |
| `history` (by Cliff Ellis), bibliography | usable under the same notice, but not in the scope of the manual                         |

- The manual says "citizens", not "Sims", and leaves out the old Unix interface and the joke entries.
- Every number is checked against the engine; the original manual swaps the costs of stadium and seaport compared with
  `MicropolisTool` (stadium 5,000, seaport 3,000), which the manual here follows.
- The pages contain no images; the manual uses the pictures the website draws with the playtest
  ([#128](https://github.com/dheid/micropolis/issues/128)) and the tool icons of the game.

### Documentation of MicropolisCore (checked 2026-12-14)

[`documentation/`](https://github.com/SimHacker/MicropolisCore/tree/main/documentation) in MicropolisCore states no
licence of its own; the repository licenses only its code under GPL-3.0. Text is therefore taken over only where its
origin in the GPL release is proven, as for the tile sets above; ideas and facts are free, and links are always fine.

|                                   Content                                   |                                                Origin                                                |                                                                                       Decision                                                                                        |
|-----------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `manual/`                                                                   | identical with `micropolis-activity/manual/` of the GPL release; only the credits add Albert Hofkamp | use the copy of the GPL release, see [above](#manual-of-the-gpl-release-287-checked-2026-12-14)                                                                                       |
| `notes/engine/SIMULATOR.txt`, `Tiles.txt`                                   | C++ engine of the GPL release (2008; `Tiles.txt` by Albert Hofkamp)                                  | usable as references; `SimulationSchedule`, `TileConstants` and `tiles.rc` stay the source of truth                                                                                   |
| other files of `notes/engine/` and `notes/legacy/` that the GPL release has | GPL release                                                                                          | usable, but outdated (Tcl, Python, OLPC); not taken over                                                                                                                              |
| `talks/har-2009/`, `historical/`, `designs/`                                | writing of Don Hopkins and others, no licence                                                        | link only ([HISTORY.md](HISTORY.md)); designs serve as ideas, as in [#380](https://github.com/dheid/micropolis/issues/380) and [#459](https://github.com/dheid/micropolis/issues/459) |
| `box-art/`, `teachers-guides/`, `notes/legacy/outline.txt`                  | copyright of the publisher and of third parties                                                      | do not take                                                                                                                                                                           |
| `notes/city-save-files.md`                                                  | MicropolisCore                                                                                       | do not take: it calls the funding values floats and the map row-major; [SAVE_FORMAT.md](SAVE_FORMAT.md) is right                                                                      |

