# Compose, Kotlin and the way to Android

Micropolis is built with Gradle and drawn with Compose Multiplatform, so that the same interface can run as an Android
app. This file holds the decisions behind that, the rules for Kotlin and composables, and what the Android app still
needs. Read it before you change the front end or anything for Android. How the build works is in
[BUILD.md](BUILD.md), the modules in [ARCHITECTURE.md](ARCHITECTURE.md).

## Decisions

Made by the maintainer on 2026-12-16 and 2026-12-17:

- **Compose Multiplatform is the UI toolkit** on every platform. Desktop came first, Android follows; iOS is deferred,
  because it has no JVM and would need the engine in Kotlin. The evaluation is in [LIBRARIES.md](LIBRARIES.md).
- **Compose Desktop has no screen reader support on Linux** (only Windows and macOS); the maintainer accepts this gap.
- **Kotlin only where Compose or Android requires it**: `@Composable` functions, thin adapters from Java models to
  Compose state, drawing in a Compose `Canvas`, shaders, Compose UI tests and the entry points that call `setContent`.
  Everything else stays Java: foundation, gameplay, client, playtest, all logic of the front end (in
  `micropolis-presentation-client`), sound, files and settings. Gradle build scripts and convention plugins are Kotlin
  DSL; they stay declarative, and real build logic becomes a tested Java class.
- **Android**: `compileSdk` and `targetSdk` 37 (Android 17), `minSdk` 35: the Android check
  ([#733](https://github.com/dheid/micropolis/issues/733)) found 61 uses of newer APIs at 26, see
  [ARCHITECTURE.md](ARCHITECTURE.md#android-check-with-d8).
- **One player JAR for all desktop systems**: it carries Compose with the native Skiko libraries of Linux, Windows and
  macOS on x64 and arm64 (`ShadedJarComposeTest`), so that `java -jar` works everywhere; each package built by jpackage
  and the snap carry only those of their own system (`keep_own_skiko` in `packaging/package.sh`).
- **Kotlin analysis without detekt for now**: detekt 2.0, the version for current Kotlin, has only alpha releases, and
  AGENTS.md 5.7 allows only stable libraries. Until then the Kotlin compiler (warnings as errors) and Android Lint with
  the Compose checks analyze the Kotlin code ([#777](https://github.com/dheid/micropolis/issues/777)).

## State

The Gradle build ([milestone 25](https://github.com/dheid/micropolis/milestone/25)), the Kotlin and Compose foundation
([milestone 26](https://github.com/dheid/micropolis/milestone/26)) and the Compose front end
([milestone 27](https://github.com/dheid/micropolis/milestone/27), release 3.0.0) are done: the game is a Compose
`application { }` (`GameApplication`), its dialogs are state of `DialogHost`, and every question to the player is
asynchronous. Their history is in the closed issues of those milestones. Open follow-ups: screenshots of the
documentation ([#843](https://github.com/dheid/micropolis/issues/843)), the accessibility and desktop convention check
([#844](https://github.com/dheid/micropolis/issues/844)), the manual check of shortcuts, focus and window events
([#859](https://github.com/dheid/micropolis/issues/859)), the scroll bars of the map
([#907](https://github.com/dheid/micropolis/issues/907)), the mini map legend for screen readers
([#909](https://github.com/dheid/micropolis/issues/909)) and test scenes drawn from another thread
([#932](https://github.com/dheid/micropolis/issues/932)).

## Milestone 4: Android app

Not scheduled yet. The plan is what the app needs from the modules as they are today (checked 2026-12-18):

- **Ready**: foundation, gameplay and client are free of desktop APIs, compile for Android with D8 and are linted
  against it in the job `Android check` (`micropolis-android-check`, `AndroidApiArchitectureTest`). The composables in
  `commonMain` of `micropolis-presentation-compose` compile for the Android target in the same job.
- **Composables to move or split**: most composables of the game live in `jvmMain` (the map, mini map, graphs,
  evaluation, messages, side panel, settings, `MicropolisTheme`, `GuiText`). Those that use no desktop API move to
  `commonMain`; desktop-only stays in `jvmMain` and needs an Android counterpart: the application and its windows
  (`GameApplication`, the `DialogWindow`s of `DialogHost`), the file dialog (`CityFileDialog`), the screens
  (`Screens.kt`), the AWT key codes of the shortcuts (`KeyNames`), the wheel of the map (`MapPointerInput` reads AWT's
  `MouseWheelEvent`), the clipboard (`AboutDialog`) and the `EventThreadScheduler`, which runs on the AWT event thread
  ([desktop APIs](ARCHITECTURE.md#desktop-apis-of-the-front-end)).
- **Adapters of existing interfaces**: sound (`SoundOutput` of the foundation; `MixedSoundOutput` uses `javax.sound`),
  stored settings (`PreferenceStore` of the client; `JavaPreferenceStore` uses `java.util.prefs`), the browser
  (`Browser`), the scheduler (`Scheduler`) and an SLF4J backend; no native libraries of our own.
- **Files**: `UserPrompts` returns the chosen city as a `java.io.File`, but Android's Storage Access Framework gives
  content URIs, so the choosers or `CityFiles` need a stream-based variant.
- **Lifecycle**: window events reach the client through the toolkit-free `WindowReactions` (`shown`, `closeRequested`,
  `activeChanged`, `foregroundChanged`, `minimizedChanged`), which an `Activity` can call from its lifecycle.
- **Dialogs**: the questions to the player are already asynchronous (`UserPrompts` returns `CompletionStage`s), which
  fits Android dialogs that never block.
- **Drawing**: the shaders of the map are written in the language that Android's `RuntimeShader` (AGSL) accepts too
  ([PERFORMANCE.md](PERFORMANCE.md)).
- **Android 17**: adaptive layout without fixed orientation or aspect ratio, edge-to-edge with insets, predictive back,
  input without hover or right click (#584), TalkBack semantics.
- **Distribution** of the app: [#586](https://github.com/dheid/micropolis/issues/586).

## Rules

- **Android compatibility**: foundation, gameplay and client use no JDK API that Android lacks
  (`AndroidApiArchitectureTest`), and the bytecode stays at release 21; raise it only when the Android check (module
  `micropolis-android-check`, job `Android check`) is green with the new level
  ([ARCHITECTURE.md](ARCHITECTURE.md#android-check-with-d8)).
- **Do not add to the Android work**: a new composable goes to `commonMain` unless it needs a desktop-only API, and a
  new desktop-only API gets a small interface in the client, so that the Android app only has to add an adapter.
- **One topic, one file**: a convention plugin in `build-logic` holds one topic of the build (compiler, tests, coverage,
  analysis, formatting, player JAR), so that changes to different topics do not collide.

## Composable rules

For every new or changed composable:

- **Logic stays Java**: decisions, state and calculations belong in `micropolis-presentation-client`, with tests
  (AGENTS.md 5.4a); the composable only shows state and passes on input.
- **Where the code goes**: composables in `commonMain` of `micropolis-presentation-compose`, unless they need a
  desktop-only API (windows, menus, file dialogs, `java.awt`), which goes to `jvmMain`. Every window and dialog is a
  `Window` or `DialogWindow` of the Compose application (`GameApplication`, `DialogHost`), and the composables wrap
  their content in `MicropolisTheme`: the Material 3 colors of the chosen theme, built from `InterfaceColors`.
  `micropolis-presentation-window` only wires the parts and asks through Java interfaces, because Java cannot build a
  composable lambda.
- **Showing model state**: `rememberModelState` (`ModelState.kt`) reads a value of a Java model and keeps it current while
  the composable is in the composition; it subscribes to the model's listener interface and unsubscribes when the
  composable leaves or the model is replaced, so a discarded city is released (`ModelStateTest`, `ReleaseProbe`).
- **Tests**: a Compose UI test (`runComposeUiTest`, semantics) per behavior, a golden image (without text, because
  Skia draws fonts differently on each system) for what the composable draws itself, a `ReleaseProbe` test for
  everything that listens to a Java model, and the coverage gate of the compose module. The window and application
  classes are untested adapters; `MainWindow` only knows the `GameWindow` interface, so `MainWindowTest` builds it with a
  fake window.
- **Accessibility**: every control has a name for screen readers (`contentDescription` or text semantics), is reachable
  and usable by keyboard in a sensible focus order, and nothing is told by color alone (AGENTS.md 6.4).
- **Show it**: the pull request shows a screenshot before and after (`/play-check`; Skiko needs
  `SKIKO_RENDER_API=SOFTWARE` under Xvfb). A composable with a rendering test (`BudgetContentRenderingTest`) leaves its
  pictures in `micropolis-presentation-compose/build/reports/compose-shots/`, which needs no display.

## Kotlin rules

Kotlin follows the rules of AGENTS.md for Java wherever they apply (naming, design, tests with JUnit Jupiter and
AssertJ, one assertion per test, no suppressions); these are the differences:

- **Only in `micropolis-presentation-compose`** and the future Android app module, and there only what Compose or
  Android requires (see Decisions). Logic that a composable needs but that needs no UI toolkit goes into Java in
  `micropolis-presentation-client`, where it is tested and reaches every platform.
- **Explicit API mode** (`explicitApi()`): public declarations state their visibility and type. Local `val`s may infer
  their type; `var` only where a value really changes.
- **Warnings are errors** (`allWarningsAsErrors`), as for javac.
- **Null safety**: no `!!`; the Java modules are `@NullMarked`, and the compiler reads their JSpecify annotations
  strictly (`-Xjspecify-annotations=strict`), so a Java value that can be `null` is `@Nullable` there.
- **Formatting**: ktfmt with Google style, as for the build scripts.
- **Composables**: stateless where possible (state passed in, events passed out); a `Modifier` parameter named
  `modifier` as the first optional parameter; every visible text from the ResourceBundles of the client, never a
  literal.

## Pitfalls

More, found while working, are in [LEARNINGS.md](LEARNINGS.md#compose-and-its-tests).

- **Compose and JPMS**: the Compose libraries have no module names and split packages, so they do not work on the
  module path; the window module and the painter run from the class path
  ([#773](https://github.com/dheid/micropolis/issues/773)). The other modules stay JPMS.
- **Two artifacts with one name**: `runtime-saveable-desktop` exists in the groups `androidx.compose.runtime` and
  `org.jetbrains.compose.runtime`; copying JARs into one folder by file name loses one (`NoClassDefFoundError:
  SaveableStateRegistry`), which matters for the player JAR and for jpackage.
- **Skiko's library folder**: Skiko unpacks its library to `~/.skiko`, in the snap to `${SNAP_USER_DATA}/.skiko`
  through `skiko.data.path`, because the home interface hides hidden folders, and in the Flatpak to the cache folder of
  the app, because the sandbox drops `~/.skiko` when the game ends.
- **Checking a composable change**: one call builds everything the change touches, for example `./gradlew
  :micropolis-presentation-compose:build :micropolis-presentation-window:build :micropolis-distribution:build`;
  `-p <module>` before each task name only prints the Gradle help.
- **Versions**: the Gradle version must suit the newest Android Gradle Plugin for API 37, and both must run on JDK 25
  (#733).
- **Keys of dialogs and menus** (#859): a window without a focused control hands a key to no `onPreviewKeyEvent`, so
  every dialog focuses a control when it opens; and Escape on a focused menu item only takes its focus, so the menu
  closes it in its own preview handler.
- **Dialog sizes**: a dialog window packs to its content and `DialogButtons` scrolls that content, so a part of it
  that scrolls itself needs a maximum height (a scroll inside a scroll with no bound throws) and no vertical weight;
  test it with `DialogFitsTest`.
- **The menu bar of the system** ([#941](https://github.com/dheid/micropolis/issues/941)): on macOS the menus are
  Compose's `MenuBar` (`NativeMenuBar`), which reaches the menu bar at the top of the screen only with the system
  property `apple.laf.useScreenMenuBar`, set by `GameApplication.run` before the first window. About, Settings and Quit
  leave the menus of the game (`MenuRole`, `ApplicationMenu.gameMenus`) for the application menu, whose items call the
  handlers of `java.awt.Desktop`; without a quit handler macOS would end the program without asking about unsaved
  changes. The native items take the Command key for Ctrl (`nativeShortcut`); shortcuts without Ctrl stay with the
  window, so that they do not run twice. Elsewhere `GameMenuBar` draws a flat bar that underlines the mnemonics while
  Alt is held (`MenuBarState.track`). The native bar needs a window, so it is checked by hand on macOS; the flat bar is
  drawn by `MenuBarShotTest` into `build/reports/compose-shots/`.
- **Logging in the player JAR**: without `mergeServiceFiles()` SLF4J loses its backend and the game logs nothing,
  without any error.
- **Security checks**: GitHub's dependency graph cannot read Gradle build scripts, and the OSV-Scanner may not read
  the version catalog; the dependency submission workflows and the `gradle.lockfile`s keep both seeing the game's
  dependencies ([BUILD.md](BUILD.md#gradle-lock-files)).
- **`--warning-mode=fail`** (CI only, [BUILD.md](BUILD.md#gradle-lock-files)) also fails on deprecations of plugins
  after a Gradle update, so Dependabot pull requests for the wrapper may need manual work.
- **Required checks**: branch protection requires CI jobs by name; renaming a job in `build.yml` needs the ruleset
  changed too.
- **AUR**: Arch's `gradle` package has another version than the wrapper; the PKGBUILD uses the wrapper.
- **Guava**: Gradle picks `guava-android` for Android and `guava` (JRE) for the JVM through Guava's module metadata.
- **Outdated knowledge**: models may know older Gradle, Android Gradle Plugin or Compose APIs. Check the current
  documentation before using a plugin ID or DSL call from memory.
- **Kotlin Multiplatform and the `java` plugin**: the convention plugins `micropolis.testing` and `micropolis.coverage`
  apply `java`, which Kotlin Multiplatform rejects, so the compose module configures its Test tasks with
  `micropolis.test-tasks` and its coverage with `micropolis.kotlin-coverage`, which reads the task `jvmTest` and uses
  the same `coverageGate`.
- **Android target without SDK**: Android's multiplatform plugin needs an SDK, so the compose module gets its Android
  target only when one is present and a task with `android` or `lint` in its name is asked for (or an IDE imports the
  project); `settings.gradle.kts` decides that once (extra property `androidRequested`) and the convention plugin `micropolis.kotlin-compose` applies the plugins
  `com.android.kotlin.multiplatform.library` and, because that one has no lint, `com.android.lint`. The Compose
  libraries need `compileSdk` 37.1 (a minor version of 37), so the CI job installs that platform as well.
- **CodeQL and Kotlin**: CodeQL's Kotlin extractor supports Kotlin only below 2.4.30 (CodeQL 2.27.7 on the runner),
  so the pinned Kotlin version in `gradle/libs.versions.toml` stays below that
  ([#772](https://github.com/dheid/micropolis/issues/772)); `.github/dependabot.yml` ignores Kotlin 2.4.30 and later
  until CodeQL supports it.

