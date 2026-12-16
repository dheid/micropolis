# Migration to Gradle and Compose Multiplatform

Micropolis moves its build from Maven to Gradle and its front end from Swing to Compose Multiplatform, so that the
same interface can later run as an Android app. This file holds the decisions, the plan and the rules for the time of
the migration. Read it before you change a build file, the front end or anything for Android. When a milestone is
done, its section shrinks to what stays true afterwards.

## Decisions

Made by the maintainer on 2026-12-16:

- **Compose Multiplatform replaces Swing and FlatLaf**, directly and without a spike. Desktop comes first, Android
  follows; iOS is deferred, because it has no JVM and would need the engine in Kotlin. The evaluation is in
  [LIBRARIES.md](LIBRARIES.md).
- **Compose Desktop has no screen reader support on Linux** (only Windows and macOS); the maintainer accepts this gap.
- **Kotlin only where Compose requires it**: `@Composable` functions, thin adapters from Java models to Compose state,
  drawing in a Compose `Canvas`, Compose UI tests and the entry points that call `setContent`. Everything else stays
  Java: foundation, gameplay, client, playtest, all logic of the front end (in `micropolis-presentation-client`),
  sound, files and settings. Gradle build scripts and convention plugins are Kotlin DSL; they stay declarative, and
  real build logic becomes a tested Java class.
- **The whole build moves to Gradle**, not only the front end, because the Compose compiler and the Android Gradle
  Plugin have no supported Maven path and two build tools would double the CI rules. The earlier measurement in
  [BUILD.md](BUILD.md) ("Gradle would save only 10–20 s") was about speed alone.
- **Android**: `compileSdk` and `targetSdk` 37 (Android 17) are required; `minSdk` is lower, with 26 as the working
  value, until the Android check ([#733](https://github.com/dheid/micropolis/issues/733)) shows what it costs.
- **Gradle details**:
  - Gradle grows next to Maven, checked by a CI job that is not required, and takes over after a parity check.
  - Local builds format with Spotless as today; CI only checks the formatting.
  - Outputs go to `build/`; the player JAR to `build/libs/micropolis-<version>.jar` in the repository root.
  - The Gradle wrapper JAR is the only committed binary, validated in CI ([SUPPLY_CHAIN.md](SUPPLY_CHAIN.md)).
  - The PMD baseline is removed before, because Gradle's PMD plugin has none.
  - Local build cache on; CI with a dependency cache, and of the build cache only the compiled `build-logic`
    ([BUILD.md](BUILD.md#gradle-ci-caches)).
  - Gradle downloads no JDK; it runs on the installed JDK 25 and compiles for release 21.
  - No `gradle/verification-metadata.xml`, because Dependabot does not maintain it and its automatic merges would
    break.

## Milestones

1. [Gradle build](https://github.com/dheid/micropolis/milestone/25): planned, see below.
2. Kotlin foundation (Kotlin in the build, ktfmt, detekt, coverage, Kotlin rules in AGENTS.md): not planned yet.
3. Compose front end on the desktop, replacing Swing step by step: not planned yet.
4. Android app: not planned yet.

The [Android preparation](https://github.com/dheid/micropolis/milestone/8) continues meanwhile and should be done
before milestone 3: every piece of logic that moves into `micropolis-presentation-client` makes a composable thinner.

## Milestone 1: Gradle build

The order of work and which issues can run in parallel is in the milestone's description.

|                            Issue                            |                                           What                                            |
|-------------------------------------------------------------|-------------------------------------------------------------------------------------------|
| [#717](https://github.com/dheid/micropolis/issues/717)      | remove the PMD baseline (still with Maven)                                                |
| [#718](https://github.com/dheid/micropolis/issues/718)      | wrapper, settings, version catalog, one empty convention plugin per topic, preview CI job |
| [#719](https://github.com/dheid/micropolis/issues/719)      | compile all modules                                                                       |
| [#720](https://github.com/dheid/micropolis/issues/720)      | Error Prone and NullAway                                                                  |
| [#721](https://github.com/dheid/micropolis/issues/721)      | tests as Surefire runs them                                                               |
| [#722](https://github.com/dheid/micropolis/issues/722)      | coverage gates and aggregate report                                                       |
| [#723](https://github.com/dheid/micropolis/issues/723)      | PMD and SpotBugs                                                                          |
| [#724](https://github.com/dheid/micropolis/issues/724)      | Spotless                                                                                  |
| [#725](https://github.com/dheid/micropolis/issues/725)      | player JAR, its tests and the SBOM                                                        |
| [#726](https://github.com/dheid/micropolis/issues/726)      | dependency review and OSV-Scanner for Gradle                                              |
| [#727](https://github.com/dheid/micropolis/issues/727)      | parity check against Maven and time measurement                                           |
| [#728](https://github.com/dheid/micropolis/issues/728)–#731 | the switch in one pull request: CI, packaging and releases, documentation, removing Maven |
| [#732](https://github.com/dheid/micropolis/issues/732)      | test fixtures instead of shared test output                                               |
| [#733](https://github.com/dheid/micropolis/issues/733)      | Android check with lint and D8 in every pull request                                      |

## Rules during the migration

- **Maven is the build of record** until the switch (#728–#731) is merged: the commands of AGENTS.md section 3 apply,
  and the Gradle job in CI is only a preview.
- **Keep both builds in step**: a dependency or plugin version changed in a POM during the parallel phase is changed in
  `gradle/libs.versions.toml` too (and the lock files, [BUILD.md](BUILD.md#gradle-lock-files)), and the other way round; Dependabot still updates only the POMs until #729. The same
  holds for a coverage gate (`jacoco.minimum.line.coverage` in the POM, `coverageGate` in the module's `build.gradle.kts`).
- **One topic, one file**: each issue of steps 2–4 changes only its own convention plugin in `build-logic`, so that
  they can run in parallel.
- **Freeze during the switch**: from #727 until #731 is merged, no other pull request changes build files, and the
  release pull request of release-please is not merged.
- **Older issues name Maven commands** (`mvnd -B spotless:apply`, `mvnd -B verify -pl …`): after the switch, use the
  Gradle command of AGENTS.md section 3 that does the same.
- **No new Swing features**: issues that would change Swing or AWT code carry the label `blocked` until milestone 3 is
  planned (since 2026-12-15). Logic that needs no UI toolkit still goes into `micropolis-presentation-client`.
- **Android compatibility**: foundation, gameplay and client use no JDK API that Android lacks
  (`AndroidApiArchitectureTest`), and the bytecode stays at release 21; raise it only when the Android check (#733) is
  green with the new level.

## Carry over from Maven

Settings that are easy to lose; each issue ports its share, and #727 checks the result. The reasons are next to them
in `pom.xml` and in [BUILD.md](BUILD.md).

- Compiler: release 21, the `-Xlint` list, warnings as errors, Lombok, JSpecify, the Error Prone and NullAway flags,
  the `--add-exports` of `.mvn/jvm.config` (#719, #720).
- Enforcer: JDK 25 or later, dependency convergence (#718, #719).
- Tests: the JVM options of Surefire's `argLine` (`-Xshare:off` among them), the system properties
  (`java.awt.headless`, logging configuration, `jazzer.hooks`, `slf4j.internal.verbosity`), four forks, the pinned
  `junit-platform-launcher`, no failure when a `--tests` filter matches nothing in a module (#719, #721).
- Shared test classes of foundation, client, subsystems and views; `Automatic-Module-Name` of `micropolis-testing`
  (#719, later #732).
- Resources: the placeholders of `build.properties`, the root `LICENSE` in the client (#719, #725).
- Analysis before the tests; PMD on main and test code, SpotBugs on main code only (#723).
- Coverage gate per module, CSV reports for the CI artifact `module-coverage`, the aggregate report (#722).
- Spotless excludes, `.claude/worktrees/**` above all (#724).
- Player JAR: exclusions, appended licenses, the own `LICENSE` and `NOTICE`, every manifest entry, `Build-Time` as the
  commit time, the commit hash without the `git` binary, the JAR tests after the JAR, the SBOM file name (#725).

## Pitfalls

- **Versions**: the Gradle version must suit the newest Android Gradle Plugin for API 37, and both must run on JDK 25
  (#718, #733).
- **Logging in the player JAR**: without `mergeServiceFiles()` SLF4J loses its backend and the game logs nothing,
  without any error (#725).
- **Security checks**: GitHub's dependency graph cannot read Gradle build scripts, and the OSV-Scanner may not read
  the version catalog; without #726 both stop seeing the game's dependencies silently.
- **`--warning-mode=fail`** (CI only, [BUILD.md](BUILD.md#gradle-lock-files)) also fails on deprecations of plugins after a Gradle update, so Dependabot pull requests
  for the wrapper may need manual work.
- **Cached results**: `UP-TO-DATE` and `FROM-CACHE` are real results of the same inputs, not skipped work; `--rerun`
  forces a task to run.
- **Resource filtering**: `expand()` cannot replace Maven placeholders with dots such as `${project.version}`; use plain
  replacement while Maven still reads the same file.
- **Required checks**: branch protection requires CI jobs by name; the switch keeps every job name.
- **AUR**: Arch's `gradle` package has another version than the wrapper; the PKGBUILD uses the wrapper.
- **Guava**: Gradle picks `guava-android` for Android and `guava` (JRE) for the JVM through Guava's module metadata.
- **Outdated knowledge**: models may know older Gradle, Android Gradle Plugin or Compose APIs. Check the current
  documentation linked in the issues before using a plugin ID or DSL call from memory.

## Later milestones (not planned yet)

Collected while planning milestone 1, to be decided when the milestones are planned:

- **Compose module**: one module, the only one with Kotlin; an architecture rule allows Kotlin classes
  (`kotlin.Metadata`) only there. It has an Android target from the start, so that every composable in `commonMain`
  is compiled for Android in every build; desktop-only APIs (`ComposePanel`, windows, menus, file dialogs) stay in
  `jvmMain`.
- **Path**: Compose panels inside the Swing window (`ComposePanel`, step by step, with known focus and scaling friction)
  or two complete front ends with a start switch – open.
- **Map drawing** in a Compose `Canvas` with a cached layer that redraws only changed tiles, measured as
  [PERFORMANCE.md](PERFORMANCE.md) requires; the golden images of `RenderingTest` will be drawn again, because Skia
  differs from Java2D. The learning about missing fonts on Linux (AGENTS.md section 12) applies to Skia too.
- **Look**: Material 3 with the colors of the classic theme; the game graphics of the classic mode stay as they are.
- **Android 17**: adaptive layout without fixed orientation or aspect ratio, edge-to-edge with insets, predictive back,
  input without hover or right click (#584), TalkBack semantics.
- **Android adapters** of existing interfaces: settings (`PreferenceStore`, Android has no `java.util.prefs` backend),
  sound (`SoundOutput`, no `javax.sound`), files through the Storage Access Framework, an SLF4J backend; no native
  libraries of our own.
- **Issues labeled `blocked`**: sort them out together when milestone 3 is planned, and decide which Swing-only features
  are dropped.
- **Distribution** of the app: [#586](https://github.com/dheid/micropolis/issues/586).

