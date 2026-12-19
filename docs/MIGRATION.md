# Migration to Gradle and Compose Multiplatform

Micropolis moved its build from Maven to Gradle and its front end from Swing to Compose Multiplatform (done in #842), so that the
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
- **Android**: `compileSdk` and `targetSdk` 37 (Android 17) are required; `minSdk` is 35 (maintainer decision
  2026-12-17): the Android check ([#733](https://github.com/dheid/micropolis/issues/733)) found 61 uses of newer APIs at
  26, see [ARCHITECTURE.md](ARCHITECTURE.md#android-check-with-d8).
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

Made by the maintainer on 2026-12-17:

- **Path: step by step with `ComposePanel`**. Panels and dialogs of the Swing window are replaced one by one by
  composables shown in a `ComposePanel`; the window itself is replaced last. The game stays playable after every step,
  and each step is a small issue. Not chosen: a second, complete Compose front end with a start switch.
- **Milestone 2 builds the tools and a small module**, `micropolis-presentation-compose`, with one composable and its
  tests, so that every quality gate is proven before milestone 3 changes the interface. The module stays out of the
  player JAR until milestone 3, because Compose Desktop adds the native Skiko libraries of every system.
- **Kotlin analysis without detekt for now**: detekt 2.0, the version for current Kotlin, has only alpha releases
  (2.0.0-alpha.8 on 2026-12-11), and AGENTS.md 5.7 allows only stable libraries. Until it is stable, the Kotlin
  compiler (warnings as errors) and Android Lint with the Compose checks analyze the Kotlin code; detekt follows in
  [#777](https://github.com/dheid/micropolis/issues/777).
- **Types in Kotlin**: explicit API mode, so public declarations name their visibility and type; local `val`s may
  infer their type (the Kotlin rules below).
- **Milestone 3 is one milestone**, from the first `ComposePanel` to the removal of Swing and FlatLaf, not split into
  the panels and the window.
- **One player JAR for all systems**: it carries Compose with the native Skiko libraries of Linux, Windows and macOS on
  x64 and arm64 (about 65–70 MB instead of 10 MB), so that `java -jar` works everywhere; each package built by jpackage
  and the snap carry only those of their own system.
- **Blocked issues are freed part by part**: a part is first ported one to one; when its issue is merged, the issues
  that wait for that part lose the label `blocked` ([porting rules](#porting-rules)).

## Milestones

1. [Gradle build](https://github.com/dheid/micropolis/milestone/25): done, see below.
2. [Kotlin and Compose foundation](https://github.com/dheid/micropolis/milestone/26): done except detekt
   ([#777](https://github.com/dheid/micropolis/issues/777), waiting for a stable detekt 2.0), see below.
3. [Compose front end](https://github.com/dheid/micropolis/milestone/27): done except its follow-ups, see below.
4. Android app: no milestone yet; what it needs from the current modules is [below](#milestone-4-android-app).

The [Android preparation](https://github.com/dheid/micropolis/milestone/8) is done (2026-12-17): every piece of logic
that moved into `micropolis-presentation-client` makes a composable thinner.

## Milestone 1: Gradle build (done)

The build runs on Gradle since [#751](https://github.com/dheid/micropolis/pull/751); how it works and why is in
[BUILD.md](BUILD.md), the commands are in AGENTS.md section 3. The files of the Maven build (`pom.xml`, `.mvn/`,
`mvnw`) were removed in [#731](https://github.com/dheid/micropolis/issues/731). The step-by-step history is in the
closed issues #717–#731 and #750.

## Milestone 2: Kotlin and Compose foundation (done)

Since 2026-12-17 the module `micropolis-presentation-compose` holds Kotlin and Compose Multiplatform with the same kind
of gates as the Java modules: compiler warnings as errors, ktfmt, architecture rules, tests of composables with JUnit
Jupiter on Linux and Windows, golden images, a coverage gate, the Android target with lint in the job `Android check`,
and CodeQL. The player JAR carries it with the Skiko libraries of all six systems (`ShadedJarComposeTest`). The convention plugins are described in [BUILD.md](BUILD.md), the
commands in AGENTS.md section 3, the history in the closed issues #767–#776.

## Milestone 3: Compose front end (done)

Swing was replaced part by part by composables in a `ComposePanel`, the window last, and then removed with FlatLaf
([#842](https://github.com/dheid/micropolis/issues/842), release 3.0.0): the game is a Compose `application { }`
(`GameApplication`), its dialogs are state of `DialogHost`, and every question to the player is asynchronous. What
stays true is in [ARCHITECTURE.md](ARCHITECTURE.md) (modules, the remaining desktop APIs, `ComposeArchitectureTest`),
[UI_GUIDELINES.md](UI_GUIDELINES.md) and AGENTS.md sections 5.4a and 6.3; the steps are in the closed issues #806–#842
and in the pitfalls below. Open follow-ups: screenshots of the documentation
([#843](https://github.com/dheid/micropolis/issues/843)), the accessibility and desktop convention check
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
- **Adapters of existing interfaces**: sound (`SoundOutput` of the foundation; `ClipSoundOutput` uses `javax.sound`),
  stored settings (`PreferenceStore` of the client; `JavaPreferenceStore` uses `java.util.prefs`), the browser
  (`Browser`), the scheduler (`Scheduler`) and an SLF4J backend; no native libraries of our own.
- **Files**: `UserPrompts` returns the chosen city as a `java.io.File`, but Android's Storage Access Framework gives
  content URIs, so the choosers or `CityFiles` need a stream-based variant.
- **Lifecycle**: window events reach the client through the toolkit-free `WindowReactions` (`shown`, `closeRequested`,
  `activeChanged`, `foregroundChanged`, `minimizedChanged`), which an `Activity` can call from its lifecycle.
- **Dialogs**: the questions to the player are already asynchronous (`UserPrompts` returns `CompletionStage`s), which
  fits Android dialogs that never block.
- **Android 17**: adaptive layout without fixed orientation or aspect ratio, edge-to-edge with insets, predictive back,
  input without hover or right click (#584), TalkBack semantics.
- **Distribution** of the app: [#586](https://github.com/dheid/micropolis/issues/586).

## Rules

- **One topic, one file**: a convention plugin in `build-logic` holds one topic of the build (compiler, tests, coverage,
  analysis, formatting, player JAR), so that changes to different topics do not collide.
- **No Swing**: from 2026-12-15 until #842 issues that would change Swing code carried the label `blocked` until
  milestone 3 had ported their part; since #842 no class may use Swing (`ComposeArchitectureTest`). Logic that needs no
  UI toolkit goes into `micropolis-presentation-client`.
- **Android compatibility**: foundation, gameplay and client use no JDK API that Android lacks
  (`AndroidApiArchitectureTest`), and the bytecode stays at release 21; raise it only when the Android check
  ([#733](https://github.com/dheid/micropolis/issues/733), module `micropolis-android-check`, running in CI since
  2026-12-17) is green with the new level; it is green at `minSdk` 35
  ([ARCHITECTURE.md](ARCHITECTURE.md#android-check-with-d8)).

## Porting rules

Written for the issues of milestone 3, which replaced each Swing part with a composable; all but "Port one to one" and
"Free the blocked issues" hold for every new or changed composable:

- **Port one to one**: the same content, order, texts (the same ResourceBundle keys), behavior and keyboard access as
  the Swing part, with Material 3 controls in the colors of the chosen theme. The game graphics of the classic mode stay
  pixel for pixel. No new features: the issues they belong to are freed afterwards (below).
- **Logic stays Java**: decisions, state and calculations belong in `micropolis-presentation-client`. Where the Swing
  class holds logic, move it there first, with tests, in its own commit (AGENTS.md 5.4a); the composable only shows
  state and passes on input.
- **Where the code goes**: composables in `commonMain` of `micropolis-presentation-compose`, unless they need a
  desktop-only API (windows, menus, file dialogs, `java.awt`), which goes to `jvmMain`. Since #842 every window and
  dialog is a `Window` or `DialogWindow` of the Compose application (`GameApplication`, `DialogHost`), and the composables
  wrap their content in `MicropolisTheme`: the Material 3 colors of the chosen theme, built from `InterfaceColors`.
  `micropolis-presentation-window` (class path, [#773](https://github.com/dheid/micropolis/issues/773)) only wires the
  parts and asks through Java interfaces, because Java cannot build the composable lambda.
- **Showing model state**: `rememberModelState` (`ModelState.kt`) reads a value of a Java model and keeps it current while
  the composable is in the composition; it subscribes to the model's listener interface and unsubscribes when the
  composable leaves or the model is replaced, so a discarded city is released (`ModelStateTest`, `ReleaseProbe`).
- **Tests**: a Compose UI test (`runComposeUiTest`, semantics) per behavior, a golden image (without text) for what the
  composable draws itself, a `ReleaseProbe` test for everything that listens to a Java model, and the coverage gate of
  the compose module (`build.gradle.kts`). The window and application classes are untested adapters like `MainWindow`.
- **Accessibility**: every control has a name for screen readers (`contentDescription` or text semantics), is reachable
  and usable by keyboard in a sensible focus order, and nothing is told by color alone (AGENTS.md 6.4).
- **No dead code**: delete the replaced Swing classes, their tests and resources only they use in the same pull request.
  Deleting well-tested classes can lower the coverage of the module left behind; close that gap with tests for the
  largest uncovered classes there (AGENTS.md section 12), never by lowering a gate.
- **Show it**: the pull request shows a screenshot before and after (`/play-check`; Skiko needs
  `SKIKO_RENDER_API=SOFTWARE` under Xvfb). A composable with a rendering test (`BudgetContentRenderingTest`) leaves its
  pictures in `micropolis-presentation-compose/build/reports/compose-shots/`, which needs no display.
- **Free the blocked issues**: an issue lists under "Unblocks" the issues labeled `blocked` that wait for its part.
  When its pull request is merged, remove `blocked` from them, so that they can be planned again.

## Kotlin rules

Kotlin follows the rules of AGENTS.md for Java wherever they apply (naming, design, tests with JUnit Jupiter and
AssertJ, one assertion per test, no suppressions); these are the differences:

- **Only in `micropolis-presentation-compose`**, and there only what Compose requires (see Decisions). Logic that a
  composable needs but that needs no UI toolkit goes into Java in `micropolis-presentation-client`, where it is tested
  and reaches Android without Kotlin.
- **Explicit API mode** (`explicitApi()`): public declarations state their visibility and type. Local `val`s may infer
  their type; `var` only where a value really changes.
- **Warnings are errors** (`allWarningsAsErrors`), as for javac.
- **Null safety**: no `!!`; the Java modules are `@NullMarked`, and the compiler reads their JSpecify annotations
  strictly (`-Xjspecify-annotations=strict`), so a Java value that can be `null` is `@Nullable` there.
- **Formatting**: ktfmt with Google style, as for the build scripts.
- **Composables**: stateless where possible (state passed in, events passed out); a `Modifier` parameter as the first
  optional parameter; every visible text from the ResourceBundles of the client, never a literal.

## Pitfalls

- **Static lambda fields**: the Compose compiler keeps a `@Composable` lambda without captures in a static field
  (`ComposableSingletons$<File>Kt`), which `ArchitectureTest.staticFieldsAreConstants` rejects. Read the text first
  (`val save = guiText("settings.save")`) and use it in the lambda, so that it captures. The rule only runs in
  `:micropolis-distribution:test`, so run it after a new composable.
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
- **Kotlin Multiplatform and the `java` plugin**: the convention plugins `micropolis.testing` and `micropolis.coverage`
  apply `java`, which Kotlin Multiplatform rejects; the compose module needs their settings without the plugin. The
  Test tasks are configured by `micropolis.test-tasks`, which applies no plugin and which the compose module uses
  directly ([#770](https://github.com/dheid/micropolis/issues/770)); coverage is configured by `micropolis.kotlin-coverage`, which reads the task `jvmTest` and uses the same `coverageGate` ([#774](https://github.com/dheid/micropolis/issues/774)).
- **Compose and JPMS**: the Compose libraries do not work on the module path; the window module (and the painter) run
  from the class path ([Notes for milestones 3 and 4](#notes-for-milestones-3-and-4), result of
  [#773](https://github.com/dheid/micropolis/issues/773)).
- **Android target without SDK**: Android's multiplatform plugin needs an SDK, so the compose module gets its Android
  target only when one is present; `settings.gradle.kts` detects the SDK once (extra property `androidSdkPresent`, also
  used for `micropolis-android-check`) and the convention plugin `micropolis.kotlin-compose` applies the plugins
  `com.android.kotlin.multiplatform.library` and, because that one has no lint, `com.android.lint`
  ([#771](https://github.com/dheid/micropolis/issues/771)). The Compose libraries need `compileSdk` 37.1 (a minor
  version of 37), so the CI job installs that platform as well; its lint runs the checks that the AndroidX AARs bring
  (runtime, ui, foundation, material3, animation …).
- **CodeQL and Kotlin**: CodeQL's Kotlin extractor supports Kotlin only below 2.4.30 (CodeQL 2.27.7 on the runner),
  so the pinned Kotlin version in `gradle/libs.versions.toml` stays below that
  ([#772](https://github.com/dheid/micropolis/issues/772)); `.github/dependabot.yml` ignores Kotlin 2.4.30 and later
  until CodeQL supports it. Whether CodeQL extracted the Kotlin code shows in its database: the file list in `src.zip`
  of `gh api repos/dheid/micropolis/code-scanning/codeql/databases/java -H 'Accept: application/zip'` contains
  `GameTitle.kt` (checked 2026-12-17).
- **Golden images of composables** contain no text, because Skia draws fonts differently on Linux and Windows.
- **Shortcuts and focus around a `ComposePanel`** (history: replaced by the Compose application in #842, below) ([#816](https://github.com/dheid/micropolis/issues/816)): the focus
  owner inside a `ComposePanel` is a canvas of the Skia layer, not a `JComponent`, so Swing's menu accelerators and the
  input maps of the root pane do not see its keys. `forwardShortcuts` (`jvmMain`) registers a key event post-processor
  while the panel is displayable and passes unconsumed Ctrl, Alt, Meta and F1–F12 key presses to
  `SwingUtilities.processKeyBindings`; every panel factory calls it, so panels need no code of their own. Plain keys stay
  with the composable. `ToolKeys` (client) gets its keys from the `onKeyEvent` of the main window. The real keyboard
  path (a menu accelerator and Tab and Shift+Tab with the focus in a panel) cannot run headless, and a robot cannot
  type on this machine's sandboxed Wayland session, so check it by hand with the About dialog.
- **Keys and menus in the Compose window** (history: the `JDialog` hosts and `passToSwing` are gone since #842, below) ([#838](https://github.com/dheid/micropolis/issues/838),
  [#839](https://github.com/dheid/micropolis/issues/839)): the main window is a `ComposeWindow` (`GameWindow`) with all
  parts in one composition and the dialogs still `JDialog` hosts. The menus are data of the client (`MainMenu`,
  `MenuState`, `MenuCommand`; the keys as `Shortcut`s named as in `GuiStrings`), which `GameMenuBar` turns into the
  Compose `MenuBar` (the system menu bar on macOS) and draws again when the state changes. The `onKeyEvent` of the
  window gives every key that no composable used to `GameKeys` (the tool keys, the zoom, pause, escape and speed keys,
  and the typed letters that `SecretFinder` watches; `GameKeyEvents`, `KeyNames`) and then, for the menu accelerators,
  to `SwingUtilities.processKeyBindings` (`passToSwing`). Keys with the Meta key belong to the system. A Compose menu
  has no tool tips, so a recent city shows its file name only, and it cannot report that it opens, so "Restore
  Autosave" is enabled from the state at the last change of the options or when the window lost the focus. Dialogs
  still use `forwardShortcuts`. The window cannot be packed around content that fills it, so it starts at a fixed
  size, clamped to the screen, and maximized.
- **Swing and FlatLaf removed** ([#842](https://github.com/dheid/micropolis/issues/842), release 3.0.0): the game is a
  Compose `application { }` (`GameApplication`, started by `Micropolis.main`); dialogs are `DialogWindow`s drawn from the
  state of `DialogHost`, whose `ask` returns a `CompletionStage`. Every question to the player is asynchronous (`UserPrompts`,
  `PromptDialog`, `ScenarioChooser`, `DestructionPrompts`), and the simulation pauses until the answer arrives
  (`SimulationPause.pausedUntil`; `askPaused` is gone). Window events go through `WindowEvents` and `WindowReactions`
  of the client, the menu bar is a composable inside the window (`GameMenuBar`, on macOS too, instead of the system
  menu bar), the Space key that drags the map is `MapDragKey`, and the window bounds are `WindowPlacement`. No class
  uses `javax.swing`, `com.formdev` or `androidx.compose.ui.awt` (`ComposeArchitectureTest`). `micropolis-subsystems` was
  merged into `micropolis-presentation-window`; the Java2D `RenderingTest` is replaced by Compose rendering tests with
  `GoldenImage`, and the interface zoom is `InterfaceScale` instead of FlatLaf. Gates: window 31.8 %, compose 50 %.
- **The menu bar of the system** ([#941](https://github.com/dheid/micropolis/issues/941)): on macOS the menus are
  Compose's `MenuBar` (`NativeMenuBar`), which reaches the menu bar at the top of the screen only with the system
  property `apple.laf.useScreenMenuBar`, set by `GameApplication.run` before the first window. About, Settings and Quit
  leave the menus of the game (`MenuRole`, `ApplicationMenu.gameMenus`) for the application menu, whose items call the
  handlers of `java.awt.Desktop`; without a quit handler macOS would end the program without asking about unsaved
  changes. The native items take the Command key for Ctrl (`nativeShortcut`); shortcuts without Ctrl stay with the
  window, so that they do not run twice. Elsewhere `GameMenuBar` draws a flat bar that underlines the mnemonics while
  Alt is held (`MenuBarState.track`). The native bar needs a window, so it is checked by hand on macOS; the flat bar is
  drawn by `MenuBarShotTest` into `build/reports/compose-shots/`.

## Notes for milestones 3 and 4

Collected while planning milestones 1 and 2. The issues of milestone 3 build on them; the Android items wait for
milestone 4:

- **Compose module**: one module, the only one with Kotlin (architecture rule from
  [#769](https://github.com/dheid/micropolis/issues/769)). Desktop-only APIs (windows, file dialogs, `java.awt`) stay
  in `jvmMain`; everything else in `commonMain`, compiled for Android in CI.
- **Window module and `ComposePanel`** (result of [#773](https://github.com/dheid/micropolis/issues/773), scratch
  experiment with Compose Multiplatform 1.13.0, Skiko 0.156.1, JDK 25, nothing committed; the maintainer decides in
  milestone 3). The `ComposePanel` itself works: a Swing `JFrame` with the panel from
  `setContent { GameTitle("Micropolis") }` drew the title under Xvfb (`SKIKO_RENDER_API=SOFTWARE`, because Xvfb has no
  OpenGL: "Cannot create Linux GL context"). Java cannot build the composable lambda for `setContent`, so a Kotlin
  function in `jvmMain` of the compose module has to create the panel (`createGameTitlePanel(): ComposePanel`). Only
  option (c) works:
  - **(a) Module path with automatic modules: fails.** The 46 Compose, AndroidX and Skiko JARs of
    `compose.desktop.currentOs` except Kotlin, coroutines and a few others, have no
    `Automatic-Module-Name`, so Java derives names from the file names (`ui.desktop`, `runtime.desktop` …). They split
    packages: `javac --module-path` stops with `the unnamed module reads package androidx.compose.ui.util from both
    ui.util.desktop and ui.desktop` and the same for `androidx.compose.ui`, `.ui.text`, `.ui.text.font`, `.ui.platform`,
    `.ui.graphics`, `.ui.graphics.vector`, `.runtime`, `androidx.lifecycle`, `androidx.lifecycle.viewmodel`; at run time
    `java --module-path … --add-modules ALL-MODULE-PATH` fails with `ResolutionException: Modules ui.util.desktop and
    ui.desktop export package androidx.compose.ui`. The compose module itself has the automatic name
    `micropolis.presentation.compose.jvm`, derived from `micropolis-presentation-compose-jvm-<version>.jar`.
  - **(b) Own `module-info.java` in the compose module: no help.** Its `requires` can only name those automatic modules,
    so the split packages stay (same errors as in (a)); only repackaging the Compose JARs would fix it, which is not
    ours to maintain. This follows from the (a) errors; it was not built separately.
  - **(c) Window module on the class path: works.** `ComposePanel` and `GameTitle` ran with all Compose JARs and the
    compose module on the class path (`Main.class.getModule().isNamed()` was `false`). In Gradle this is
    `modularity.inferModulePath = false` for `micropolis-presentation-window` (not tried in Gradle yet; the run above
    used plain `java -cp`); the window module then loses the checks of its `module-info.java` (`requires`, hidden
    internals). The other modules stay JPMS. The window module is the last in the chain, so nothing depends on its
    descriptor.
  - **Gradle**, whichever option: the convention plugin `micropolis.java-module` uses `failOnVersionConflict()` and
    dependency locking, so adding `compose.desktop.currentOs` to the window module needs its own `gradle.lockfile`
    entries and a resolved conflict list (`org.jetbrains.compose.runtime:runtime` 1.13.0 against 1.9.3,
    `kotlin-stdlib` between seven versions 1.9.24 – 2.4.21); the `compose` extension is not available in a module with
    only the Java conventions, so the dependency is written with Maven coordinates
    (`org.jetbrains.compose.desktop:desktop-jvm-linux-x64`). The same artifact name exists in two groups
    (`androidx.compose.runtime` and `org.jetbrains.compose.runtime:runtime-saveable-desktop`); copying the JARs into one
    folder by file name loses one of them (`NoClassDefFoundError: SaveableStateRegistry`), which matters for the player
    JAR and for jpackage.
- **Player JAR**: with Compose it needs the Skiko libraries of every system and processor (one JAR for all, decided
  2026-12-17); the packages built by jpackage need only their own (`keep_own_skiko` in `packaging/package.sh` drops the others from the copy of the JAR: deb 104.6 → 71.0 MB, portable archive 113.1 → 79.4 MB, #808; Skiko unpacks its library to `~/.skiko`, in the snap to `${SNAP_USER_DATA}/.skiko` through `skiko.data.path`, because the home interface hides hidden folders). `ShadedJarComposeTest` proves the six libraries and both `runtime-saveable` artifacts; the JAR grew from about 10 MB to 84.6 MB (#807).
- **Map drawing** in a Compose `Canvas` with a cached layer that redraws only changed tiles, measured as
  [PERFORMANCE.md](PERFORMANCE.md) requires; the golden images were drawn again with Skia (#842), because it
  differs from Java2D. The learning about missing fonts on Linux (AGENTS.md section 12) applies to Skia too.
- **Look**: Material 3 with the colors of the classic theme; the game graphics of the classic mode stay as they are.
- **Android**: moved to [Milestone 4](#milestone-4-android-app).

