# AGENTS.md

The rulebook of **Micropolis**, the Java city simulation based on the GPL release of the original city-building game
source, for AI coding agents and human contributors alike. Read it completely before your first change in a session.
It overrides generic habits; explicit instructions from the maintainer in the conversation override this file.
[CONTRIBUTING.md](CONTRIBUTING.md) describes the workflow around it (setup, issues, pull requests, reviews, releases)
and links here for the rules.

This is a **living document**. Agents are expected to extend it (see
[Maintaining this file](#11-maintaining-this-file)).

---

## 1. Mission

Make Micropolis the best open-source city simulation it can be: **faithful** to the classic
simulation where players expect it, **rock-solid** (no crashes, no corrupted saves, no data
loss), **fast** on modest hardware, **accessible** and **localized**, and built on a codebase that
is a pleasure to read, test and extend.

Every change must leave the code measurably better than it was found: clearer, better tested,
safer or faster – never worse in any of these dimensions.

---

## 2. Project facts

- **Language / runtime**: Java 21 bytecode (`release` 21 in the convention plugin `micropolis.java-module`, so
  Android's D8 and its APIs stay in reach; the build itself runs on JDK 25, which Gradle does not download),
  OpenJDK/Temurin
- **Build**: Gradle with the wrapper `./gradlew` (`settings.gradle.kts`, version catalog `gradle/libs.versions.toml`,
  convention plugins in `build-logic/`); the modules are listed under [Architecture](#architecture); the build needs
  JDK ≥ 25, locks every dependency in a `gradle.lockfile` and fails on version conflicts. Read
  [docs/BUILD.md](docs/BUILD.md) before changing a build file
- **UI toolkit**: Compose Multiplatform on every platform (maintainer decision), with Kotlin only where Compose or
  Android requires it ([docs/MIGRATION.md](docs/MIGRATION.md): Kotlin and composable rules, what the Android app still
  needs); no class uses `javax.swing` or the AWT hosts of Compose (`ComposeArchitectureTest`). Any other framework or
  library may be used as long as the game mechanics and the look of the classic mode stay the same; native libraries
  under the condition in 5.7
- **Target platforms**: desktop (Linux, macOS, Windows) now, an Android app next ([ROADMAP.md](docs/ROADMAP.md#platforms)).
  A change must not make the way to Android longer: logic without drawing goes to the client, composables without a
  desktop API to `commonMain`, and desktop-only code stays behind a small interface
- **Tests**: JUnit Jupiter 6 + AssertJ, ArchUnit, Jazzer, coverage via JaCoCo
- **Formatting**: Spotless: Google Java Format, unused imports removed, ktfmt for `*.gradle.kts`, flexmark for `*.md`
- **Python**: the scripts of `tools/` draw pictures, compose music and make sound effects; uv, Ruff, mypy and pytest check them in CI, not
  Gradle ([docs/PYTHON.md](docs/PYTHON.md), read it before writing or changing one: it lists what the checks want)
- **CI**: `.github/workflows/build.yml`: `./gradlew build` on Linux, Windows and macOS for every PR (macOS on the maintainer's MacBook while it is online, otherwise GitHub's runner; Linux only on
  `main`); also CodeQL, dependency review, PR title check (list in CONTRIBUTING.md)
- **Website**: `website/` (Astro, Node.js 22+, outside the Gradle modules): the homepage at `https://micropolis.daniel-heid.de`,
  built without Gradle and deployed when it changes and after each release by `.github/workflows/website.yml`; commands in [CONTRIBUTING.md](CONTRIBUTING.md#the-website), design in
  [website/DESIGN.md](website/DESIGN.md)
- **Report server**: `report-server/` (PHP, outside the Gradle modules) files the problem reports players send as issues of a private repository; released
  games depend on its address and request format ([report-server/README.md](report-server/README.md))
- **Score server**: `score-server/` (PHP, outside the Gradle modules) takes published highscores and shares no file with the report server ([score-server/README.md](score-server/README.md))
- **Main class**: `micropolisj.Micropolis`
- **License**: GPL-3.0 (see `LICENSE`); derived from Micropolis (C) Electronic Arts / Jason Long

### Architecture

The Gradle modules: `micropolis-presentation-compose` (Kotlin and Compose: the composables, windows and dialogs),
`micropolis-android-check` (lint and D8 of foundation, gameplay and client against Android, only with an Android SDK),
`micropolis-foundation` (tile data, geometry and the read and event contracts the engine and the
subsystems share; it knows neither), `micropolis-gameplay` (the core: simulation, no Jackson or picocli),
`micropolis-presentation-client` (the presentation without a UI toolkit: texts, stored settings, prompts, sounds, city
files), `micropolis-music` (only the MP3 files) and `micropolis-sounds` (only the sound files of the modern mode), which only distribution may depend on ([docs/BUILD.md](docs/BUILD.md#the-music-and-sounds-modules)), `micropolis-presentation-playtest` (the headless playtest adapter), `micropolis-presentation-window` (the Java code of the desktop front end: the subsystems of `micropolisj.subsystem` with platform
services and sound output, the controllers, the launcher; the windows are drawn by the Compose module), `micropolis-presentation-painter` (draws the playtest pictures with the composables, class path), `micropolis-distribution` (above all
layers: builds the player JAR, the coverage report of all modules and checks the whole game) and `micropolis-testing`
(shared test tools). The game has four layers, which the package and the module of every class name: foundation,
gameplay, subsystem (`micropolisj.subsystem`, in `micropolis-presentation-window`) and presentation. Gameplay and subsystem use
only the foundation and not each other; the presentation uses all (`LayersArchitectureTest`). The package map, the module rules and the list of architecture tests are
in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md); read it before adding a package, a module or an architecture rule, or
when unsure where a class belongs. The places to change for a new tool, building type, disaster or overlay are in
[docs/EXTENDING.md](docs/EXTENDING.md); how its pictures are drawn is in [docs/DRAWING.md](docs/DRAWING.md) and
how its music is composed and rendered in [docs/MUSIC.md](docs/MUSIC.md), and how its sound effects are made in
[docs/SOUNDS.md](docs/SOUNDS.md).

**The single most important architectural rule:** `micropolisj.gameplay` must never import
anything from `micropolisj.subsystem`, `micropolisj.presentation`, `java.awt` or
`javax.swing`, nor from any other UI toolkit, not even `java.awt.geom` or `java.awt.Point`, because Android has no AWT
(`SimulationArchitectureTest`). The engine communicates outward only through listener interfaces and value
objects. This keeps the simulation testable headless and portable to other front ends. The same holds for
`micropolisj.presentation.client` (`ClientArchitectureTest`), the home of all logic that needs no UI toolkit, because Android is an intended target platform ([ROADMAP.md](docs/ROADMAP.md#platforms)): front-end logic that needs no drawing belongs there, so that another
toolkit need not copy it; `micropolis-presentation-window` and the Compose module keep what
draws or takes input with Compose, AWT or `javax.sound`.

**Architecture tests** (ArchUnit, [list](docs/ARCHITECTURE.md#architecture-tests)) enforce this and the other
structural rules of this file in every build, so that a violation breaks the build instead of waiting for a review.
The inner workings of the simulation (`building`, `overlay`, `census`, `sprite`, `disaster`) are internal packages:
`module-info.java` does not export them and `PackageStructureTest` keeps all but the engine out of them and out of
`CityParts`, so they can split freely without growing the API. No package has more than 30 classes, because a
larger one has no recognizable topic; split it by topic instead. Adapt a rule deliberately (new
package, new adapter) in the same change; never weaken one to get a build green.

---

## 3. Commands

Run from the repository root with the Gradle wrapper `./gradlew`, for agents and humans alike; CI uses the same
command. No Gradle installation is needed, and the daemon the wrapper starts stays warm between builds. Gradle runs on
the installed JDK 25 and downloads none (`JAVA_HOME` or `PATH`).

```bash
./gradlew build                         # all checks (what CI runs): format, compile, PMD, SpotBugs, test, coverage gates, player JAR
./gradlew shadowJar                     # the player JAR build/libs/micropolis-<version>.jar and what it needs, without the checks
./gradlew test --tests CityBudgetTest   # single test class (CityBudgetTest.method for a single test), in every module that has it
./gradlew -p micropolis-gameplay build  # one module with all its checks; the modules it needs are built as far as it needs them
./gradlew -p micropolis-presentation-client test --tests MainMenuTest   # a test of one module
./gradlew :micropolis-presentation-compose:jvmTest                          # the Kotlin/Compose module's tests (Kotlin sources in jvmTest too)
./gradlew -p micropolis-gameplay pmdMain pmdTest spotbugsMain              # static analysis of one module, no tests
./gradlew -p micropolis-distribution test --tests '*ArchitectureTest' --tests PackageStructureTest   # all architecture tests
./gradlew spotlessApply                 # format everything (Java, Kotlin build scripts, Markdown)
java -jar build/libs/micropolis-*.jar   # run the game (after shadowJar or build)
java -cp build/libs/micropolis-*.jar micropolisj.presentation.playtest.Playtest < commands   # headless playtest (docs/PLAYTESTING.md)
```

**No `clean` before a build** (maintainer decision), because Gradle removes the outputs of deleted sources itself; only
when a build behaves inexplicably.

**Module builds**: `-p <module>` runs the tasks of that module and builds the modules it depends on. The architecture
tests that cover all modules run in distribution, so a change to packages, dependencies or `module-info.java` of another
module needs the distribution module too.

**Use the build cache everywhere** (maintainer decision): `UP-TO-DATE` and `FROM-CACHE` are real results of the same
tests and checks on the same code, not skipped work. So no `--no-build-cache`, `--rerun-tasks` or `clean` in a normal or
final build. Force one task with `--rerun`, needed only after a change Gradle does not see as an input (a system library,
a file read at run time). All worktrees share the cache, so keep absolute paths out of task inputs. `./gradlew --stop`
also kills the builds of other sessions, because it stops the daemons of all checkouts, so use it only when no other
build runs. The caches of CI: [docs/BUILD.md](docs/BUILD.md#gradle-ci-caches).

**Choosing the checks** (maintainer decision): red and green with `-p <module> test --tests …`, static analysis with
`-p <module> pmdMain pmdTest spotbugsMain` after each larger step (it finds most findings in seconds), and
`-p <changed module> build` once before the commit and again after each fix. No command is mandatory, the result is:
before a commit, **everything the change can affect is built, tested and checked** with zero failures and zero
warnings – the compiler with Error Prone and NullAway, the tests of every affected module (architecture tests and golden
masters included), PMD and SpotBugs of every module with changed Java code, the coverage gate of every module whose
production code or tests changed, and Spotless. Only `build` and `check` run PMD, SpotBugs and the coverage gates; `test`
runs just the tests, so a test is often red on purpose without them. `./gradlew build` of all modules is only for changes
to a build file, the build itself or what another module uses (exported API, `module-info.java`), because CI runs it for
every pull request anyway (maintainer decision).

**No Java build for Python work** (maintainer decision): a change of only Python scripts (`*.py`, `*.pyi`,
`pyproject.toml`, `uv.lock`, `tools/tests/`), and of music files with their `SOURCES.md` that a script made, needs no
Gradle task, because Gradle neither reads nor runs the scripts. Run `.claude/scripts/python-check.sh` instead (ruff,
mypy and pytest through uv, [docs/PYTHON.md](docs/PYTHON.md)) and the script you changed; Markdown changed with it needs
`spotlessApply`, as always. As soon as another file that the build reads changes too, the rules above apply to that file.

**No Java build for the score server** (maintainer decision): a change of only `score-server/` needs no Gradle task either; run
`score-server/test.sh`, and the [test of the checker](score-server/README.md#test-of-the-checker) for `score-server/checker/`. The exception are
the public keys (`score-server/*.pem`), because the client packs them. CI and the push hooks decide the same way.

**Few Gradle calls**, because each one costs its start again (several seconds, about half a minute with a cold daemon):
give all tasks to one call (`./gradlew :micropolis-gameplay:build :micropolis-presentation-client:build`; Gradle runs
them in parallel) and never run `spotlessApply` before a build, which formats by itself.

**Agents run Gradle through `.claude/scripts/gradle.sh <arguments>`** and do not filter its output: it prints the findings,
the failed tests with their reason, the number of tests and the result, and keeps the whole output in a log file. In two weeks
own `grep` and `tail` filters hid the reason of about 4 of 10 failed builds, so some were built again only to see it, and a pipe returns the status of the filter, so a hook refuses it. Look for more in the log
instead of building again. A `--tests` that matches no test fails with status 4.

**Never wait with `sleep` or a polling loop.** Run a build in the foreground with the longest timeout of the tool (10
minutes); one that takes longer runs in the background, and its end wakes the main session. The tool moves every command of a
subagent to the background after 3 minutes, whatever its timeout, and nothing wakes a subagent: it calls
`.claude/scripts/wait-run.sh`, again as long as that says `RUNNING`. The same holds for CI: the app reports failures, so do not
watch runs (`gh run watch`, `gh pr checks --watch`).

**Prove that something still runs before you say so**, and name its last sign of life: `.claude/scripts/wait-run.sh 0` for a
run of `gradle.sh` or `quick-check.sh`, the process and its output file for anything else. Agents reported a hung test and a command that had already failed
as running until the maintainer asked. A test that hangs fails by itself after 5 minutes, at the latest after 10 ([docs/BUILD.md](docs/BUILD.md#tests-that-hang)).

**Coverage**: each gate (`coverageGate { minimumLineCoverage }` in the `build.gradle.kts` of the module, the only place
that states the number) counts the tests of the module itself over all its packages. The gates of the window and the
compose module are low and sit close to the measured ratio, because these modules hold the untested adapters (5.4a).
Where the reports are and how to compare with `main` without building it:
[docs/BUILD.md](docs/BUILD.md#coverage-reports-and-the-coverage-of-main).

**Formatting.** Every local build **reformats** Java, Kotlin and Markdown files before the compiler, a test run too; CI
only runs `spotlessCheck`. Never fight, bypass or disable the formatter; commit its output. Do not edit files while a
build runs in the background (the build writes over the edit), and run `./gradlew spotlessApply` once after the last
Markdown edit. If it touches files you did not intend to change, revert those hunks or commit them separately as
`chore: reformat code`. Every plugin or script that globs the repository must exclude `.claude/worktrees/**`, because
agent worktrees are other checkouts.

**Shell scripts** in `packaging/`: run `find packaging -name '*.sh' -print0 | xargs -0 shellcheck` before changing one and
fix findings instead of silencing them ([docs/BUILD.md](docs/BUILD.md#shellcheck-for-the-packaging-scripts)).

**Static analysis** runs in every build before the tests: `javac -Xlint:all`, Error Prone with opt-in checks and NullAway,
SpotBugs (main code) and PMD (`pmd-ruleset.xml`, main and test code)
([what runs where](docs/BUILD.md#static-analysis)). Exclude a rule only when it contradicts this file, Google Java Style or
the compiler checks, and state the reason, because the maintainer wants every fitting rule active. Never add entries to
`spotbugs-baseline.xml`, remove them when fixing. Suppressions of any kind follow 5.3b. NullAway only checks
`@NullMarked` packages (JSpecify, `package-info.java`), so mark new packages.

**Warnings break the build**: javac and Error Prone warnings everywhere (`-Werror`), Gradle warnings through
`--warning-mode=fail` and JVM warnings in the Linux CI job. Run `./gradlew build --warning-mode=fail` before a commit that
changes a build file. Fix the cause; silence a warning only if a library causes it and it cannot be fixed, with a comment
(5.3b). Every plugin and dependency version lives in `gradle/libs.versions.toml`; after changing a dependency write the
locks again (`./gradlew allDependencies --write-locks`, [docs/BUILD.md](docs/BUILD.md#gradle-lock-files)).

**Speed.** Tasks and modules run in parallel, so new tasks must be safe to run next to others and declare their inputs and
outputs, or the build cache serves stale results. Each module's tests run in several JVMs at once, so a test must not rely
on files or other state that a test class in another JVM changes. Measure a build before tuning it, because guesses were
wrong before ([docs/BUILD.md](docs/BUILD.md)).

If a build passes locally but not in CI, run the CI command (`./gradlew build --warning-mode=fail`, with `CI=true`) before
changing anything. Settings in the build files with an explaining comment are needed even where they look removable; read
the comment and [docs/BUILD.md](docs/BUILD.md) before removing one.

The game needs a display, the tests do not: cover engine and GUI logic with headless tests (5.4a) and start the jar
locally only for what they cannot show (look and feel, real input).

---

## 4. Definition of Done

A change is done only when **all** of the following hold:

1. Everything the change can affect was built, tested and checked locally with zero failures and zero warnings
   **before every commit** that changes more than documentation (section 3, "Choosing the checks"; section 10,
   step 7).
2. The change was developed **test-driven** (5.4): new or changed behavior is covered by tests that were written
   first, were seen failing for the right reason, and now pass.
3. Engine changes keep the engine free of GUI dependencies.
4. Save files written before the change still load, and the simulation still produces the same
   results for the same input – unless the change is a deliberate, documented gameplay change.
5. Every user-visible string is in the ResourceBundles, with entries for **all** shipped locales
   (en, bn, de, es, fr, hi, ja, pt_BR, sv, zh_CN), next to the texts of the same topic and never at the end of the
   file, because parallel branches that add there conflict in ten files at once. If you cannot translate reliably, add the English text to the locale file
   and mark it with a `# TODO translate` comment above the key.
6. No home-grown code or boilerplate where the JDK or a mature library does the job (5.7). Every new
   dependency, at runtime too, is welcome if it does such a job, and has a written justification in the PR.
7. Docs are updated: `docs/PLAYING.md` for what players see and use (`README.md` stays a short entry: what the game is, how to
   get it, where to read on), `CONTRIBUTING.md` for the developer workflow, `docs/` for
   topic guides, this file for new rules or learnings. **Existing documentation must be updated, not only new
   documentation added**: search the docs for every statement your change makes wrong or incomplete (grep for the
   changed behavior, option, command or file name, in the Markdown files and in `.github/`, whose pull request template
   and workflows repeat rules too) and correct it in the same change. Each fact lives in one place;
   other documents link to it instead of repeating it.
8. The diff is minimal and focused: one logical change per commit, no drive-by renames, no dead
   code, no commented-out code, no stray debug output. The Boy Scout Rule (5.5) is the
   only exception to "no drive-by changes": small cleanups in code you touch, in their own commit.
9. Changes to `.github/`, build plugins, `packaging/` or release configuration follow the
   supply-chain rules in 8.1 – the OpenSSF Scorecard score must not drop.
10. All text you produce is in English (5.1a).
11. State and implementation details are encapsulated, every package is cohesive, coupling between classes is as low
    as possible, and only the packages other modules need are exported (5.3). Logic that is
    hard to test was extracted into its own class and is testable headless (5.4a).
12. The diff passes your own review against the Clean Code principles (5.6).
13. A change to the UI meets the accessibility, interface and desktop rules (6.4, 6.5 and 6.7), and the PR says how
    it was checked (keyboard only, contrast, grayscale, larger text – whatever applies).
14. The change keeps the quality requirements from stores and platforms (6.6).
15. A change to how the game plays, looks or sounds follows the game design rules (6.9), and the PR says which
    experience it is meant to improve.

---

## 5. Code quality and style

### 5.1 Formatting and naming

- Google Java Style (enforced by Spotless, section 3): 2-space indent, 100-column limit, `UTF-8`, LF line endings
  (`.editorconfig`), no wildcard imports.
- Java naming conventions are enforced by PMD (`pmd-ruleset.xml`; `static final` fields count as constants) and by
  SpotBugs' default `NM_*` detectors.
- Names say what things are, in full English words: `residentialPopulation`, not `resPop`; no encodings, prefixes
  (`m_`, `I…`) or noise words (`Manager`, `Helper`, `Util`, `Data`, `Info` without meaning). One word per concept
  across the code base; class names are nouns, method names are verbs.
- Legacy cryptic names from the C original (`scycle`, `fcycle`, `crimeRamp` …) may be renamed **only** together with
  tests that pin their behavior, and only in a dedicated refactoring commit.
- Constants: `UPPER_SNAKE_CASE`, `static final`, located next to their single consumer or in a
  dedicated constants type. **No magic numbers or strings** in new code – name every tuning value
  (e.g. `TAX_FREQUENCY_WEEKS`), and explain its origin when it comes from the original game.
- Booleans read as predicates: `isPowered`, `hasRoadAccess`, `canAfford`.

### 5.1a Language: English everywhere

**All project communication is written in English – no exceptions**, whatever language the conversation with
the maintainer uses: source code (identifiers, string literals that are not localized), code comments and Javadoc,
commit messages, pull request titles and descriptions, issues and all GitHub comments/reviews, release notes and
changelog entries, and every document (`README.md`, `CONTRIBUTING.md`, `docs/`, this file). Only the localized
ResourceBundle files (`*_de`, `*_fr`, `*_ja`, `*_sv`, `*_zh_CN` …) and the store texts of the packages in
`packaging/` (`description_*.txt`, the Linux metadata and desktop entry) contain other languages, because they are the
product. If you find
non-English text elsewhere, translate it to English (Boy Scout Rule, 5.5).

### 5.2 Modern Java, used deliberately

- Use Lombok for accessors, constructors and `equals`/`hashCode` that would otherwise be written by hand
  (`@Getter`, `@Setter`, `@RequiredArgsConstructor`, `@EqualsAndHashCode`, `@With`), with the access level that keeps the state encapsulated
  (`@Getter(AccessLevel.PACKAGE)`); write a method only when it does more than that. Avoid `@Data`, `@Value` and
  `@SneakyThrows`, which generate more than is asked for or hide behavior. `lombok.config` marks generated code, so
  coverage and SpotBugs skip it. An IDE needs Lombok support with annotation processing.
- Prefer `record` for immutable value types (coordinates, tool results, statistics snapshots).
- Prefer `enum` (possibly with behavior) over int constants for closed sets of values
  (zone types, tools, speeds, disasters).
- Use `switch` expressions with exhaustive enums and pattern matching instead of `if`-chains.
- Use `sealed` hierarchies where the set of subtypes is closed (e.g. sprite kinds, tool effects).
- Never use `var` (local variables, loops, lambda parameters, try-with-resources), tests included; always write the
  concrete type, so the type is readable without an IDE, for example in a diff (maintainer requirement). PMD
  (`UseExplicitTypes`) fails the build on it, except for lambda parameters, which reviews have to catch.
- Kotlin only in `micropolis-presentation-compose` (and the future Android app module) and only where Compose or
  Android requires it, with explicit API mode (public
  declarations state their type, local `val`s may infer it); the other Kotlin rules are in
  [docs/MIGRATION.md](docs/MIGRATION.md#kotlin-rules).
- `Optional` only as a return type, never as a field or parameter; never return or pass `null` where an empty
  collection, a null object or `Optional` expresses the situation.
- Streams and lambdas are welcome in UI, I/O and setup code – **not** in per-tile or per-frame
  hot loops (section 7).

### 5.3 Design

- Single Responsibility: new functionality goes into focused classes, not into the composition root `gameplay.City` (it
  only builds the parts and hands them out, and only the classes that found, load, switch or paint whole cities know it,
  `CityPartsArchitectureTest`; a new step of the simulation is a phase in `SimulationSchedule`) or the already huge
  `presentation.window.MainWindow`. When touching those classes, extract cohesive parts behind small
  interfaces – with tests first.
- Immutability by default: `final` fields, defensive copies of arrays/collections crossing API
  boundaries, unmodifiable views for read access.
- Encapsulation: fields `private`; expose behavior, not state. No new public mutable fields.
- **Access levels serve encapsulation, cohesion and loose coupling** (maintainer decision): hide state
  and implementation details (`private` fields and helpers), give each package one topic, and let classes
  and packages depend on as few others as possible – on small interfaces rather than on concrete classes
  that do more than the caller needs. A class or
  method may be `public` so that packages stay small and cohesive; the API boundary to other modules
  is `module-info.java`, whose `exports` list only the packages other modules use (`presentation` talking to
  `engine`), and ArchUnit keeps other modules out of internal packages. `protected` only for a real
  extension point; `final` classes and methods unless designed for extension.
- **Tests use honest APIs.** Tests exercise the API a production caller would use; **never use
  `@VisibleForTesting`** (or a home-made equivalent, or reflection / `setAccessible` in tests). If
  behavior cannot be tested through the existing API, that is a design signal: **split the class** –
  extract the logic into a small, focused class with its own honest API and test that class.
- No new mutable `static` state. Inject collaborators (e.g. `Random`, clock, file system access)
  through constructors so they can be replaced in tests.
- Fail fast: validate arguments at public API boundaries. Check preconditions with Guava `Preconditions`
  (`checkNotNull`, `checkArgument`, `checkState`, static imports, `%s` messages; maintainer requirement, PMD
  `UsePreconditions` rejects `requireNonNull`). Internally, rely on invariants and `assert` for programmer errors.
  Wrong input of a player or program is no precondition: answer it with a checked exception or a message.
- Exceptions: use exceptions, not error codes, and not for control flow; never swallow; never return `null` to signal
  failure. Catch only what you can handle; otherwise wrap with context
  (`new IOException("Cannot read city file " + file, e)`). Show user-facing errors via the GUI
  with localized messages; log with the JDK `System.Logger` (the client modules with SLF4J, because Android has no `System.Logger`), never `printStackTrace()`.
- Resources: always `try-with-resources` for streams, readers, audio lines.
- Comments explain **why**, not what; before you write one, rename or extract. Delete commented-out code and noise
  comments. Public types and non-trivial public methods get Javadoc. Simulation formulas taken over from the original
  get a comment naming their purpose.

### 5.3a Code rules the build enforces

A violation breaks `build`, so that reviews do not have to catch it. The PMD rules are XPath rules at the
end of `pmd-ruleset.xml`; they cover production and test code. Check a new or changed rule against a deliberate
violation.

- One class, interface, enum, record or annotation per file, no member or local types: PMD `OneTypePerFile`
- Interfaces do not end with `Interface` or `Ifc`, abstract classes do not start with `Abstract`: PMD
  `NoInterfaceSuffix`, `NoAbstractPrefix`
- Instance fields are private: PMD `PrivateInstanceFields`
- Methods that only read or assign a field are named `get`/`is`/`has`/`can`/`should` or `set`: PMD `AccessorNaming`
- Lombok for plain getters, setters, field-assigning constructors, `equals` and `hashCode`: PMD `UseLombokAccessor`,
  `UseLombokConstructor`, `UseLombokEquality`
- Methods that do not use their instance are static: Error Prone `MethodCanBeStatic` (private), PMD
  `NonPrivateMethodCanBeStatic`
- Assertions with AssertJ only: PMD `UseAssertJ`
- No `var`: PMD `UseExplicitTypes`
- Preconditions with Guava: PMD `UsePreconditions`
- At most 10 methods per class, getters and setters not counted, test classes included: PMD `TooManyMethods`;
  split a class by topic (a test class by behavior group) instead of squeezing methods together

**Write it right at once.** Many rebuilds of agents came from these findings (counted in their logs, 2026-12-22):

- The 11th method of a class, test classes most of all (`TooManyMethods`): count before you add one, and start a new
  class for a new behavior group.
- A boolean literal as argument is written `/* isLarge= */ true` (`BooleanParameter`); types are imported, not written
  with their package (`UnnecessarilyFullyQualified`).
- No unused variable, parameter or method, in a red-phase stub neither (`UnusedVariable`): let the stub return a constant.
- A field is not named like a method of its class (`AvoidFieldNameMatchingMethodName`), and a method name has at least
  three letters, so no `of`, `at` or `to` (`ShortMethodName`).
- What may be `null` is `@Nullable`, type arguments too: `CompletionStage<@Nullable Void>` (`NullAway`,
  `VoidMissingNullable`).
- A string that occurs four times in a file is a constant, in tests too (`AvoidDuplicateLiterals`).
- Declare `List`, `Set` and `Map`, not `ArrayList` or `EnumMap` (`LooseCoupling`); no `new` inside a loop body
  (`AvoidInstantiatingObjectsInLoops`); parentheses around mixed `&&` and `||` (`OperatorPrecedence`); no `ordinal()`
  (`EnumOrdinal`) and no `List` field in an enum (`ImmutableEnumChecker`).
- Do not store or return a mutable object of someone else (SpotBugs `EI_EXPOSE_REP`): copy it, or take a small interface
  without `set…`, `add…` or `remove…` methods.

`-Pmicropolis.fix` lets Error Prone write the fixes of `BooleanParameter`, `UnnecessarilyFullyQualified`,
`MethodCanBeStatic` and `MissingOverride` into the sources (`./gradlew -p <module> testClasses -Pmicropolis.fix`;
`quick-check.sh` does it by itself), so do not fix them by hand. It runs no other compiler check, so it is no
verification, and `build` and `check` refuse it.

`NonPrivateMethodCanBeStatic` cannot see subclasses: only for a method that
subclasses override, this false positive may be suppressed with a reason (5.3b).

### 5.3b Suppressions are the very last resort

**A check finding is fixed, not silenced.** Suppressing is allowed only in extreme exceptional cases, because every
suppression hides later defects in the same place too. This covers every way around a check tool:
`@SuppressWarnings`, `@SuppressFBWarnings`, `// NOPMD`, `// spotless:off`, baseline and filter entries, rule or
detector exclusions, lowered severities or thresholds (coverage included), compiler and JVM flags, skipped plugins or
analysis paths, and dismissed CodeQL or Scorecard alerts.

- Fix the cause first: restructure the code, split the class, use another API or update the faulty library.
- A suppression is acceptable only if the finding is provably a false positive or caused by code outside this
  project, **and** no reasonable change to our code avoids it. Effort, time pressure, a red build or legacy code are
  never reasons.
- Then keep it as narrow as possible (one rule, smallest declaration or line, never a whole class, package or
  wildcard), put the reason next to it, saying why fixing is impossible, and list it in the PR description.
- Existing suppressions are no precedent: never copy one, and remove those in code you touch if the finding can be
  fixed (5.5).

### 5.4 Tests

**Development is test-driven – this is mandatory, not a preference.** For every feature, bug fix and
behavior-changing refactoring:

1. **Red** – write a failing test that describes the wanted behavior (for a bug: reproduces it). Run
   it and confirm that it fails **for the expected reason** (assertion, not compile error or typo).
2. **Green** – write the least code that makes it pass.
3. **Refactor** – clean up with the tests green; no new behavior in this step.
4. Repeat in small steps. Production code without a failing test that demanded it is not written.

Consequences:

- Commit history shows the order where it is cheap to do so (`test:` before `fix:`/`feat:`, or both
  in one commit); in the PR description say how the test failed before the change.
- Legacy code without tests: pin the current behavior (quirks included) with characterization tests first, then
  refactor, then decide deliberately whether to change behavior.
- Pure formatting, documentation, build and CI changes are exempt; GUI code that cannot be tested
  headless is not: restructure it as described in 5.4a.
- Never delete, weaken or `@Disabled` a test to make a change pass; a failing old test means the
  change altered behavior – decide deliberately.

Rules for test code, which is held to the same standard as production code (F.I.R.S.T.: fast, independent,
repeatable, self-validating, timely):

- JUnit Jupiter + AssertJ only (`assertThat(...)`); no JUnit 4, no Hamcrest, no mocking framework
  unless justified – prefer hand-written fakes and small test builders (`TownFixture`). Architecture rules use ArchUnit's
  core library, asserted as `assertThat(ProductionClasses.violationsOf(RULE)).isEmpty()`, one rule per test.
- Tests live in the package of the class they test. Test names describe behavior:
  `collectsTaxesOnlyAtTaxFrequency()`, or use `@DisplayName`.
- Arrange/Act/Assert structure, one behavior per test, no logic (loops/ifs) in assertions.
- **Exactly one assertion per test**: one `assertThat(...)` chain (several checks on the same object via AssertJ
  chaining are fine). A second `assertThat` means a second behavior, so write a second test. Reason: a failing test
  must name the broken behavior on its own instead of hiding the remaining checks behind the first failure. Existing
  tests with several assertions are split when touched (5.5).
- Tests are deterministic: fixed seeds (`new Micropolis(new Random(seed))`), no wall-clock time, no sleeps, no shared
  mutable state between tests, no dependency on test order or the default locale (set `Locale` explicitly).
- **Golden masters** pin the simulation: `EngineGoldenMasterTest` and `DeterministicSimulationTest` run seeded cities
  and compare the result with a stored expectation; the Compose rendering tests of the classic look
  (`TileMapRenderingTest`, `CityMapRenderingTest`, `MiniMapPictureRenderingTest` …, `GoldenImage` of `micropolis-testing`)
  compare drawn pictures pixel by pixel with `micropolis-presentation-compose/src/jvmTest/resources/rendering/` and write
  differing ones to `micropolis-presentation-compose/build/rendering/`. A pure
  refactoring must not change them; a deliberate change updates the expectation and explains it in the PR.
- Round-trip tests for load/save (`save → load → equal state`) and tests with malformed and
  truncated files; parsers of external data get a Jazzer `@FuzzTest` (`LoadFuzzTest`; the normal build replays its
  seeds, `JAZZER_FUZZ=1` fuzzes).
- Coverage: new and changed code should be covered ≥ 90 % (line) and the overall JaCoCo coverage
  must never decrease (gates in section 3). Coverage is a floor, not a goal – assert meaningful outcomes.

### 5.4a Design for testability (headless first)

**Write code that is easy to test automatically, and restructure existing code when it is not**, because behavior that
only a person at a screen can check gets broken unnoticed ([#159](https://github.com/dheid/micropolis/issues/159)).

- **Headless by default**: every test runs without display, audio device, user input or network; the test setup (`micropolis.test-tasks`) sets
  `java.awt.headless=true`. A test that needs a display is the exception and the PR says why no headless test can do it.
- **Logic out of windows**: The windows and dialogs of the Compose application (`GameApplication`, `DialogHost`) need a
  display, so the classes that open them only construct and wire (`GameApplication` and `ComposeUserPrompts` are the
  untested adapters; `MainWindow` wires against the `GameWindow` interface, so tests build it with a fake). Decisions, state and calculations go into plain classes of the client, and composables are
  tested with `runComposeUiTest` or drawn into an image with `ImageComposeScene`.
- **Replaceable environment**: clock, timers, randomness, sound, files, preferences and user prompts (file chooser,
  confirmation) are passed in through constructors as small interfaces (`Scheduler`, `SoundOutput`, `PreferenceStore`,
  `UserPrompts`, `Browser`); logic never calls `System.currentTimeMillis()`, `AudioSystem`, `JOptionPane` or the like
  itself. Tests use hand-written fakes (as `FakePreferenceStore`).
- **Leak checks**: whatever holds on to a city, sprite or listener gets a test with `ReleaseProbe`
  (`micropolis-testing`) showing that the discarded object is released, because the game runs for hours. A new view of
  the city joins `CityViews`, so that replacing the city reaches it. A composable keeps its model alive
  as long as a `setContent` lambda or a `remember` holds it (learning of 2026-12-17).
- **Observable results**: prefer methods that return a value or change state visible through the existing API over
  side effects that can only be seen on screen.
- **Refactor for testability**: if a change touches code that cannot be tested, create the seam first – pin the
  behavior as far as it can be reached, extract the class, add the tests, then change the behavior (5.4). Do it in its
  own commit and keep it as small as the change needs; larger restructurings get an issue. This is not a drive-by
  change in the sense of section 4.
- Testability never justifies `@VisibleForTesting` or reflection (5.3).

### 5.5 Boy Scout Rule

**Leave every place a little cleaner than you found it.** The rule applies everywhere: production
code, tests, GUI, resources, build files, CI workflows, scripts and documentation – not only Java.

- When you touch a file or notice a problem on the way (misleading name, dead code, missing test,
  stale comment, outdated doc, slow or redundant pipeline step), fix it if the fix is small and safe.
- Keep it proportionate and separate: cleanups go into their own commit (`refactor:`, `docs:`,
  `ci:` …), never mixed into the logic change, and never as a sweeping rewrite of code you did not
  need to touch. Behavior-changing cleanups of legacy code still need characterization tests first (5.4).
- Too big for now? File an issue (with priority and size labels, section 10) instead of ignoring it.
- A cleanup must not lower coverage, weaken a quality gate or lower the OpenSSF Scorecard (8.1).

### 5.6 Clean Code principles

The yardstick for your own review (section 10, step 6), in addition to the rules of 5.1–5.4. Legacy code that
violates them is improved incrementally when touched (5.5, with characterization tests first); do not rewrite what you
do not need to change. The only accepted reason to deviate is a **measured** hot-path need (section 7), documented in a
comment.

- **Readability**: intention-revealing, pronounceable, searchable names (5.1). Code reads top-down like a newspaper
  article: public API and high-level steps first, details below (the Stepdown Rule); declare variables close to their
  use, keep scopes small. No deep nesting: use guard clauses and early returns.
- **Functions** are small and do **one** thing at **one** level of abstraction; if you can name a block within a
  function, extract it. Few parameters (ideally ≤ 3); group related ones in a `record`. No flag (boolean) arguments
  that switch behavior – write two methods. No output parameters.
- **Command–Query Separation**: a method either changes state or returns information, not both. No hidden side
  effects; prefer pure functions.
- **Classes** are small, **cohesive** (fields used by most methods) and have one reason to change. When a class grows
  or a part needs separate testing, **split it**. Keep files short enough to read in one sitting.
- **Objects and data**: objects hide their representation behind behavior; data structures (`record`s) expose data –
  do not mix the two. *Tell, don't ask* and the Law of Demeter: talk to your direct collaborators, do not chain through
  their internals (`a.getB().getC().doIt()`); put behavior next to the data it uses (no anemic data holders, no feature
  envy).
- **SOLID**: Single Responsibility, Open/Closed (extend by adding types, e.g. new tools or sprites, rather than editing
  switch chains), Liskov Substitution, Interface Segregation (small, role-based interfaces such as the listener
  interfaces), Dependency Inversion (the engine depends on abstractions it owns, never on a front end). Prefer composition
  over inheritance.
- **DRY**: every piece of knowledge has one authoritative place; but do not unify code that only looks alike (wrong
  abstraction is worse than duplication).
- **KISS** and **YAGNI**: the simplest design that passes the tests; no speculative generality, no unused parameters,
  hooks or configuration "for later".
- **Construction apart from use**: create collaborators in one place and inject them (5.3); no hidden singletons or
  global state.
- **Boundaries**: wrap third-party and JDK APIs that leak into many places behind one small class of ours; keep the
  code at the boundary easy to replace and test. Keep the happy path free of error-handling clutter by extracting it.

### 5.7 Reuse before writing

**Never write own code for a generally known principle, technique, protocol, algorithm or the like when a stable,
well maintained library with a large community implements it** (maintainer requirement; it outweighs dependency
count and JAR size).

Let the library do the whole job: for example, serialize Java objects (records) directly with Jackson instead of
building `ObjectNode`, `ArrayNode` or `JsonNode` trees by hand (maintainer requirement).

Runtime dependencies are allowed in every module, the engine included (UI toolkits stay out of it, section 2),
because the maintainer prefers a mature library over own code; the size of the JAR is generally no argument against
one. A dependency of `micropolis-foundation`, `micropolis-gameplay` or `micropolis-presentation-client` must also run on
Android (no `java.desktop`, an Android variant where the library offers one), because an Android app will use these
modules ([ROADMAP.md](docs/ROADMAP.md#platforms)). Use ready-made, mature and stable APIs and libraries wherever they can do the job, because solved problems need no
code of ours to test and maintain ([#154](https://github.com/dheid/micropolis/issues/154)). In this order:

1. JDK API or language feature (collections, `java.nio.file`, `java.time`, records, switch expressions).
2. Established library: actively maintained, stable release, widely used, GPL-3.0 compatible, no known
   vulnerabilities.
3. Own code only if neither fits; the PR says why.

- Native libraries are allowed as long as the game stays compatible with Linux, macOS and Windows (maintainer
  decision), because players on all three rely on it; the PR says how that was checked. The foundation, gameplay and
  client modules take none, because Android would need its own builds of them.
- Remove boilerplate the same way: prefer what the language, the JDK or an existing dependency generates or provides.
- Home-grown code you touch is replaced under the Boy Scout Rule (5.5), with characterization tests first (5.4).
- Exceptions: a replacement must not change simulation results or the save format (6.1, 6.2); measured hot paths may
  stay hand-written (section 7).
- Evaluated candidates are recorded in [`docs/LIBRARIES.md`](docs/LIBRARIES.md), so they are not evaluated again
  without a new reason.

### 5.8 Data exchange

For every interface that programs or models talk to (maintainer requirement):

- Follow common standards and conventions: JSON (JSON Lines for streams) in both directions, camel case member names,
  ISO 8601 dates and times, error members as in RFC 9457. Command line arguments stay ordinary arguments.
- Answers must be understandable without a key: names instead of numeric codes, numbers only for quantities.
- Keep it short, because every character costs tokens; values that exist as enum constants in the engine are used
  verbatim instead of being renamed.
- Use type parameters or specific types instead of `Object`, where possible, so that the compiler checks what is
  exchanged.

---

## 6. Game-development rules

### 6.1 Simulation integrity

- **Determinism**: given the same city file, seed and sequence of player actions, the
  simulation must produce identical results on every platform (checked by `DeterminismArchitectureTest`).
  Consequences:
  - All randomness flows through the `java.util.Random` injected into the engine instance – never `Math.random()`,
    never a new `Random()` inside logic, never a shared static generator.
  - No floating-point in simulation state where the original used integers; keep integer
    arithmetic semantics (including intentional 16-bit limits) unless deliberately changed.
  - No iteration over `HashMap`/`HashSet` where order influences results; use ordered
    collections.
  - No wall-clock time in the engine; time is `cityTime` (simulation weeks).
- **Separation of simulation and presentation**: the simulation advances in discrete steps
  (`Speed` defines delay and steps per frame). Rendering reads state; it never mutates it.
  Animation must not influence simulation outcomes: the map keeps a looping tile (`TileLoops`: smoke, cars, fire) as the
  simulation placed it, and each view counts the frames itself (`AnimatedTiles`, `MapListener.tilesAnimated`), so `TileAnimation.showEvery` can draw them at a lower rate. Only a
  sequence that ends in another tile, the explosion, advances on the map.
- **Faithfulness**: behavior of the classic game is the default; gameplay changes belong to the modern mode (6.9).
- **Balancing values** live in named constants or data files, never scattered literals; one that a mod may change is a
  `Tunable`, read through the `Tuning` of the city ([docs/MODS.md](docs/MODS.md#the-balancing-values)).
  Changes to them need a rationale (and ideally a
  [comparison of two scripts](docs/PLAYTESTING.md#comparing-two-scripts) showing the effect).
- **Tool actions** follow the existing preview/apply pattern (`ToolStroke` → `ToolPreview` →
  `ToolEffect`): compute effects without side effects, show cost/preview, then apply atomically.
  Never partially apply an action that the player cannot afford.

### 6.2 Save files and settings

- The save format is documented in `docs/SAVE_FORMAT.md`. It is a compatibility contract:
  old saves must always load. Classic files with a 128-byte header must keep working.
- Format extensions must be backward compatible (append versioned sections, keep the classic
  layout readable) and be documented in `docs/SAVE_FORMAT.md` in the same change. The map size is fixed by
  `DEFAULT_WIDTH`/`DEFAULT_HEIGHT` (120 × 100) in `CityMap`, and the format depends on it, so larger maps need such
  an extension.
- State that a checkpoint keeps is versioned too: a new part gets a new `StateLayout` and is synced with
  `StateCursor.since`, never inserted unguarded, because checkpoints are positional and timeline files of earlier games
  would be read shifted ([SAVE_FORMAT.md](docs/SAVE_FORMAT.md#timeline-file)).
- Saving must be **atomic** (`AtomicFile`): write to a temporary file in the same directory, flush, then move
  with `ATOMIC_MOVE`/`REPLACE_EXISTING`. A crash during saving must never destroy the previous save.
- Stored settings are a compatibility contract too: never derive a storage location from a package or class name.
  `Micropolis` (the window) keeps the preferences node pinned to `/micropolisj/gui`, because `userNodeForPackage` would have
  reset the settings of players when the class moved.

### 6.3 GUI and player experience

- The thread rules of the UI toolkit are absolute: access the UI only from its UI thread and never block that thread
  (no I/O, no long computations, no `sleep`). On the desktop the Compose UI thread is the AWT event thread, where the game
  also changes its city: use coroutines for long work, the `EventThreadScheduler` for periodic work, and
  `EventQueue.invokeLater` to marshal engine events that can originate off it.
- Every question to the player is asynchronous (`UserPrompts`, `PromptDialog` and the like return a `CompletionStage`),
  so the simulation pauses until the answer arrives (`SimulationPause.pausedUntil`); `SimulationLoop.whilePaused` is
  for synchronous actions such as file operations.
- Respect HiDPI: no hard-coded pixel sizes for fonts and dialogs; scale tile rendering cleanly. Fixed distances and
  sizes of controls are given in `dp` and scaled by `InterfaceScale`; the interface size is split between the display scale of Java
  (`DisplayScaling`) and that zoom ([interface size](docs/UI_GUIDELINES.md#interface-size)).
- Feedback within 100 ms for every input; confirm destructive actions (bulldozing landmarks,
  new city without saving, quitting with unsaved changes).
- Messages to the player are short, actionable and localized (`MessageFormat` for parameters,
  proper plural handling via `ChoiceFormat` where needed).

### 6.4 Accessibility

Every new or changed piece of UI follows the [accessibility rules](docs/UI_GUIDELINES.md#accessibility-rules)
(text size, contrast, never color or sound alone, keyboard only and mouse only, focus, screen readers, motion, time,
persisted settings), so that more people can play. Read them before a UI change.

### 6.5 Interface design and player experience

Information is placed by the four-level model and UI changes are reviewed against Hodent's usability pillars
([interface rules](docs/UI_GUIDELINES.md#interface-rules)).

### 6.6 Quality requirements from stores and platforms

The desktop game is published in the Snap Store for the Ubuntu App Center (maintainer decision, #677:
`snap/snapcraft.yaml`) and on itch.io, both uploaded by `release.yml`, and Flathub is its second Linux store (maintainer decision, #712:
`packaging/flatpak/`, prepared, the submission is #692); where the Android app is published is open (#586). The store
requirements that make sense for the game apply to every change: start, stability, saves, exit, system, errors,
honesty, languages, display and privacy ([store quality rules](docs/UI_GUIDELINES.md#store-quality-rules); what is
checked and what is open is in [docs/STORE_QUALITY.md](docs/STORE_QUALITY.md)). No store SDKs and no listing-only
requirements without a maintainer decision.

### 6.7 Desktop conventions

New and changed UI follows the desktop conventions for shortcuts, menus, dialogs, visual hierarchy, layout,
controls, wording and targets, one behavior on all desktop systems
([desktop convention rules](docs/UI_GUIDELINES.md#desktop-convention-rules)). Every action stays reachable without
hover, right click or a keyboard shortcut, because the Android app has none of them
([input rules](docs/UI_GUIDELINES.md#input-and-navigation)).

### 6.8 Energy and sustainability

No new periodic timer, animation or repaint while nothing changes, the game is paused or the window is minimized;
the other rules are in [docs/SUSTAINABILITY.md](docs/SUSTAINABILITY.md#rules).

### 6.9 Game design and enjoyment

Every change to how the game plays, looks or sounds follows the [game design rules](docs/GAME_DESIGN.md#rules).
The ones that shape most decisions:

- **Fun first**: a change must make the same moment more fluid, more exciting or more beautiful; features the
  maintainer has decided on (issues) and speed-ups are exempt.
- **Two modes** (maintainer decision, [#226](https://github.com/dheid/micropolis/issues/226)): the classic mode is the
  original game, graphics and rules; the modern mode is a superset with revised game graphics and sounds and deliberate
  deviations, each a switch of its own. The modern mode is the default (maintainer decision of 2026-12-21, replacing
  the classic default of #226), because players should see the current game first; classic is one switch away. The
  city file stores the mode; a file without one (older files, the sample cities, the scenarios) plays modern with every
  rule off, so
  that it gets the modern look and keeps its classic simulation (maintainer decision of 2026-12-21,
  [SAVE_FORMAT.md](docs/SAVE_FORMAT.md)).
- **Modern rendering is welcome**: only the *look* of the classic mode is fixed, not how it is drawn. The one addition
  to that look are the contact shadows and the shadows of tall buildings, on by default with a switch each (maintainer
  decision of 2026-12-23): they follow the borders of the lots, which suits the classic pictures and made the modern ones
  look like floating plates, so the modern mode never draws them (`EffectSwitch.getMode`); its own shadows follow the
  shapes of the buildings instead (`SHAPED_LIGHT`, maintainer decision of 2026-12-24, [ART_DIRECTION.md](docs/ART_DIRECTION.md#the-height-pictures)). The renderer may
  use the GPU, shaders, layers and caches in both modes, and the modern mode may add lighting, shadows, particles,
  smooth motion and higher resolution (milestone
  [Modern rendering](https://github.com/dheid/micropolis/milestone/30)), as long as the map stays readable, the
  effects respect the reduced motion setting and a software renderer still shows a playable game.
- **Toggles**: aids and changed rules can be switched off; the changed rules are on when a new city starts in or a
  city switches to the modern mode, off for a scenario or a loaded file that stores no mode and always off in the
  classic mode, so the original rules are one switch away.

---

## 7. Performance

Measure before optimizing, and keep hot paths free of allocation per tile and of large objects (pictures, arrays,
lists) per frame; a few small short-lived objects per frame are no finding. The budgets and the other rules are in [docs/PERFORMANCE.md](docs/PERFORMANCE.md); read it before changing a hot path (map scan, `TileBehavior`
and its subclasses, power scan, traffic generation, `animate()`, tile painting) or optimizing anything.

---

## 8. Security and robustness

Micropolis is an offline game, but city files are shared between people and must be
treated as **untrusted input**.

- File parsing (`CityFile`, `CityFileCodec`, any future format): validate sizes, ranges and counts before
  use; reject or clamp out-of-range tile values, negative/oversized numbers and truncated files
  with a clear error instead of corrupting state or throwing unchecked exceptions (`MapSanitizer`,
  `RecordSanitizer`). Never allocate based on unvalidated lengths. Check return values of `read(...)` (or use
  `readFully`).
- Never use Java object serialization (`ObjectInputStream`), reflection-based deserialization,
  `ScriptEngine`, or dynamic class loading for game data (checked by `ArchitectureTest`). The one exception for code from
  outside are the Lua scripts of mods in the sandbox of [docs/MODS.md](docs/MODS.md) (maintainer decision, #1529); read
  that document before any work on mods.
- File system: only read/write files the player chose or the application's own directories
  (`~/.micropolis` or platform equivalents for settings/autosaves); normalize paths, no path
  traversal from data inside files.
- No network access, telemetry or update checks without the maintainer's explicit decision and
  an opt-in for players. The only network access is `HttpReportService` (maintainer decision, #176): it sends a problem
  report to `report-server/` when the player presses Send, after showing what is sent; and `HttpReleaseSource`
  (#178): **Help → Check for Updates** asks the GitHub releases API when the player chooses it, sends only a generic
  user agent, reads at most 64 KiB and passes on only links into the releases of this repository; with the opt-in
  setting `update_check` (off by default, asked once, #179) the same check runs in the background at the start, at most
  once a day (`StartupUpdates`). Mods never cause a network access: the game downloads nothing for them and contacts no
  server (maintainer decision, #1529). The online highscores (#188) are off until the player switches them on and
  send a result only when the player publishes it. They may send and read only what
  [docs/HIGHSCORES.md](docs/HIGHSCORES.md) describes; read it before changing `score-server/`, the checker or the client
  of the lists, and correct the privacy page of the website in the same change when a field changes.
- Dependencies: keep them current (Dependabot; minor/patch updates are auto-merged once CI is green, so CI must stay
  meaningful); no SNAPSHOT or unpinned versions; check licenses for GPL compatibility.
- No secrets, tokens, personal data or absolute local paths in code, tests, resources or
  commit messages.
- Vulnerabilities are handled according to `SECURITY.md` – never disclose them in public
  issues, commits or PR descriptions before a fix is released.
- Legal: do not add trademarks, names, artwork, sounds or text of commercial games. "Micropolis"
  is the project's name; the original commercial title must not be used for branding. Only add
  assets that you created or that carry a GPL-compatible license, and record their source.
  New music and sounds are generated by Python scripts that are committed with them (maintainer decision), so that
  everything can be made again later ([docs/MUSIC.md](docs/MUSIC.md), [docs/SOUNDS.md](docs/SOUNDS.md)).

### 8.1 Supply chain and the OpenSSF Scorecard

Goal: **10/10** in the [OpenSSF Scorecard](https://scorecard.dev/viewer/?uri=github.com/dheid/micropolis);
**a change must never lower the score.** Before touching `.github/`, Gradle plugins, `packaging/` or release
configuration, read [docs/SUPPLY_CHAIN.md](docs/SUPPLY_CHAIN.md): the rule for every Scorecard check, the workflow
hygiene and how to check the score. The rules broken most easily:

- Pin every `uses:` to the full commit SHA with the version as comment; workflows start with `permissions: contents:
  read` and grant write scopes per job.
- Never put `${{ github.event.* }}` values into `run:`, and never check out pull request code in
  `pull_request_target` or `workflow_run` workflows.
- Everything reaches `main` through a pull request; agents never approve one. Who reviews is in
  [docs/SUPPLY_CHAIN.md](docs/SUPPLY_CHAIN.md) (Code-Review).
- No `paths` filter or job-level `if` on a required check; skip work with step conditions (exception: a job that only
  collects the results of the jobs it needs, [docs/SUPPLY_CHAIN.md](docs/SUPPLY_CHAIN.md)).
- No committed binaries, except the Gradle wrapper JAR that CI validates; releases are built only by the release
  workflow.
- The pull-request pipeline must not get slower; report run times before and after.

---

## 9. Product roadmap toward an excellent Micropolis

The roadmap is in [docs/ROADMAP.md](docs/ROADMAP.md). Agents may pick items from it when asked for improvements,
mark items done when they land and add new ideas with a short rationale; planned work is tracked in the GitHub
milestones.

---

## 10. Agent workflow

1. **Understand before changing**: search (`grep`/`rg`, IDE) for usages, read the relevant
   code and existing tests, check `git log` for context. Do not read the whole repository
   without need.
2. **Plan small**: prefer a sequence of small, reviewable, green commits over one big change.
3. **Test first** (5.4): write the failing test, run it and see it fail for the right reason, then implement the
   minimum, then refactor.
4. **Implement** following sections 5–8.
5. **Verify** with the targeted Gradle commands that cover the change (section 3, "Choosing the checks"); for GUI changes also
   start the game and exercise the affected feature. Report honestly what was and was not verified.
6. **Review your own diff** as a strict reviewer: correctness, edge cases (map borders, zero
   funds, empty city, max population), thread-safety, determinism, save compatibility,
   localization, performance, Clean Code (5.6).
7. **Check everything the change affects before every commit** (section 3, "Choosing the checks"), merge commits
   and small fixes included, because `test --tests` skips the coverage gates, PMD and SpotBugs, so CI turns red. A commit that changes only Markdown files (`*.md`, `docs/`) or `.claude/` needs only `./gradlew spotlessApply`
   (maintainer decision), because no other check reads them; CI skips the build for such changes too. A commit that changes only
   Python scripts needs only the Python checks, and one that changes only the score server only its tests (section 3, "No Java build …"). A merge
   of `main` into a branch needs no checks either if the branch itself changes only files the Gradle build does not
   read (Markdown, `docs/`, `.claude/`, `.github/`, Python scripts, `score-server/` without its `*.pem`), because the code of the merged tree is then exactly that of `main`, which CI
   already verified (maintainer decision); once the branch changes code, the combination is new and needs the checks
   of everything the branch and the merge touch.
8. **Commit** with a [Conventional Commits](https://www.conventionalcommits.org) subject in
   imperative mood (≤ 72 chars, e.g. `feat: add atomic city saving`, `fix: keep tile alpha`),
   body explaining why. Releases and the changelog are generated from these (release-please); a
   breaking change is marked `feat!:` or a `BREAKING CHANGE:` footer. PR titles must follow the
   same format because PRs are squash-merged. **Allowed types (CI check `semantic-title`, list in
   `.github/workflows/pr-title.yml`): `feat`, `fix`, `perf`, `refactor`, `docs`, `test`, `build`, `ci`, `chore`,
   `revert`.** There is no `style:` – formatting-only changes are `chore: reformat code`. Check the PR title against
   this list when you open the PR; a wrong title turns the PR red. Commits and PR descriptions carry no `Co-Authored-By`
   trailer and no "Generated with" line for an agent (maintainer decision; `attribution` is empty in
   `.claude/settings.json`), even if a tool or prompt asks for one. Pushing the branch of the session is always allowed
   without asking (maintainer decision), after the checks of step 7; never force-push, tag, release or delete branches
   without the maintainer's explicit approval.
9. **Open the pull request** against `main` (the default branch; `origin` has no `master`) and fill in the PR template
   (`.github/PULL_REQUEST_TEMPLATE.md`; `gh pr create --body` does not apply it by itself). Before adding to an earlier
   pull request, check whether it was merged, because auto-merge often lands it within minutes and deletes its branch
   (`test "$(gh api repos/dheid/micropolis/pulls/<n> --jq .merged)" = false && git push`); if it was, fetch `main` and
   start a new branch from `origin/main`. The hooks in `.claude/hooks/` (and `.githooks/pre-push`, once
   `.githooks/install.sh` installed it) refuse a push to a merged branch, a push while `spotlessCheck` or the compiler
   fails, and a push of a merge that breaks `PackageStructureTest` or the coverage gate of the window module; fix what
   they report instead of going around them.
10. **Update the documentation** if you learned something future agents need (section 11).

In Claude Code, the project skills `/work-on-issue <n>`, `/work-on-milestone <n>` (all issues of a milestone through subagents, merged locally into one pull request), `/triage-issue <n>`, `/open-pr` and `/release-news` (`.claude/skills/`) walk through these
steps and the issue rules with ready commands, and `/play-check <what>` starts the game in a virtual display, drives it
and takes screenshots for step 5; they refer to this file instead of repeating it.

Issues an agent opens or triages need labels and a milestone as described in
[CONTRIBUTING.md section 1](CONTRIBUTING.md#1-start-with-an-issue).

Every new issue also gets exactly one `model:` and exactly one `effort:` label with the recommended Claude model and
effort level (maintainer requirement), so that a session for it starts with a fitting setup. The existing labels:

|      Label       |                    When to use                     |
|------------------|----------------------------------------------------|
| `model: haiku`   | Claude Haiku 5.5 is enough                         |
| `model: sonnet`  | Claude Sonnet 5.5, the default                     |
| `model: opus`    | Claude Opus 5.5: design, architecture or high risk |
| `effort: low`    | Claude effort level low                            |
| `effort: medium` | Claude effort level medium                         |
| `effort: high`   | Claude effort level high                           |
| `effort: xhigh`  | Claude effort level xhigh                          |

Do not:

- change the save format, balancing constants or public behavior silently;
- disable, skip or weaken tests, Spotless, compiler checks or CI to make a build pass, or suppress, exclude or
  baseline a finding instead of fixing it (5.3b);
- add frameworks (DI containers, logging frameworks, mocking libraries) without approval;
- leave TODOs without an explanation; prefer filing them into `docs/ROADMAP.md` or as an issue.

---

## 11. Maintaining this file

This file is owned by everyone who works on the project, including agents. **Agents must update
it on their own** when they:

- discover a non-obvious fact about the code, build or tooling that cost time to find;
- receive a correction or new requirement from the maintainer that applies beyond the current
  task (record it as a rule, with the reason);
- introduce a new convention, module, command, quality gate or data format;
- finish or add a roadmap item (`docs/ROADMAP.md`).

Rules for edits:

- Put the information where it belongs (the matching section); learnings that are no rule yet go to
  [docs/LEARNINGS.md](docs/LEARNINGS.md).
- Keep this file to what every session needs, because it is loaded into every agent session and its size costs time
  in each of them (maintainer decision). Rules for one area (UI, game design, energy, supply chain) and background
  belong in the topic guide under `docs/`, with a short pointer here that says when to read it.
- Keep entries short, concrete and verifiable (name classes, commands, files). Each rule states
  its reason in one clause. State each rule once and refer to it by section number elsewhere.
- Remove or correct entries that have become wrong – stale guidance is worse than none.
- Never weaken a quality, security or compatibility rule without the maintainer's explicit
  consent; tightening is welcome.
- Keep section numbers stable, because code, other documents and `.coderabbit.yaml` refer to them.
- Include changes to this file in the same commit as the change that motivated them, or in a
  separate commit `docs: update AGENTS.md: <topic>`.
- Add a learning to [docs/LEARNINGS.md](docs/LEARNINGS.md) under its topic, dated (`YYYY-MM-DD – finding – consequence`),
  and only after the last merge of `main` into the branch, because many sessions add there and the merge conflicts
  otherwise. First look for an entry that already says it, and correct or delete entries that became wrong.

---

## 12. Learnings and known issues

The learnings are in [docs/LEARNINGS.md](docs/LEARNINGS.md), sorted by topic, so that a session loads only what its
task needs (section 11). Read the section of your topic before you start: Compose and its tests, coverage gates, PMD,
SpotBugs and architecture tests, performance, build, CI and packaging, simulation and data, the score server, tools for agents. The ones
every session needs:

- `.claude/scripts/quick-check.sh <module> [--arch] [--tests <pattern>]` fixes the mechanical findings, prints all others of the compiler, PMD and SpotBugs in one call and
  then the tests (and the coverage gate, without `--tests`) of one module – run it right after writing a class and its
  test, because PMD findings (`TooManyMethods`, also in test classes) show in no `test --tests` run.
- Every build reformats the sources (section 3), so text you want to replace may have changed, and `sd` reports no
  miss – look at the result with `rg` or `git diff`.
- `MainWindow` sits at its PMD limits and the window module at its coverage gate – put new logic into the client or
  the compose module and keep one call in `MainWindow`.
- Every request sends the whole context again (about 200,000 tokens on average), so its number decides the costs: put all
  searches and reads you can already name into one message or one command, and read a file once in the range you need.
- A `cd` lasts for the next shell call only in the main session and only inside the folders of the session; otherwise the shell
  is back in its start folder – start each command with `cd <worktree> &&`.

