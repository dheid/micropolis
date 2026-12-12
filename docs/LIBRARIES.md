# Own code, JDK or library?

The rule is in [AGENTS.md section 5.7](../AGENTS.md). This file records the decision for every candidate from
[issue #154](https://github.com/dheid/micropolis/issues/154) and later ones, so that nobody has to evaluate them again without a new
reason.

|                Candidate                 |          Decision          |                                                               Reason                                                                |
|------------------------------------------|----------------------------|-------------------------------------------------------------------------------------------------------------------------------------|
| Logging (`printStackTrace`)              | JDK `System.Logger`        | Built in and enough for an offline game; SLF4J and Logback would add dependencies without a use.                                    |
| Colors (`ColorParser`)                   | `Color.decode`, partly     | The JDK has no parser for `rgba(r,g,b,a)`, which the bundles use, so that part stays.                                               |
| Properties and strings                   | JDK (already)              | `Properties` and `ResourceBundle` are used.                                                                                         |
| Tile specifications (`tiles.rc`)         | keep `TileSpec` scanner    | It is a custom notation inside a properties file; Jackson, Gson or TOML would require rewriting the data file and its inheritance.  |
| Command line arguments                   | nothing to replace         | The game takes no arguments, so picocli has no job.                                                                                 |
| Sound                                    | keep `javax.sound`         | The JDK already plays the WAV effects; no audio library is needed.                                                                  |
| Collections and utilities                | JDK                        | `Math.clamp`, `Arrays.copyOf`, `Map.computeIfAbsent`; Guava would add nothing we need.                                              |
| Accessors, constructors, equality        | Lombok (compile only)      | MIT license, actively maintained; records cannot replace mutable classes and enums.                                                 |
| City file I/O                            | JDK `java.nio.file`        | The byte format is our own contract ([SAVE_FORMAT.md](SAVE_FORMAT.md)).                                                             |
| `CityDimension`, `BuildingInfo`          | records                    | Plain immutable values.                                                                                                             |
| `CityLocation`, `CityRect`               | keep classes               | They are mutated by the simulation and the tools.                                                                                   |
| Drag-to-scroll limits (`OverlayMapView`) | keep `Math.max/min`        | The upper limit can be below zero, where `Math.clamp` throws.                                                                       |
| Static analysis: PMD (#133)              | add                        | Finds design, complexity, unused code and test smells that Error Prone, SpotBugs and Spotless do not report.                        |
| Static analysis: Checkstyle (#133)       | do not add                 | Its strength is style, which google-java-format already enforces; PMD covers the useful rest.                                       |
| Commit hash of the build (#244)          | git-commit-id-maven-plugin | Build only; works without the `git` binary and in source archives. Calling `git` from a script would not work on all three systems. |

