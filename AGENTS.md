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
  convention plugins in `build-logic/`); modules
  `micropolis-foundation`, `micropolis-gameplay`, `micropolis-presentation-client` and `micropolis-presentation-playtest`
  (JPMS modules), `micropolis-presentation-window` (the Java code of the desktop front end, with the subsystems; class
  path) and `micropolis-presentation-painter` (class path), `micropolis-presentation-compose` (Kotlin and Compose, the composables, windows and dialogs), `micropolis-distribution` (player JAR and whole-game checks) and
  `micropolis-testing` (shared test tools), plus `micropolis-android-check` (lint and D8 of foundation, gameplay and
  client against Android, only with an Android SDK); the build needs JDK ≥ 25, locks every dependency in a `gradle.lockfile`
  and fails on version conflicts. Read [docs/BUILD.md](docs/BUILD.md) before changing a build file and
  [docs/MIGRATION.md](docs/MIGRATION.md) for the Kotlin and Compose milestones that follow
- **UI toolkit**: Compose Multiplatform (maintainer decision, [docs/MIGRATION.md](docs/MIGRATION.md)), with Kotlin only
  where Compose requires it; Swing and FlatLaf are gone (#842): no class uses `javax.swing`, `com.formdev` or the AWT
  hosts of Compose (`ComposePanel`, `ComposeWindow`, `ComposeDialog`; `ComposeArchitectureTest`). Any other toolkit, framework or library may be used as long as game
  mechanics and the look of the classic mode stay the same; native libraries under the condition in 5.7
- **Tests**: JUnit Jupiter 6 + AssertJ, ArchUnit, Jazzer, coverage via JaCoCo
- **Formatting**: Spotless: Google Java Format, unused imports removed, ktfmt for `*.gradle.kts`, flexmark for `*.md`
- **CI**: `.github/workflows/build.yml`: `./gradlew build` on Linux, Windows and macOS for every PR (macOS on the maintainer's MacBook while it is online, otherwise GitHub's runner; Linux only on
  `main`); also CodeQL, dependency review, PR title check (list in CONTRIBUTING.md)
- **Website**: `website/` (Astro, Node.js 22+, outside the Gradle modules): the homepage at `https://micropolis.daniel-heid.de`,
  built without Gradle and deployed when it changes and after each release by `.github/workflows/website.yml`; commands in [CONTRIBUTING.md](CONTRIBUTING.md#the-website), design in
  [website/DESIGN.md](website/DESIGN.md)
- **Report server**: `report-server/` (PHP, outside the Gradle modules) files the problem reports players send as issues of a private repository; released
  games depend on its address and request format ([report-server/README.md](report-server/README.md))
- **Main class**: `micropolisj.Micropolis`
- **License**: GPL-3.0 (see `LICENSE`); derived from Micropolis (C) Electronic Arts / Jason Long

### Architecture

Eight Gradle modules besides the Compose module: `micropolis-foundation` (tile data, geometry and the read and event contracts the engine and the
subsystems share; it knows neither), `micropolis-gameplay` (the core: simulation, no Jackson or picocli),
`micropolis-presentation-client` (the presentation without a UI toolkit: texts, stored settings, prompts, sounds, city
files), `micropolis-presentation-playtest` (the headless playtest adapter), `micropolis-presentation-window` (the Java code of the desktop front end: the subsystems of `micropolisj.subsystem` with platform
services and sound output, the controllers, the launcher; the windows are drawn by the Compose module), `micropolis-presentation-painter` (draws the playtest pictures with the composables, class path), `micropolis-distribution` (above all
layers: builds the player JAR, the coverage report of all modules and checks the whole game) and `micropolis-testing`
(shared test tools). The game has four layers, which the package and the module of every class name: foundation,
gameplay, subsystem (`micropolisj.subsystem`, in `micropolis-presentation-window`) and presentation. Gameplay and subsystem use
only the foundation and not each other; the presentation uses all (`LayersArchitectureTest`). The package map, the module rules and the list of architecture tests are
in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md); read it before adding a package, a module or an architecture rule, or
when unsure where a class belongs. The places to change for a new tool, building type, disaster or overlay are in
[docs/EXTENDING.md](docs/EXTENDING.md).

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

**No `clean` before a build** (maintainer decision), because it only costs time: Gradle recompiles what changed and
removes the outputs of deleted sources itself. Add `clean` only when a build behaves inexplicably.

**Module builds** speed up work in progress: `-p <module>` runs the tasks of that module, and Gradle builds the modules
it depends on automatically, so there is no `-am` and no stale artifact from a local repository. The architecture tests
that cover all modules run in distribution, so a change to packages, dependencies or `module-info.java` of another
module needs the distribution module too.

**Daemon and build cache**: `org.gradle.caching` is on, so a task whose inputs (sources, dependencies, build files,
settings) did not change is not run again. Read the task lines of the output: `UP-TO-DATE` means the outputs in
`build/` are still valid, `FROM-CACHE` means they were restored from `~/.gradle/caches/build-cache-1`, which all
worktrees share (the keys hold no checkout path; keep absolute paths out of task inputs). **Both are real results**, not
skipped work: a cached test run is the result of the same tests on the same code, and a cached PMD run found what it
found. Force a task with `--rerun` (`./gradlew -p micropolis-gameplay test --rerun`) and everything with
`--rerun-tasks`; `--no-build-cache` ignores the cache. A change to something Gradle does not see as an input (a system
library, a file read at run time) needs one of these. In CI, `main` runs every task anew and saves the outputs, which
the Linux and Windows jobs of pull requests restore, so they rerun only what the change affects; macOS and releases
run everything ([docs/BUILD.md](docs/BUILD.md#gradle-ci-caches)). `./gradlew --stop` also kills the builds of other
sessions, because one daemon serves all checkouts, so use it only when no other build runs.

**Choosing the checks** (maintainer decision): while working, use the targeted commands above (`test --tests`,
`pmdMain pmdTest spotbugsMain`, `-p <module> build`); a full `build` of all modules after every small step wastes
minutes. The usual order: red and green with `-p <module> test --tests …`, static analysis with
`-p <module> pmdMain pmdTest spotbugsMain` after each larger step, and `-p <changed module> build` once before the
commit and again after each fix, which the build cache keeps short. No command is mandatory; combine tasks, `-p` and
`--tests` as the task needs.
What is mandatory is the result: before a commit, **everything the change can affect is built, tested and checked**
with zero failures and zero warnings – the compiler with Error Prone and NullAway, the tests of every affected module
(architecture tests and golden masters included), PMD and SpotBugs of every module with changed Java code, the
coverage gate of every module whose production code or tests changed, and Spotless. Run the fast checks early and
often (static analysis without tests finds most findings in seconds), not only at the end. Before a commit, `build`
of the changed modules covers their gates, before a pull request too. Only `build` and `check` run PMD, SpotBugs and
the coverage gates; `test` runs just the tests, so a test is often red on purpose without them. `./gradlew build` of all
modules is only for changes to a build file, the build itself or what another module uses (exported API,
`module-info.java`), because CI runs it for every pull request anyway (maintainer decision).

Coverage report (after `build`): `micropolis-distribution/build/reports/jacoco/testCodeCoverageReport/html/index.html`,
per module in `<module>/build/reports/jacoco/test/html/`. The gates (`coverageGate { minimumLineCoverage }` in the
`build.gradle.kts` of each module) count the tests of the module itself over all its packages: 98.9 % for the
foundation, 97.5 % for the engine, 96.9 % for the client, 96.8 % for the playtest, 31.8 % for the window module, which holds the untested adapters (5.4a) and the subsystems (sound card, browser and taskbar need
the real system), 96.7 % for the painter, 50 % for the compose module (its window and application classes need a display), 90 %
for distribution.
To show that coverage did not decrease, compare with main instead of building it again: every push to main stores
the `jacocoTestReport.csv` of each module as artifact `module-coverage` (30 days).

```bash
gh run download -R dheid/micropolis -n module-coverage -D build/main-coverage \
  "$(gh run list -R dheid/micropolis -w build.yml -b main -e push -s success -L 1 --json databaseId -q '.[0].databaseId')"
awk -F, 'NR>1 {m+=$8; c+=$9} END {printf "%.2f %%\n", 100*c/(m+c)}' build/main-coverage/micropolis-gameplay/build/reports/jacoco/test/jacocoTestReport.csv
```

**Formatting.** Every local build runs `spotlessApply` before the compiler, so **every build reformats** Java, Kotlin
build scripts and Markdown files; CI (environment variable `CI`) only runs `spotlessCheck`, so that drift cannot hide.
Never fight the formatter, do not hand-format around it and do not disable it; commit its output. The Java and
Kotlin compile tasks depend on `spotlessApply` (`micropolis.formatting`), so a test run formats too; before a commit
also run what the CI job `Static analysis` runs, `./gradlew spotlessCheck classes testClasses pmdMain pmdTest
spotbugsMain --warning-mode=fail`, because `test --tests` skips PMD, SpotBugs and the check.
It formats every Markdown file too, so do not edit files while a build runs in the background (a build writes over the edit), and run `./gradlew spotlessApply` once after the last Markdown edit. If the formatter touches files you did not intend to change, revert those hunks (or commit them separately as
`chore: reformat code`). Every plugin or script that globs the repository must exclude `.claude/worktrees/**`, because
agent worktrees are other checkouts.

**Shell scripts** in `packaging/` are checked by ShellCheck in CI when one changes; run `find packaging -name '*.sh' -print0 | xargs -0 shellcheck` before changing one, fix findings instead of silencing them ([docs/BUILD.md](docs/BUILD.md#shellcheck-for-the-packaging-scripts)).

**Static analysis** runs in every build: `javac -Xlint:all` (without the lints that contradict this file), Error Prone
with additional opt-in checks and NullAway inside `javac` (flags in `micropolis.java-module`), SpotBugs (all confidence
levels, main code, reports in `<module>/build/reports/spotbugs/`) and PMD (all Java categories, `pmd-ruleset.xml`, main
and test code) before the tests of each module; CI runs SpotBugs, PMD and `spotlessCheck` once, in the Linux job `Static
analysis` next to the builds, the coverage gates in the Linux build, and Error Prone and the architecture tests in all but the Windows build
(`-Pmicropolis.skipPlatformIndependentChecks`, [docs/BUILD.md](docs/BUILD.md#gradle-ci-caches)). Exclude a rule only when it contradicts
this file, Google Java Style or the compiler checks, and state the reason, because the maintainer wants every fitting
rule active. `spotbugs-baseline.xml` holds only justified suppressions; never add entries to it,
remove them when fixing. PMD has no baseline,
because Gradle's PMD plugin knows none. Suppressions of any kind follow 5.3b. NullAway only checks `@NullMarked`
packages (JSpecify, `package-info.java`); `micropolisj.gameplay`, `micropolisj.subsystem` and `micropolisj.presentation` are, tests included, and new packages should be.
The module `micropolis-distribution` has no code of its own, so its `spotbugsMain` is disabled.

**Warnings break the build**, so none pile up again: javac and Error Prone warnings everywhere (`-Werror`), Gradle
warnings through `--warning-mode=fail` (deprecations of plugins, for example) and JVM warnings in the Linux CI job,
which searches its log. Run `./gradlew build --warning-mode=fail` before a commit that changes a build file. Fix the
cause; silence a warning only if a library causes it and it cannot be fixed, with a comment (5.3b). Every plugin and
dependency version lives in `gradle/libs.versions.toml`; after changing a dependency write the locks again
(`./gradlew allDependencies --write-locks`, [docs/BUILD.md](docs/BUILD.md#gradle-lock-files)).

**Speed.** Builds run in parallel (`org.gradle.parallel` in `gradle.properties`), so new tasks must be safe to run next
to others and declare their inputs and outputs, or the build cache serves stale results. Each module's tests run in four
JVMs at once (`maxParallelForks`), so a test must not rely on files or other state that a test class in another JVM
changes. Measure a build before tuning it, because guesses were wrong before; how to measure and what was measured is
in [docs/BUILD.md](docs/BUILD.md).

**Gradle versions.** CI uses the wrapper's Gradle, as you do, so a build that passes locally should pass in CI; if it
does not, run the CI command (`./gradlew build --warning-mode=fail`, with `CI=true`) before changing anything.

Settings in the build files with an explaining comment are needed even where they look removable; read the comment (and
[docs/BUILD.md](docs/BUILD.md)) before removing one.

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
   (en, bn, de, es, fr, hi, ja, pt_BR, sv, zh_CN). If you cannot translate reliably, add the English text to the locale file
   and mark it with a `# TODO translate` comment above the key.
6. No home-grown code or boilerplate where the JDK or a mature library does the job (5.7). Every new
   dependency, at runtime too, is welcome if it does such a job, and has a written justification in the PR.
7. Docs are updated: `README.md` for user-facing behavior, `CONTRIBUTING.md` for the developer workflow, `docs/` for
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
- Kotlin only in `micropolis-presentation-compose` and only where Compose requires it, with explicit API mode (public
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
  display, so the classes that open them only construct and wire (`MainWindow`, `GameApplication` and `ComposeUserPrompts`
  are the untested adapters). Decisions, state and calculations go into plain classes of the client, and composables are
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
- **Balancing values** live in named constants or data files, never scattered literals.
  Changes to them need a rationale (and ideally a headless simulation run showing the effect).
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

Micropolis is published in no store except the Snap Store for the Ubuntu App Center (maintainer decision, #677:
`snap/snapcraft.yaml`, uploaded by `release.yml`), and the store requirements that make sense for a desktop game apply
to every change: start, stability, saves, exit, system, errors, honesty, languages, display
and privacy ([store quality rules](docs/UI_GUIDELINES.md#store-quality-rules); what is checked and what is open is in [docs/STORE_QUALITY.md](docs/STORE_QUALITY.md)). No store SDKs, packaging for other stores or
listing-only requirements.

### 6.7 Desktop conventions

New and changed UI follows the desktop conventions for shortcuts, menus, dialogs, visual hierarchy, layout,
controls, wording and targets, one behavior on all systems
([desktop convention rules](docs/UI_GUIDELINES.md#desktop-convention-rules)).

### 6.8 Energy and sustainability

No new periodic timer, animation or repaint while nothing changes, the game is paused or the window is minimized;
the other rules are in [docs/SUSTAINABILITY.md](docs/SUSTAINABILITY.md#rules).

### 6.9 Game design and enjoyment

Every change to how the game plays, looks or sounds follows the [game design rules](docs/GAME_DESIGN.md#rules).
The ones that shape most decisions:

- **No feature creep**: a change must make the same moment more fluid or more exciting; features the maintainer has
  decided on (issues) and speed-ups that keep the graphics are exempt.
- **Two modes** (maintainer decision, [#226](https://github.com/dheid/micropolis/issues/226)): the classic mode is the
  original game, graphics and rules, and the default; the optional modern mode is a superset with revised game
  graphics and sounds and deliberate deviations, each a switch of its own. The city file stores the mode.
- **Toggles and consistency**: aids and changed rules can be switched off and start with the classic behavior; the
  classic mode keeps the technical limits of the original.

---

## 7. Performance

Measure before optimizing, and keep hot paths free of allocation per tile and per frame. The budgets and the other
rules are in [docs/PERFORMANCE.md](docs/PERFORMANCE.md); read it before changing a hot path (map scan, `TileBehavior`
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
  `ScriptEngine`, or dynamic class loading for game data (checked by `ArchitectureTest`).
- File system: only read/write files the player chose or the application's own directories
  (`~/.micropolis` or platform equivalents for settings/autosaves); normalize paths, no path
  traversal from data inside files.
- No network access, telemetry or update checks without the maintainer's explicit decision and
  an opt-in for players. The only network access is `HttpReportService` (maintainer decision, #176): it sends a problem
  report to `report-server/` when the player presses Send, after showing what is sent; and `HttpReleaseSource`
  (#178): **Help → Check for Updates** asks the GitHub releases API when the player chooses it, sends only a generic
  user agent, reads at most 64 KiB and passes on only links into the releases of this repository; with the opt-in
  setting `update_check` (off by default, asked once, #179) the same check runs in the background at the start, at most
  once a day (`StartupUpdates`).
- Dependencies: keep them current (Dependabot; minor/patch updates are auto-merged once CI is green, so CI must stay
  meaningful); no SNAPSHOT or unpinned versions; check licenses for GPL compatibility.
- No secrets, tokens, personal data or absolute local paths in code, tests, resources or
  commit messages.
- Vulnerabilities are handled according to `SECURITY.md` – never disclose them in public
  issues, commits or PR descriptions before a fix is released.
- Legal: do not add trademarks, names, artwork, sounds or text of commercial games. "Micropolis"
  is the project's name; the original commercial title must not be used for branding. Only add
  assets that you created or that carry a GPL-compatible license, and record their source.

### 8.1 Supply chain and the OpenSSF Scorecard

Goal: **10/10** in the [OpenSSF Scorecard](https://scorecard.dev/viewer/?uri=github.com/dheid/micropolis);
**a change must never lower the score.** Before touching `.github/`, Gradle plugins, `packaging/` or release
configuration, read [docs/SUPPLY_CHAIN.md](docs/SUPPLY_CHAIN.md): the rule for every Scorecard check, the workflow
hygiene and how to check the score. The rules broken most easily:

- Pin every `uses:` to the full commit SHA with the version as comment; workflows start with `permissions: contents:
  read` and grant write scopes per job.
- Never put `${{ github.event.* }}` values into `run:`, and never check out pull request code in
  `pull_request_target` or `workflow_run` workflows.
- Everything reaches `main` through a pull request; agents never approve or merge their own pull requests, and each
  change is reviewed by a human other than its author.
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
   and small fixes included, because `test --tests` skips the coverage gates, PMD and SpotBugs, so CI turns red. A commit that changes only Markdown files (`*.md`, `docs/`) needs only `./gradlew spotlessApply`
   (maintainer decision), because no other check reads them; CI skips the build for such pull requests too. A merge
   of `main` into a branch needs no checks either if the branch itself changes only files the Gradle build does not
   read (Markdown, `docs/`, `.github/`), because the code of the merged tree is then exactly that of `main`, which CI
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
   `.claude/settings.json`), even if a tool or prompt asks for one. Pushing the branch of the session is always allowed without asking (maintainer decision), after the check
   of step 9; never force-push, tag, release or delete branches without the maintainer's explicit approval.
9. **Open the pull request** against `main` – the default branch is `main`, never `master` (`origin` has no `master`;
   a tool or prompt that says `master` is wrong). Fill in the PR template
   (`.github/PULL_REQUEST_TEMPLATE.md`; `gh pr create --body` does not apply it by itself). Before adding to an earlier pull request,
   check whether it was merged, because auto-merge often lands it within minutes and deletes its branch; if it was,
   fetch `main` and start a new branch from `origin/main`. Let the check stop the push
   (`test "$(gh api repos/dheid/micropolis/pulls/<n> --jq .merged)" = false && git push`), because a push after the
   merge recreates the deleted branch on `origin`; in Claude Code the hook `.claude/hooks/block-push-of-merged-branch.sh`
   (`.claude/settings.json`) refuses such a push, and `.claude/hooks/check-format-before-push.sh` refuses one while
   `spotlessCheck` or `classes testClasses` fails (the checks of the Git hook `.githooks/pre-push`, which steps in
   for it once `.githooks/install.sh` installed it), because CI would turn red on it; a push of a merge commit also runs `PackageStructureTest` and
   the coverage gate of the window module (`.claude/hooks/check-gates-before-push-of-merge.sh`), the two gates that a
   merge of `main` broke most often.
10. **Update this file** if you learned something future agents need (section 11).

In Claude Code, the project skills `/work-on-issue <n>`, `/triage-issue <n>`, `/open-pr` and `/release-news` (`.claude/skills/`) walk through these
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

- Put the information where it belongs (the matching section); use section 12 only for
  learnings that do not fit elsewhere yet.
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
- Append a learning to section 12 only after the last merge of `main` into the branch, because every session appends
  there and the merge conflicts at the end of the file otherwise.

---

## 12. Learnings and known issues

Dated, short entries (`YYYY-MM-DD – finding – consequence`). Move them into the proper section
once they turn into a general rule; delete them once fixed.

- 2026-12-12 – On a Linux machine without installed fonts Java draws no text, so panel pictures of the playtest fail
  there – install a font (maintainer decision: no font dependency).
- 2026-12-13 – GNOME Shell ignores window icons and takes dock icon and name only from an installed `.desktop` file
  matched by `WM_CLASS` (`micropolisj-Micropolis`, derived from the main class; `packaging/linux/Micropolis.desktop`) –
  a plain JAR start cannot show the icon without writing files.
- 2026-12-14 – PMD's `CouplingBetweenObjects` counts only the types of fields, parameters and return values, not
  those used inside method bodies, and `CityParts` sits exactly at its threshold of 20 and `City` just below it – a
  new type in their signatures has to replace one, moving a call into a helper does not help.
- 2026-12-14 – `PackageStructureTest`'s `PACKAGES_STAY_SMALL` rule already held the bare `micropolisj.gameplay` package
  at its 30-class limit before issue #503; a new public persistence facade there (`CityRecords` renamed to
  `CityStorage`) had to reuse the existing file (`git mv` + merge) instead of adding one, and could not move to
  `gameplay.persistence` either, because that package is `CITY_MODEL` and must not depend on the `GAMEPLAY` classes
  (`CityParts`, `CityEval`, `City`) the facade needs (`CITY_MODEL_IGNORES_GAMEPLAY`).
- 2026-12-14 – SpotBugs `EI_EXPOSE_REP*` calls a type mutable if it has a method starting with `set`, `add`, `remove`
  and the like, interfaces included – name the methods of a role interface that views keep after the task
  (`subscribe`, `fundRoads`), instead of suppressing the finding.
- 2026-12-14 – Spotless' Markdown formatter (flexmark) breaks YAML front matter (it turns the closing `---` into a
  heading underline), so project skills under `.claude/skills/` have none – Claude Code then takes the name from the
  directory and the description from the first paragraph, which must say when to use the skill.
- 2026-12-14 – A map scan clears the census and fills it over the following steps of the week, and a city file stores
  the counts as they are – zone populations of a loaded city can be partial (`HistoryRecorder.restorePopulation`).
- 2026-12-14 – JaCoCo's gate counts a source line once, while summing the class rows of `jacoco.csv` counts a line
  shared by several classes once per class, so the sum reads slightly higher (playtest: 96.90 % against 96.89 %) –
  take a new gate from the last `LINE` counter in `<module>/build/reports/jacoco/test/jacocoTestReport.xml`.
- 2026-12-14 – Each JaCoCo gate counts only the tests of its own module, so splitting a module drops the coverage of a
  part whose classes were exercised by the tests of another (the front end subsystems fell from 83 % to 78 %) – move
  the tests that exercise only one part with it, and show that coverage did not decrease with the aggregate report in
  `micropolis-distribution/build/reports/jacoco/testCodeCoverageReport/testCodeCoverageReport.csv` against `main`.
- 2026-12-14 – Moving well-tested classes out of a module lowers its line coverage even though no remaining class loses
  any (moving `gui.input` dropped the front end subsystems from 86.4 % to 84.9 %) – close the gap with tests for the
  largest uncovered classes left behind (`awk -F, 'NR>1 && $8>0 {print $8, $2"."$3}'
  <module>/build/reports/jacoco/test/jacocoTestReport.csv | sort -rn | head`), never by lowering the gate.
- 2026-12-15 – Moving a type to another module needs its imports in the files of the old package, which used it without
  one: find them with `rg -lw <Type>` plus a check for the import (`rg -q`), and add the import after the `package`
  line with `sd -f m` (search-replace skill); Spotless then sorts it.
- 2026-12-19 – Dialogs have no fixed size any more: the window packs to its content, capped at the screen, and
  `DialogButtons` scrolls the content, so `DialogFitsTest` and `GameDialogFitsTest` (compose module) check that every
  dialog keeps its primary button in view at 200 % on 1280 x 800 in French; `SettingsContentSizeTest` keeps the
  settings within 1280 x 760 at 175 % and 200 %. A scroll inside the scrolling content needs a maximum height, or it
  throws.
- 2026-12-15 – A city file is not a complete copy of the state: the cycles of `SimulationClock`, the density maps and
  the sprites are missing, so a city loaded from bytes goes on differently from the one saved (a forecast from a copy
  of the file lost 1 powered zone in 300 steps) – copy a played city by playing its commands again on a new session
  (`CityHistory`). Since #450 `CityStorage.getCheckpoints()` copies a city exactly (`CityCheckpoint`), which the playtest
  does not use yet (#380).
- 2026-12-15 – A release published with `GITHUB_TOKEN` does not trigger the `release` event of other workflows, so `release.yml`
  starts `website.yml` itself with `gh workflow run` (`workflow_dispatch` is the exception to that rule); and `npm audit` findings
  of transitive packages break `dependency-review` (`fail-on-severity: moderate`), so `website/package.json` pins fixed versions
  with `overrides` until the parent packages catch up.
- 2026-12-15 – apt reads `file://` sources as the user `_apt`, which may not enter `/home/runner` (mode 750), so a
  local repository fails with "Permission denied" – pass `-o APT::Sandbox::User=root` (`smoke-test.sh`, `website.yml`);
  and `xvfb-run` as process 1 of a Docker container hangs after the script ends – test the smoke test in a container
  with `docker run --init`.
- 2026-12-15 – On a machine with Docker, LXD containers have no network (Docker sets the `FORWARD` policy to drop), so
  `snapcraft pack` fails in `apt-get update` – build in a container `ubuntu:24.04` with the host's snapcraft
  (`-v /snap:/snap:ro`, `snapcraft pack --destructive-mode`), then pack `prime/` with the host's `snap pack`; the Docker
  snap only mounts folders below the home folder that are not hidden.
- 2026-12-15 – Inside the snap, `user.home` is the real home folder, but the interface `home` denies its hidden
  folders, and a shell under another AppArmor label than `unconfined` (the Claude desktop app's) may not signal the
  snap's processes – so `packaging/smoke-test.sh <file.snap>` reports a process left running in such a session, while
  CI passes; the jpackage launcher expands `${VAR}` in its `.cfg`, which `prepare_snap` uses for `SNAP_USER_DATA`.
- 2026-12-17 – A `setContent` lambda of a Compose UI test keeps every model it captures alive, so a `ReleaseProbe` test
  never sees it released – keep the model only in a `mutableStateOf` that the test clears or replaces
  (`ModelStateTest`), and take the probe with `checkNotNull(state.value)` instead of a local variable.
- 2026-12-17 – A new project dependency of a Kotlin module (for example `runtimeOnly(project(...))`) fails the
  configuration cache with "Resolved … which is not part of the dependency lock state", and `-p <module> resolveAndLockAll
  --write-locks` did not write the lock – run `./gradlew allDependencies --write-locks` from the root instead.
- 2026-12-17 – The compose module's coverage gate counts every line, and a default lambda of `compositionLocalOf` counts as an
  uncovered line unless a test composes without a provider – test that default (`GuiTextCompositionTest`) rather than
  lowering the gate.
- 2026-12-17 – The composables read `GuiStrings` through the base name `strings.GuiStrings`, hard-coded in
  `micropolis-presentation-compose` (`GuiText.kt`), because `GuiStrings` exposes no base name for a locale-specific
  lookup; a public constant there would be a separate refactoring with its own tests.
- 2026-12-17 – PMD `TooManyMethods` counts test classes too and shows only in `build`/`pmdTest`, not in `test --tests` –
  after a new test run `-p <module> pmdTest` at once, and put a new behavior group into a test class of its own.
- 2026-12-17 – `sd` takes a replacement that starts with `- ` (a Markdown list item) as an option – write `sd -s -- 'find'
  'replace' file`; for one-off Markdown edits `Edit` is simpler.
- 2026-12-17 – `lintJvm` of `micropolis-presentation-compose` (Android lint, error `RestrictedApi` for `Density.fontScale`)
  exists only with an Android SDK, so it fails in CI but not locally – avoid restricted Compose APIs (the build
  lists them in `build/reports/lint-results.html` of CI) and read the CI log with `gh run view <id> --log-failed | grep
  -A3 'Lint found'` instead of rebuilding.
- 2026-12-17 – Before touching `MainWindow`, compute the headroom of the window gate from
  `micropolis-presentation-window/build/reports/jacoco/test/jacocoTestReport.xml` (last `LINE` counter) – a new dialog
  class there failed it three times (#817); build dialogs in the compose module and keep one call in `MainWindow`.
- 2026-12-17 – The coverage gate of `micropolis-presentation-window` sits at its measured ratio (31.8 %), so every extra
  line in the untested `MainWindow` fails it: keep calls on one line by extracting a small method with static imports,
  and check a merge of `main` with `-p micropolis-presentation-window build` before pushing.
- 2026-12-17 – A new untested adapter (a window or dialog host) lowers the coverage of `micropolis-presentation-window` below
  its gate, and `MainWindow` sits at PMD `GodClass` – put the dialog logic into `micropolis-presentation-compose`
  (`jvmMain`, 80 % against a 50 % gate), keep a thin Java host behind a small interface (`PromptDialog`) and test the
  callers with a fake; `WindowModuleArchitectureTest` moves any class without a platform API to the client.
- 2026-12-17 – `.claude/scripts/quick-check.sh <module> [--arch] [--tests <pattern>]` runs PMD and SpotBugs, prints the PMD
  findings as `file: line rule` and then the tests (and the coverage gate, without `--tests`) of one module, with
  `--arch` also the architecture tests of distribution – run it after each larger step
  instead of waiting for `build`. The Kotlin compose module has no PMD or `test` task, so the script runs its `build`.
- 2026-12-18 – Skiko's `libskiko-linux-x64.so` needs `libGL.so.1`, which the core24 snap lacks (`libgl1` in `snap/snapcraft.yaml`),
  and `xdotool search --name` found none of the snap's windows although `getwindowname` reads them – the smoke test
  searches by class `micropolisj` and matches the names itself (`find_window`); without the library the Compose
  dialog throws in the event thread and its window stays unmapped, which looks like "no window".
- 2026-12-17 – A Compose API may differ between `commonMain` and the desktop JAR (`Slider`/`SliderState` changed
  between versions, deprecations break the build with `-Werror`) – write a ten-line composable and compile it before the
  real one, and check signatures with `javap` on the pinned JAR in `~/.gradle/caches/modules-2`.
- 2026-12-17 – PMD findings of new Java types (`ShortMethodName` for `of`) show only in `pmdMain`, not in `test --tests` –
  run `.claude/scripts/quick-check.sh <module>` right after adding a type, before the full `build`.
- 2026-12-18 – `sd` replaces **every** match, so adding an import after another one (`sd 'import a.B;' 'import a.X;\nimport a.B;'`)
  duplicates it wherever the text recurs – use `Edit` for a single place, or look at the result with `sd --preview`.
- 2026-12-18 – `.claude/skills/play-check/pref-shot.sh` takes screenshots of the game for given stored settings (theme, `ui_scale`)
  without a UI automation server; the Skia layer logs "Cannot create Linux GL context" under Xvfb and falls back to software,
  which is harmless. The Swing MCP server cannot see Compose windows any more (since #842, the game has no Swing component); drive the game by keys and screenshots.
- 2026-12-18 – Several Compose ports run in parallel and each edits the same lines of `MainWindow` and `CityViews` (imports,
  the constructor of `CityViews`, the side panel), so each merge of `main` conflicted – keep a port's lines there to
  one call (a small static factory with a static import), and merge `main` before the first push, not only after the
  conflict report of the pull request.
- 2026-12-18 – PMD findings of new classes (`TooManyMethods` in tests, `AccessorNaming`, `ShortMethodName`,
  `AvoidInstantiatingObjectsInLoops`) cost one build round each – run `.claude/scripts/quick-check.sh <module>` right after
  writing a class and its test, and plan test classes with at most 10 methods, helpers included.
- 2026-12-18 – In an agent shell the working directory carries over between Bash calls, so a `cd` into a subfolder
  makes later relative paths wrong – start each command with `cd <worktree> &&`, and replace blocks with `Edit` or
  `sd`, never with `perl -0pi` (search-replace skill).
- 2026-12-18 – Skia's nearest-neighbor scaling of a 3 px tile differs from Java2D's, so the golden pictures of tile art were
  drawn again when #842 replaced Java2D (the mini map tiles are built with Skia, `MiniMapTileImages`); and
  `KeyEvent.nativeKeyEvent` of Compose Desktop is not an AWT event – compare `event.key == Key(awtKeyCode)` and put
  `onKeyEvent` before `focusable()` in the modifier chain.
- 2026-12-18 – Deleting a Swing class with its tests lowers the coverage of its module even when nothing else changes
  (subsystems 86.4 % to 81.7 %, painter, window) – add tests for the largest uncovered classes left behind in the same
  change, and keep untested adapter code (`MainWindow`) to one line by a small tested factory (`MiniMaps`).
- 2026-12-18 – A `Canvas` without a size modifier is 0 x 0 and draws nothing, which a rendering test sees only as an empty
  picture – give a picture composable `Modifier.fillMaxSize()` as its default, and look at the first golden image
  (`build/reports/compose-shots/`) before committing it.
- 2026-12-18 – A Compose test that fills the width of its default 1024 dp window lays the mini map out far taller than the
  real side panel, so the parts below it sit off screen and a click on their bar hits the wrong node – give such a
  test the real width (`setContentInSidePanelSize`).
- 2026-12-18 – A test that sets the default locale changes it for the test classes of the JVM that run at the same
  time, so a Compose test that reads texts without `LocalGuiLocale provides Locale.ENGLISH` fails now and then
  ("Ligne" for "Wire", `ToolPaletteScreenTest`) – give every test that finds nodes by text or description a locale.
- 2026-12-18 – The Dock icon on macOS comes from `java.awt.Taskbar.setIconImage` (`AppIcon.installTaskbarIcon`), not from
  the window icons, so `java -jar` showed the Java icon – nothing headless can show the Dock, so the tests only pin the
  image and that systems without a taskbar are ignored; the name under the icon stays "java" without `-Xdock:name`
  or a jpackage app bundle.
- 2026-12-18 – macOS `sed -i` takes no `\n` in the replacement and fails without a backup suffix, so a `sed` that adds
  an import did nothing and only the compiler noticed – add imports with `Edit`, and run `-p <module> compileJava`
  together with `quick-check.sh` in one command so a missing import shows up in the first round.
- 2026-12-18 – An `ImageBitmap` made before the first Compose scene of the JVM throws "No Compose UI graphics
  implementation is registered" – make pictures inside the composition (`remember`), and in a test open an
  `ImageComposeScene` before (`layerOf` in the map tests).
- 2026-12-18 – A port moves the tested Swing controllers of a part to the client, as `WindowModuleArchitectureTest`
  demands, so the window keeps only its untested adapters and its coverage drops (#833: 47.2 % to 37.3 %, #839: 37.3 % to 17.7 %, gates set to
  the new ratio by maintainer decision of the milestone); a class extracted from `MainWindow` without platform API belongs in the client
  too (`loop.PlayedCity`, listed in `CityPartsArchitectureTest` because it switches whole cities), so extracting does not raise the window's coverage.
- 2026-12-19 – Compose's `InputModeManager` starts as keyboard in every new window and turns to touch on any pointer
  press, so it cannot hide the focus ring of a dialog that just opened; `KeyboardFocusIndication` (in `MicropolisTheme`)
  tracks the last input itself, and a test that checks a ring gives the focus by keyboard (`FocusRingPixels`). And a
  `LaunchedEffect` that calls `pack()` on a dialog window ran inside Compose's own pack and broke the coroutines of the
  application – post such window calls with `EventQueue.invokeLater` (`Dialogs`).
- 2026-12-18 – Compose reads keys through `onKeyEvent` of the window (`MapDragKeyEvents`, the keys of the client), not
  through AWT dispatchers; xdotool under `xvfb-run` cannot press number pad keys, so check zooming with the plain Minus
  key (`.claude/skills/play-check/pref-shot.sh`).
- 2026-12-18 – SpotBugs `EI_EXPOSE_REP2` flags a constructor that stores a collaborator with `set*`/`toggle`-like methods;
  keep only the actions instead (`MenuActions`: a map of method references by key), and read the findings in
  `<module>/build/reports/spotbugs/main.html` – `quick-check.sh` now prints the failed SpotBugs task.
- 2026-12-18 – xdotool under `xvfb-run` without a window manager does not deliver keys reliably, and the Swing MCP
  `press_key` reaches no Compose window – check accelerators with a window manager in the virtual display, or in a
  Compose UI test.
- 2026-12-18 – The Compose compiler adds `ComposableSingletons$…` classes that keep lambdas in non-final static fields and
  count as classes of the package – `ArchitectureTest`'s static-field rule excludes them by `haveNameNotMatching(".*\\.ComposableSingletons\\$.*")`,
  because ArchUnit's simple name drops the part before the `$`, and `PackageStructureTest` counts them towards the 30
  classes (make the lambda capture something, or inline it).
- 2026-12-18 – Compose's `application { }` exits at once when no window is in its first composition, so the game is built
  before it starts (`EventQueue.invokeAndWait` in `GameApplication.run`) – keep it so; the rule to start a change to a
  window under Xvfb is in [docs/UI_GUIDELINES.md](docs/UI_GUIDELINES.md#desktop-convention-rules).
- 2026-12-18 – SpotBugs `EI_EXPOSE_REP2` also fires for the private setters that Kotlin generates for delegated properties
  (`by mutableStateOf`) – keep `MutableState` fields instead of delegates in classes that store collaborators.
- 2026-12-18 – The root package `micropolisj.presentation.compose` is at the 30-class limit of `PackageStructureTest`, so one
  more top-level Kotlin file or class breaks distribution – put a new one into a package of its topic (`compose.focus`).
- 2026-12-18 – The settings measured 754 px on macOS but 797 px in the Linux CI with the same code, because the wider
  letter spacing of `bodyLarge` wrapped the check boxes into one more row with Linux fonts – keep the settings labels at
  `MicropolisTheme.type.label`, and do not compare pixel sizes measured on macOS with a tight limit.
- 2026-12-18 – A tooltip that shows on focus is a popup with a second Compose root, so `onRoot()` fails with "found 2
  nodes" in a test that focuses such a control – capture `onAllNodes(SemanticsMatcher("root") { it.isRoot })[0]`.
- 2026-12-19 – `FocusRingPixels.showsFocusRing` (compose tests) compares a pixel with Material's default
  `lightColorScheme().primary`, so it only sees the ring of content that is not wrapped in `MicropolisTheme`.
- 2026-12-19 – A size test of a composable must measure it inside `MicropolisTheme`, because the theme raises the
  small text styles to 16 sp; without it `SettingsContentSizeTest` measured the settings too small.
- 2026-12-19 – Material3's `DropdownMenu` keeps 48 dp from the top of the window (`MenuVerticalMargin`), so a menu of
  the 32 dp menu bar opened 16 dp below it, and it cannot place a submenu beside its item – the menus use `MenuPopup`
  (`compose.window`) with a `PopupPositionProvider` of their own.
- 2026-12-19 – Every build reformats the `*.kt` and `*.java` files with Spotless (also a failed one, at compile), so an
  `sd` replacement written against the text before a build may miss it afterwards, and `sd` does not report a miss –
  run `./gradlew spotlessApply` first, check with `sd --preview`, and look at the result with `rg` or `git diff`.
- 2026-12-19 – A Compose `DialogWindow` composed outside the content of the `Window` has no owner, and AWT treats a
  modal dialog without an owner as modeless, so the game stayed usable behind its dialogs – `Dialogs` is an extension of
  `FrameWindowScope`; give every new window or native dialog an owner.
- 2026-12-19 – CI draws with DejaVu, which is wider than the fonts of a desktop, so a width test of a composable can
  pass locally and fail in CI – point `FONTCONFIG_FILE` to a `fonts.conf` whose only `<dir>` is
  `/usr/share/fonts/truetype/dejavu` and run the test with `--rerun`.
- 2026-12-19 – A new `MicropolisTool` value needs icons (`FlatToolIconsTest`), a sound (`ToolSoundFilesTest`), texts in
  all locales and a place in the palette, the pie menu and `ToolKeys`; one that builds nothing is excluded in
  `MicropolisTool.changesCity`, which the preview, the playtest and `ToolGoldenMasterTest` read.
- 2026-12-19 – Material3's `DropdownMenuItem` stops at 280 dp, so a longer entry wrapped and was clipped in a
  one-control-high row (German Options menu, #997) – menus use `MenuItem` in `GameMenuBar.kt`, which grows to its text.
- 2026-12-19 – A multiline text field in a dialog types Tab as a character and lets the Enter of a new line reach
  `DialogButtons`, which presses the primary button – take Tab for the focus and consume Enter (`ReportContent`).
- 2026-12-19 – The footer of `DialogButtons` gives a third button its full width and the primary one what is left, so a
  long label in a narrow dialog left "Send" 0 dp wide while `DialogFitsTest` passed – leave a third action out or put it into
  the content, and check the width in a long language (`ReportDialogTest.hasRoomForTheSendButtonBesideLongLabels`).
- 2026-12-19 – A problem report sends `GameOptions` and `CityOptions` as their records print themselves, so a new component
  is in the report at once – never add one that holds a path, a name or other personal data; new facts go into
  `ReportEvidence` and the list in `website/src/pages/privacy.astro`.
- 2026-12-19 – A new class with its test class first showed `TooManyMethods` (10 per class, test classes too) only in the
  full `-p <module> build` – run `.claude/scripts/quick-check.sh <module>` right after writing them, and put the money,
  number and percent formats in `LocalizedNumbers` rather than in `GameFormats`; `sd` also turns `$` in a replacement into a
  capture reference, so edit Java strings that contain `$` (money) with `Edit`.
- 2026-12-19 – The language switches while the game runs (#409): `SettingsActions.apply` sets the default locale, then
  `ShownLanguage` (called first in `MainWindow.reloadOptions`) gives the window `GuiLanguage`, which provides
  `LocalGuiLocale` and makes every `rememberModelState` read again (`LocalModelReading`). A model that keeps a formatted
  text must format it when it is read (`MessageEntry`) or get a `languageChanged()` in `ShownLanguage`'s list; a
  new `remember` of something locale-dependent in a composable takes `LocalGuiLocale.current` as its key.
- 2026-12-19 – Reviewing many issues against the code cost minutes of `gh` calls and shell loops – `.claude/scripts/issues-sync.sh
  pull <milestone> <dir>` downloads the open issue bodies once, `check <dir>` lists the files and classes they name that the code
  lacks (half a second), `push <dir>` sends back only edited bodies; replace text in them with `sd -F -- 'find' 'replace'` (the
  `--` is needed when the text starts with `- `) and look at `diff` against the `.orig` file.
- 2026-12-19 – Compose Desktop draws an `ImageBitmap` through `Image.makeFromBitmap`, which gives a mutable bitmap a new
  image on every draw (without copying it on the CPU), so a GPU renderer uploads it as a new texture each frame – draw
  large pictures that rarely change from a bitmap made with `setImmutable()` (`MapChunk`), which keeps its texture; a part
  of a picture keeps the shader placement of the whole picture (`origin` in `MapScaling`), or scaling rounds differently.
  On the CPU (software rendering) a runtime shader is interpreted and costs several times a plain image draw (pixelated map
  at 1280 × 800: 0.3 ms as an image, 6.5 ms as the exact shader), which was accepted for exact pixels (#919).
- 2026-12-19 – The events of `java.awt.desktop` (`UserSessionEvent`, `ScreenSleepEvent`) cannot be made headless
  (`HeadlessException`) – declare the unread parameter of a listener `@Nullable` and pass `null` in its test
  (`ScreenPresenceTest`).
- 2026-12-19 – Skia's bilinear (smooth) scaling rounds its last bit differently on ARM and x86, so a golden image of a
  smoothly scaled picture made on Linux failed on the macOS runner – compare such a picture with a reference drawn on
  the same machine (`ChunkBorderRenderingTest`), and keep stored goldens to unscaled or pixelated pictures.
- 2026-12-19 – On a machine with an Android SDK `./gradlew allDependencies --write-locks` also writes the Android
  configurations into `micropolis-presentation-compose/gradle.lockfile` – restore that file if the dependency you
  changed is not one of that module.
- 2026-12-19 – The query card's pollution word is never "None" (`ZoneStatusQuery` takes `max(13, …)` and then adds one, so
  clean ground reads "Moderate"), and a built factory tile pollutes while an empty zone does not – `ZoneCauses` therefore
  reads the raw overlay values, and tests that need pollution place a tile with `Factories.place` and call `scanLand()` of the parts once, no ticks.
- 2026-12-19 – A focusable Compose `Popup` keeps the pointer from the content below it, so a menu per popup cannot follow
  the pointer to another title or item – the menus of the bar are one window-sized layer (`MenuOverlay`) that places
  every open menu itself; and `sd -F` replaces nothing without a message when the text changed (Spotless reformats), so
  look for the result with `rg` or `git diff --stat` after each replacement.
- 2026-12-19 – A step of the engine takes 20 µs, but took 7 ms in the game, because a `MapListener` runs for every step
  (five a frame at the fastest speed) and the large map drew all looping tiles each time (#928) – profile the running
  game, not only the engine, and time a step with Flight Recorder's `method-timing`
  ([docs/PERFORMANCE.md](docs/PERFORMANCE.md)); `jdk.CPUTimeSample` blames the wrong methods (safepoint bias), and wall
  clock times of a benchmark vary with the builds of other sessions, so compare thread CPU time (`tools/StepProbe.java`).
- 2026-12-19 – Moving the drawing of the small map from the step into a frame callback (`withFrameNanos`, woken by a
  conflated `Channel`) cut the step to a quarter but raised the CPU time of the game by 40 %: of five reports a tick the
  waiting receiver takes the first and the channel keeps another, which asked for a second, empty frame – empty the
  channel in the frame (`MiniMapPicture`), and after moving work out of a step also compare the CPU seconds of
  `energy.sh` and the number of frames ([docs/PERFORMANCE.md](docs/PERFORMANCE.md)), not only the time of the step.
- 2026-12-19 – PMD `DoNotUseThreads` flags every `Thread` in the source, `Thread.ofPlatform()` included – give work that
  blocks an `Executor` of `MainWindow.backgroundThread()`, which carries the one justified suppression.
- 2026-12-20 – The constructor of `MainWindow` sits at the PMD `NcssCount` limit (59 statements) and `MainMenu` at `CouplingBetweenObjects` 20 – pass collaborators inline as arguments (`Restores` groups the two ways back), and a new switch in the settings goes to the section with room: the Game section is the tallest and `SettingsContentSizeTest` fails at 200 % in French with one more row there.
- 2026-12-20 – jpackage resets the modification time of the JAR on every copy (also from a finished app image into a deb),
  and an AOT cache (JEP 483) or any archive made beforehand checks it, so only an archive the installed game writes on
  its first run can match (`packaging/jvm-options.sh`); the runtime that jlink makes has no CDS archive unless
  `--generate-cds-archive` is given (which needs `bin/java`, so no `--strip-native-commands`), and without that archive
  `-XX:+AutoCreateSharedArchive` only warns. Java's `user.home` comes from the system's user database, not from `$HOME`, so
  a measurement with another home needs `JAVA_TOOL_OPTIONS=-Duser.home=…` next to `HOME=…`.
- 2026-12-20 – Killing the `java` of a measurement under `xvfb-run` left its Xvfb server running (38 of them after one
  session) – end the whole process group, and look at `pgrep -x Xvfb` and `pgrep -af micropolis` after every series.
- 2026-12-20 – On Windows PowerShell a `gh --jq` expression with `|` or `\(...)` fails ("unknown arguments") because the shell
  mangles the quotes – read with `--json <fields> | ConvertFrom-Json` and filter in PowerShell; `.claude/scripts/actionlint.ps1`
  runs the pinned actionlint there (it also reports ShellCheck findings of the workflows if `shellcheck` is on the `PATH`),
  and the "State" section of an issue can be stale (#922 asked for what #1041 had merged), so compare it with `main` first
  (`/work-on-issue`, `/triage-issue`). The development PC has no battery and `energy.sh` knows only Linux and macOS
  (`energy.ps1` is its Windows twin and shows only the CPU seconds), so the hardware checks of #922 need another
  machine.
- 2026-12-20 – The constructor of `MainWindow` hit the PMD `NcssCount` limit again with one new statement; inlining a single-use local (`MenuWindows windows`) freed it. In tests, `@CsvSource` rows that repeat a word fail PMD `AvoidDuplicateLiterals`, a `checkNotNull` counts as a second assert for `UnitTestContainsTooManyAsserts` (NullAway still rejects `Map.get` there) – look the value up in a `switch` helper that throws for unknown names, and write red-run stubs without unused fields, because `-Werror` turns those into a compile error.
- 2026-12-20 – The Android lint of the compose module (`ModifierParameter`: a composable's `Modifier` parameter is named
  `modifier`) fails only the CI job `Android check`, because the build finds no SDK without `ANDROID_HOME` – after adding or
  changing a composable's parameters run `ANDROID_HOME=~/Android/Sdk ./gradlew :micropolis-presentation-compose:lintAndroidMain`
  (half a minute).
- 2026-12-20 – The function `MicropolisTheme` paints a `Surface` behind its content, so a themed overlay wrapped around a
  full-size `Box` hid the whole map while every composable test passed – size and align an overlay outside the theme,
  and test that a click beside it reaches what lies below (`NoticeCardTest`).

