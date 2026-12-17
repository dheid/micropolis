# Migration to Gradle and Compose Multiplatform

Micropolis moved its build from Maven to Gradle and moves its front end from Swing to Compose Multiplatform, so that the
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
- **The whole build moved to Gradle**, not only the front end, because the Compose compiler and the Android Gradle
  Plugin have no supported Maven path and two build tools would double the CI rules. The earlier measurement in
  [BUILD.md](BUILD.md) ("Gradle would save only 10–20 s") was about speed alone.
- **Android**: `compileSdk` and `targetSdk` 37 (Android 17) are required; `minSdk` is lower, with 26 as the working
  value, until the Android check ([#733](https://github.com/dheid/micropolis/issues/733)) shows what it costs (61
  findings at 26 so far, see [ARCHITECTURE.md](ARCHITECTURE.md#android-check-with-d8)).
- **Gradle details**:
  - Local builds format with Spotless as today; CI only checks the formatting.
  - Outputs go to `build/`; the player JAR to `build/libs/micropolis-<version>.jar` in the repository root.
  - The Gradle wrapper JAR is the only committed binary, validated in CI ([SUPPLY_CHAIN.md](SUPPLY_CHAIN.md)).
  - PMD has no baseline, because Gradle's PMD plugin has none.
  - Local build cache on; CI with a dependency cache, and of the build cache only the compiled `build-logic`
    ([BUILD.md](BUILD.md#gradle-ci-caches)).
  - Gradle downloads no JDK; it runs on the installed JDK 25 and compiles for release 21.
  - No `gradle/verification-metadata.xml`, because Dependabot does not maintain it and its automatic merges would
    break.

## Milestones

1. [Gradle build](https://github.com/dheid/micropolis/milestone/25): done, see below.
2. Kotlin foundation (Kotlin in the build, ktfmt, detekt, coverage, Kotlin rules in AGENTS.md): not planned yet.
3. Compose front end on the desktop, replacing Swing step by step: not planned yet.
4. Android app: not planned yet.

The [Android preparation](https://github.com/dheid/micropolis/milestone/8) continues meanwhile and should be done
before milestone 3: every piece of logic that moves into `micropolis-presentation-client` makes a composable thinner.

## Milestone 1: Gradle build (done)

The build runs on Gradle since [#751](https://github.com/dheid/micropolis/pull/751); how it works and why is in
[BUILD.md](BUILD.md), the commands are in AGENTS.md section 3. The files of the Maven build (`pom.xml`, `.mvn/`,
`mvnw`) were removed in [#731](https://github.com/dheid/micropolis/issues/731). The step-by-step history is in the
closed issues #717–#731 and #750.

## Rules

- **One topic, one file**: a convention plugin in `build-logic` holds one topic of the build (compiler, tests, coverage,
  analysis, formatting, player JAR), so that changes to different topics do not collide.
- **Older issues name Maven commands** (`mvnd -B spotless:apply`, `mvnd -B verify -pl …`): use the Gradle command of
  AGENTS.md section 3 that does the same.
- **No new Swing features**: issues that would change Swing or AWT code carry the label `blocked` until milestone 3 is
  planned (since 2026-12-15). Logic that needs no UI toolkit still goes into `micropolis-presentation-client`.
- **Android compatibility**: foundation, gameplay and client use no JDK API that Android lacks
  (`AndroidApiArchitectureTest`), and the bytecode stays at release 21; raise it only when the Android check
  ([#733](https://github.com/dheid/micropolis/issues/733), module `micropolis-android-check`, running in CI since
  2026-12-17) is green with the new level; it currently reports 61 findings for `minSdk` 26, which wait for a decision
  ([ARCHITECTURE.md](ARCHITECTURE.md#android-check-with-d8)).

## Pitfalls

- **Versions**: the Gradle version must suit the newest Android Gradle Plugin for API 37, and both must run on JDK 25
  (#733).
- **Logging in the player JAR**: without `mergeServiceFiles()` SLF4J loses its backend and the game logs nothing,
  without any error.
- **Security checks**: GitHub's dependency graph cannot read Gradle build scripts, and the OSV-Scanner may not read
  the version catalog; the dependency submission workflows and the `gradle.lockfile`s keep both seeing the game's
  dependencies ([BUILD.md](BUILD.md#gradle-lock-files)).
- **`--warning-mode=fail`** (CI only, [BUILD.md](BUILD.md#gradle-lock-files)) also fails on deprecations of plugins after a Gradle update, so Dependabot pull requests
  for the wrapper may need manual work.
- **Cached results**: `UP-TO-DATE` and `FROM-CACHE` are real results of the same inputs, not skipped work; `--rerun`
  forces a task to run.
- **Required checks**: branch protection requires CI jobs by name; renaming a job in `build.yml` needs the ruleset
  changed too.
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

