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

|        Item        |                                                                                                                                                   Value                                                                                                                                                    |
|--------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Language / runtime | Java 25 (`maven.compiler.release`), OpenJDK/Temurin                                                                                                                                                                                                                                                        |
| Build              | Maven (`pom.xml`): Maven Daemon `mvnd` locally, Maven Wrapper `./mvnw` only in CI (section 3); modules `micropolis-engine` and `micropolis-gui` (both JPMS modules) and `micropolis-testing` (shared test tools); enforcer requires Maven ≥ 3.9, Java ≥ 25, pinned plugin versions, dependency convergence |
| UI toolkit         | Currently Swing; any other toolkit, framework or library may be used as long as game mechanics and the look of the classic mode stay the same; native libraries under the condition in 5.7                                                                                                                 |
| Tests              | JUnit Jupiter 6 + AssertJ, ArchUnit, Jazzer, coverage via JaCoCo                                                                                                                                                                                                                                           |
| Formatting         | Spotless: Google Java Format, unused imports removed, `sortPom`, flexmark for `*.md`                                                                                                                                                                                                                       |
| CI                 | `.github/workflows/build.yml`: `./mvnw -B verify` on Linux, Windows and macOS for every PR (Linux only on `main`); also CodeQL, dependency review, PR title check (list in CONTRIBUTING.md)                                                                                                                |
| Main class         | `micropolisj.Micropolis`                                                                                                                                                                                                                                                                                   |
| License            | GPL-3.0 (see `LICENSE`); derived from Micropolis (C) Electronic Arts / Jason Long                                                                                                                                                                                                                          |

### Architecture

`micropolis-testing` holds the test tools both modules use (`micropolisj.testing`: `ProductionClasses`, `GamePackages`,
`ReleaseProbe`). It is a test-scoped dependency and depends on neither module, because that would be a Maven cycle;
fixtures that need the city stay in the test sources of the module that uses them.

```
micropolisj
├── Micropolis            entry point, starts Swing on the EDT (micropolis-gui)
├── playtest              micropolis-engine: headless session driven by JSON commands, with checks that report
│                         findings and replays their report folders (docs/PLAYTESTING.md)
├── painter               micropolis-gui: draws the pictures of the playtest (implements the `CityPainter` service)
├── engine                micropolis-engine: pure simulation, no desktop modules
│   ├── Micropolis        city state and simulation step (central, large – refactor carefully)
│   ├── CityEvents, MapEvents, CityOptions, SimulationClock, Census, Zones, Sprites, SpriteSpawner   parts of the city (listeners, options, time, counters, zone tiles, moving objects)
│   ├── Demand, DemandForecast, Advisor, Advice   demand for new zones and the advice given to the player
│   ├── CityListener, MapListener, EarthquakeListener   observer interfaces towards the GUI
│   ├── TileBehavior, TerrainBehavior, PowerGrid   per-tile simulation
│   ├── PopulationDensityScan, PollutionLandValueScan, CrimeScan, StationCoverage, TrafficMap, GrowthRateMap   overlays of the city; scale and values in OverlayGrid, read through OverlayView
│   ├── BuildingBehavior, GrowthZone and one class per building family (ResidentialZone, PowerPlant …)
│   ├── *Sprite, Disasters   moving objects (trains, planes, monsters, tornado …) and disasters
│   ├── map               tiles, tile specs, coordinates, zone types (TileConstants, TileSpec, TileRecipe, CityLocation)
│   ├── economy           budget and taxes (CityBudget, BudgetCalculation, TaxCollector)
│   ├── statistics        History, FinancialHistory
│   ├── event             messages and sounds the city reports (MicropolisMessage, Sound)
│   ├── setting           Speed, GameLevel
│   ├── persistence       save format (CityFile, CityFileCodec, AtomicFile, MapSanitizer, RecordSanitizer)
│   ├── build             version and commit of the game (BuildInfo)
│   ├── tool              player actions, preview → apply (*Tool, ToolStroke, ToolEffect, ToolPreview)
│   ├── evaluation        CityEval, CityProblem
│   └── generation        MapGenerator
└── gui                   micropolis-gui: Swing front end; MainWindow wires, the controllers next to it hold the logic
    │                     (SimulationLoop, GameActions, CityFiles, ToolController, MainMenuBar, SwingUserPrompts …)
    ├── render            map drawing, tile images, overlays, zoom levels, scrolling
    ├── panel             panels around the map (demand, graphs, messages, mini map, tools)
    ├── dialog            about, budget and new city panels and dialogs
    ├── persistence       Autosave, AutosaveFolder, CityReader, CityFileNames
    ├── setting           UserSettings, GameOptions, PreferenceStore, settings dialog
    ├── prompt            UserPrompts, DestructionPrompts, ConfirmationPrompt, CityChooser, ErrorReporter
    ├── audio             CitySounds, SoundOutput, ClipSoundOutput
    ├── platform          Scheduler, Browser, DisplayScaling, icon
    └── text              GuiStrings, GameFormats
micropolis-engine/src/main/resources
└── graphics/tiles.rc     tile definitions, read through `TileRecipe`
micropolis-gui/src/main/resources
├── graphics/             tiles, sprites, zone images
├── sounds/               sound effects
└── strings/              ResourceBundles: CityMessages, CityStrings, GuiStrings, StatusMessages (en, de, fr, sv)
micropolis-engine/src/main/resources-filtered/  build.properties: version and commit hash, filled in by Maven (`BuildInfo`)
```

Both `module-info.java` files declare what each module may use (describe a module in a `//` comment, because PMD
reports Javadoc there as `DanglingJavadoc`); tests run on the class path (`useModulePath=false`), because they share
packages with the code under test. Players get one JAR with both modules (`maven-shade-plugin`), written to `target/`
in the repository root.

**The single most important architectural rule:** `micropolisj.engine` must never import
anything from `micropolisj.gui`, `java.awt` (except where already unavoidable and documented) or
`javax.swing`, nor from any other UI toolkit. The engine communicates outward only through listener interfaces and value
objects. This keeps the simulation testable headless and portable to other front ends.

**Architecture tests** (ArchUnit) enforce this and the other structural rules of this file in every build, so that a
violation breaks the build instead of waiting for a review:

|             Test              |                Module                |                                                                                                    Checks                                                                                                    |
|-------------------------------|--------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `SimulationArchitectureTest`  | engine                               | headless, file access only in loading and saving, save format independent of game logic, tools only through `ToolEffect`, listener and sprite conventions                                                    |
| `DeterminismArchitectureTest` | engine                               | no wall clock, no hidden randomness, no threads                                                                                                                                                              |
| `ArchitectureTest`            | gui (the only module that sees both) | layers launcher → gui → engine, playtest → engine and painter → gui, engine, playtest; no package cycles, no mutable static fields, `System.Logger` only, no object deserialization or class loading by name |
| `PackageStructureTest`        | gui                                  | no cycles between the subpackages of engine or gui; the city model in `map`, `economy`, `statistics`, `event`, `setting` and `persistence` ignores the gameplay packages                                     |
| `FrontEndArchitectureTest`    | gui                                  | the environment only through the adapters of 5.4a                                                                                                                                                            |

The parent packages `engine` and `gui` are hubs and stay out of the cycle check. Classes that use the package-private
API of `Micropolis` (tile behaviors, sprites, disasters) or that `MainWindow` wires stay in the parent package, because
moving them out would make that API public. Package patterns live in `micropolisj.testing.GamePackages`. Adapt a rule
deliberately (new package, new adapter) in the same change; never weaken one to get a build green. ArchUnit's
`callMethod(Owner.class, name)` matches only calls whose target type is exactly `Owner` – use `callMethodWhere` with
`isAssignableTo` for inherited methods, and check every new rule against a deliberate violation. Architecture tests in
another package name package-private classes as strings (`FrontEndArchitectureTest`) instead of widening them.

---

## 3. Commands

Run from the repository root. **Every local build uses the Maven Daemon `mvnd`** (1.x), for agents and humans alike,
the check before a commit included, because its warm JVM makes builds much faster (a single test takes about 1 s
instead of 3 s; maintainer decision). It reads `.mvn/jvm.config`, so Error Prone works without extra setup. If `mvnd`
is missing (`command -v mvnd`), install it (CONTRIBUTING.md, section 2) instead of building another way. Only the CI
and release workflows (and `packaging/package.sh`, which they run) use the Maven Wrapper `./mvnw`, so that CI does not
depend on an installed Maven.

```bash
mvnd -B verify                          # all checks (what CI runs): package plus PMD, SpotBugs and the coverage gates
mvnd -B package                         # format (spotless:apply), compile, test, jar – no PMD, SpotBugs or coverage gate
mvnd -B test                            # tests only
mvnd -B test -Dtest=CityBudgetTest      # single test class (add #method for a single test)
mvnd -B spotless:apply                  # format everything
mvnd -B spotless:check                  # verify formatting without changing files
java -jar target/micropolis-*.jar       # run the game (after package)
java -cp target/micropolis-*.jar micropolisj.playtest.Playtest < commands   # headless playtest (docs/PLAYTESTING.md)
```

**No `clean` before a build** (maintainer decision), because it only costs time: the compiler recompiles a module
whose sources changed and removes the classes of deleted sources itself. Add `clean` only after deleting or moving
resources or other files that are not Java sources, because those stay in `target/` otherwise, or when a build behaves
inexplicably.

Coverage report (after `verify`): `micropolis-gui/target/site/jacoco-aggregate/index.html`, per module in
`<module>/target/site/jacoco/`. The gates (`jacoco.minimum.line.coverage`) count the tests of the module itself over
all its packages: 97.5 % for the engine (`micropolis-engine/pom.xml`), 83.5 % for the GUI (`micropolis-gui/pom.xml`).

**Formatting.** Spotless is bound to `process-sources` with goal `apply`, so **every build reformats** Java, `pom.xml`
and Markdown files. Never fight the formatter, do not hand-format around it and do not disable it; commit its output.
Formatting must not be mixed with logic changes in unrelated files: if the formatter touches files you did not intend
to change, revert those hunks (or commit them separately as `chore: reformat code`). Spotless keeps its index of
formatted files in `.cache/spotless` instead of `target/`, so that `clean` does not make it check every file again.
Every plugin or script that globs the repository must exclude `.claude/worktrees/**`, because agent worktrees are
other checkouts (they once cost 13 s per build and were reformatted by `spotless:apply`).

**Static analysis** runs in every build: Error Prone + NullAway inside `javac` (flags in `.mvn/jvm.config` and the
compiler plugin), SpotBugs (all confidence levels) and PMD (all Java categories, `pmd-ruleset.xml`) in `verify`; CI
runs SpotBugs, PMD, `spotless:check` and the coverage gates on Linux only. Exclude a rule only when it contradicts
this file, Google Java Style or the compiler checks, and state the reason, because the maintainer wants every fitting
rule active. `spotbugs-baseline.xml` holds only justified suppressions; `pmd-baseline.properties` lists known findings
as `class=Rule,Rule` – an entry hides every finding of that rule in that class. Never add entries to a baseline;
remove them when fixing. Suppressions of any kind follow 5.3b. NullAway only checks `@NullMarked` packages (JSpecify,
`package-info.java`); `micropolisj.engine` and `micropolisj.gui` are, tests included, and new packages should be.
Every module with classes sets `spotbugs.skip` to `false`, because the root switches SpotBugs off for itself.

**Warnings break the build**, so none pile up again: javac and Error Prone warnings everywhere (`failOnWarning`),
Maven plugin and JVM warnings in the Linux CI job, which searches its log (Maven 3 has no option for that). Fix the
cause; silence a warning only if a library causes it and it cannot be fixed, with a comment (5.3b). Every plugin needs
an explicit version (`requirePluginVersions`); add new plugins to `pluginManagement` with a pinned version.

**Speed.** Builds are parallel by default (`.mvn/maven.config`: one thread per core), so new plugins must be
thread-safe, because Maven warns otherwise. Surefire runs the test classes of a module in four JVMs at once
(`forkCount` in `pom.xml`, `-DforkCount=1` for one), so a test must not rely on files or other state that a test class
in another JVM changes. The modules run one after another (gui waits for all of engine, tests included), so only work
on that path shortens a build. Measure a build before tuning it, because guesses about JVM flags were wrong before:
run it with `-Dorg.slf4j.simpleLogger.showDateTime=true -Dorg.slf4j.simpleLogger.dateTimeFormat=HH:mm:ss.SSS
-Dorg.slf4j.simpleLogger.showThreadName=true`; the time between two `--- plugin:goal @ module ---` lines of the same
thread is the duration of a plugin. Sort test times with `LC_ALL=C sort -n`, because a German locale reads `17.86` as
1786. Measured so far (2026-12-13):

- Four forks halved the test time; 8 or 16 were slower, because the forks compete for the CPU and the longest class
  (`CityDynamicsTest`, about 18 s) sets the lower bound. JUnit's parallel mode in one JVM broke GUI tests and slowed
  the engine tests down – keep `forkCount` and split long test classes instead.
- `-XX:TieredStopAtLevel=1` made the build slower (Error Prone, PMD and Spotless profit from C2) – keep the default
  JIT.
- Gradle would save only 10–20 s of a cold `clean verify` – stay with Maven; Maven 4's concurrent builder and the
  build cache extension are the candidates if the build must get faster.
- Incremental builds pay off only locally: every CI job starts from a fresh checkout, and what takes time there (tests
  about 60 s, SpotBugs about 17 s) is not incremental. PMD's analysis cache (`analysisCache`, `target/pmd/pmd.cache`)
  analyzes only changed files again and cuts PMD from about 2 s to 0.6 s locally; in CI it is empty.

**Maven Daemon.** `mvnd` bundles its own Maven version (mvnd 1.0.6: Maven 3.9.16), while CI uses the wrapper's
version from `.mvn/wrapper/maven-wrapper.properties`. If CI fails where `mvnd` passed (plugin or Maven warnings, enforcer),
reproduce it with `./mvnw -B verify` before changing anything. `mvnd --stop` also kills running builds, those
of other sessions included, so use it only when no other build runs. One daemon serves all checkouts, agent
worktrees included, and its model cache may hand a build the parent POM of another checkout with the same version,
which fails with unresolved `${…version}` properties; build with `-Dmvnd.noModelCache=true` then.

**Settings that look removable but are not** (each is explained next to it in `pom.xml`):

- `-Xshare:off` in the Surefire `argLine`: Jazzer appends to the bootstrap class path, and with class data sharing
  the JVMs of `LoadFuzzTest` and `ForgedReportTest` print a VM warning that fails CI.
- JaCoCo writes its agent to `jacocoArgLine`, and the Surefire `argLine` combines both, because Surefire's late
  `@{argLine}` reads only POM properties and a POM default for `argLine` would hide `-DargLine=…`.
- `junit-platform-launcher` is pinned to `junit.jupiter.version`, because `jazzer-junit` asks for 1.9, which breaks
  test discovery with Jupiter 6.
- Surefire sets `slf4j.internal.verbosity=ERROR`, because ArchUnit logs through SLF4J without a provider.

The game needs a display, the tests do not: cover engine and GUI logic with headless tests (5.4a) and start the jar
locally only for what they cannot show (look and feel, real input).

---

## 4. Definition of Done

A change is done only when **all** of the following hold:

1. `mvnd -B verify` passes locally with zero test failures and zero warnings, and was run
   **before every commit** (section 10, step 7).
2. The change was developed **test-driven** (5.4): new or changed behavior is covered by tests that were written
   first, were seen failing for the right reason, and now pass.
3. Engine changes keep the engine free of GUI dependencies.
4. Save files written before the change still load, and the simulation still produces the same
   results for the same input – unless the change is a deliberate, documented gameplay change.
5. Every user-visible string is in the ResourceBundles, with entries for **all** shipped locales
   (en, de, fr, sv). If you cannot translate reliably, add the English text to the locale file
   and mark it with a `# TODO translate` comment above the key.
6. No home-grown code or boilerplate where the JDK or a mature library does the job (5.7). Every new
   dependency, at runtime too, is welcome if it does such a job, and has a written justification in the PR.
7. Docs are updated: `README.md` for user-facing behavior, `CONTRIBUTING.md` for the developer workflow, `docs/` for
   topic guides, this file for new rules or learnings. **Existing documentation must be updated, not only new
   documentation added**: search the docs for every statement your change makes wrong or incomplete (grep for the
   changed behavior, option, command or file name) and correct it in the same change. Each fact lives in one place;
   other documents link to it instead of repeating it.
8. The diff is minimal and focused: one logical change per commit, no drive-by renames, no dead
   code, no commented-out code, no stray debug output. The Boy Scout Rule (5.5) is the
   only exception to "no drive-by changes": small cleanups in code you touch, in their own commit.
9. Changes to `.github/`, `pom.xml` plugins, `packaging/` or release configuration follow the
   supply-chain rules in 8.1 – the OpenSSF Scorecard score must not drop.
10. All text you produce is in English (5.1a).
11. Every declaration has the smallest possible access level and none was widened for a test (5.3). Logic that is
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
ResourceBundle files (`*_de`, `*_fr`, `*_sv` …) contain other languages, because they are the product. If you find
non-English text elsewhere, translate it to English (Boy Scout Rule, 5.5).

### 5.2 Modern Java, used deliberately

- Use Lombok for accessors, constructors and `equals`/`hashCode` that would otherwise be written by hand
  (`@Getter`, `@Setter`, `@RequiredArgsConstructor`, `@EqualsAndHashCode`, `@With`), with the smallest access level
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
- `Optional` only as a return type, never as a field or parameter; never return or pass `null` where an empty
  collection, a null object or `Optional` expresses the situation.
- Streams and lambdas are welcome in UI, I/O and setup code – **not** in per-tile or per-frame
  hot loops (section 7).

### 5.3 Design

- Single Responsibility: new functionality goes into focused classes, not into the already huge
  `engine.Micropolis` or `gui.MainWindow`. When touching those classes, extract cohesive parts behind small
  interfaces – with tests first.
- Immutability by default: `final` fields, defensive copies of arrays/collections crossing API
  boundaries, unmodifiable views for read access.
- Encapsulation: fields `private`; expose behavior, not state. No new public mutable fields.
- **Smallest possible access level** for every class, constructor, method, field and nested type:
  start with `private`, widen to package-private only when another class of the same package needs
  it, to `protected` only for a real extension point, and to `public` only for the API that other
  packages (`gui` talking to `engine`) use. When you touch a declaration that is wider than needed,
  narrow it (5.5). `final` classes and methods unless designed for extension.
- **Never loosen access for tests.** Tests exercise the same API a production caller would use
  (tests live in the package of the class under test, which is why package-private types are
  testable without any change). Do not make a member `public`/package-private/`protected` just so
  a test can reach it, and **never use `@VisibleForTesting`** (or a home-made equivalent, or
  reflection / `setAccessible` in tests). If behavior cannot be tested through the existing
  visibility, that is a design signal: **split the class** – extract the logic into a small,
  focused class with its own honest API and test that class.
- No new mutable `static` state. Inject collaborators (e.g. `Random`, clock, file system access)
  through constructors so they can be replaced in tests.
- Fail fast: validate arguments at public API boundaries. Check preconditions with Guava `Preconditions`
  (`checkNotNull`, `checkArgument`, `checkState`, static imports, `%s` messages; maintainer requirement, PMD
  `UsePreconditions` rejects `requireNonNull`). Internally, rely on invariants and `assert` for programmer errors.
  Wrong input of a player or program is no precondition: answer it with a checked exception or a message.
- Exceptions: use exceptions, not error codes, and not for control flow; never swallow; never return `null` to signal
  failure. Catch only what you can handle; otherwise wrap with context
  (`new IOException("Cannot read city file " + file, e)`). Show user-facing errors via the GUI
  with localized messages; log with the JDK `System.Logger`, never `printStackTrace()`.
- Resources: always `try-with-resources` for streams, readers, audio lines.
- Comments explain **why**, not what; before you write one, rename or extract. Delete commented-out code and noise
  comments. Public types and non-trivial public methods get Javadoc. Simulation formulas taken over from the original
  get a comment naming their purpose.

### 5.3a Code rules the build enforces

A violation breaks `verify`, so that reviews do not have to catch it. The PMD rules are XPath rules at the
end of `pmd-ruleset.xml`; they cover production and test code. Check a new or changed rule against a deliberate
violation.

|                                              Rule                                              |                                  Checked by                                  |
|------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------|
| One class, interface, enum, record or annotation per file, no member or local types            | PMD `OneTypePerFile`                                                         |
| Interfaces do not end with `Interface` or `Ifc`, abstract classes do not start with `Abstract` | PMD `NoInterfaceSuffix`, `NoAbstractPrefix`                                  |
| Instance fields are private                                                                    | PMD `PrivateInstanceFields`                                                  |
| Methods that only read or assign a field are named `get`/`is`/`has`/`can`/`should` or `set`    | PMD `AccessorNaming`                                                         |
| Lombok for plain getters, setters, field-assigning constructors, `equals` and `hashCode`       | PMD `UseLombokAccessor`, `UseLombokConstructor`, `UseLombokEquality`         |
| Methods that do not use their instance are static                                              | Error Prone `MethodCanBeStatic` (private), PMD `NonPrivateMethodCanBeStatic` |
| Assertions with AssertJ only                                                                   | PMD `UseAssertJ`                                                             |
| No `var`                                                                                       | PMD `UseExplicitTypes`                                                       |
| Preconditions with Guava                                                                       | PMD `UsePreconditions`                                                       |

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
  unless justified – prefer hand-written fakes and small test builders (`TestTown`). Architecture rules use ArchUnit's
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
  and compare the result with a stored expectation; `RenderingTest` compares drawn pictures pixel by pixel with
  `micropolis-gui/src/test/resources/rendering/` and writes differing ones to `micropolis-gui/target/rendering/`. A pure
  refactoring must not change them; a deliberate change updates the expectation and explains it in the PR.
- Round-trip tests for load/save (`save → load → equal state`) and tests with malformed and
  truncated files; parsers of external data get a Jazzer `@FuzzTest` (`LoadFuzzTest`; the normal build replays its
  seeds, `JAZZER_FUZZ=1` fuzzes).
- Coverage: new and changed code should be covered ≥ 90 % (line) and the overall JaCoCo coverage
  must never decrease (gates in section 3). Coverage is a floor, not a goal – assert meaningful outcomes.

### 5.4a Design for testability (headless first)

**Write code that is easy to test automatically, and restructure existing code when it is not**, because behavior that
only a person at a screen can check gets broken unnoticed ([#159](https://github.com/dheid/micropolis/issues/159)).

- **Headless by default**: every test runs without display, audio device, user input or network; Surefire sets
  `java.awt.headless=true`. A test that needs a display is the exception and the PR says why no headless test can do it.
- **Logic out of windows**: `JFrame`/`JDialog` cannot be created headless, so window and dialog classes only construct
  and wire (`MainWindow` and `SwingUserPrompts` are the untested adapters). Decisions, state and calculations go into
  plain classes, or into components (`JPanel`/`JComponent`) that tests render into a `BufferedImage` with `printAll`.
- **Replaceable environment**: clock, timers, randomness, sound, files, preferences and user prompts (file chooser,
  confirmation) are passed in through constructors as small interfaces (`Scheduler`, `SoundOutput`, `PreferenceStore`,
  `UserPrompts`, `Browser`); logic never calls `System.currentTimeMillis()`, `AudioSystem`, `JOptionPane` or the like
  itself. Tests use hand-written fakes (as `FakePreferenceStore`).
- **Leak checks**: whatever holds on to a city, sprite or listener gets a test with `ReleaseProbe`
  (`micropolis-testing`) showing that the discarded object is released, because the game runs for hours. A new view of
  the city joins `CityViews`, so that replacing the city reaches it. The Swing look and feel holds on to the buttons and
  sliders it painted last, and through their listeners to the panel and its city: a panel painted off screen detaches
  its listeners when discarded (`BudgetPanel.dispose`), and `ReleaseProbe` tests paint another city before they probe.
- **Observable results**: prefer methods that return a value or change state visible through the existing API over
  side effects that can only be seen on screen.
- **Refactor for testability**: if a change touches code that cannot be tested, create the seam first – pin the
  behavior as far as it can be reached, extract the class, add the tests, then change the behavior (5.4). Do it in its
  own commit and keep it as small as the change needs; larger restructurings get an issue. This is not a drive-by
  change in the sense of section 4.
- Testability never justifies wider access levels, `@VisibleForTesting` or reflection (5.3).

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
  interfaces), Dependency Inversion (the engine depends on abstractions it owns, never on `gui`). Prefer composition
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
one. Use ready-made, mature and stable APIs and libraries wherever they can do the job, because solved problems need no
code of ours to test and maintain ([#154](https://github.com/dheid/micropolis/issues/154)). In this order:

1. JDK API or language feature (collections, `java.nio.file`, `java.time`, records, switch expressions).
2. Established library: actively maintained, stable release, widely used, GPL-3.0 compatible, no known
   vulnerabilities.
3. Own code only if neither fits; the PR says why.

- Native libraries are allowed if the game still installs and plays without problems on macOS, Windows and Linux,
  because players on all three rely on it: the libraries for each system and processor architecture ship with the game
  (no manual installation, no download at start, 6.6), they come from pinned Maven dependencies and are never committed
  (8.1), and the PR says how installing and playing were checked on all three.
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
  Animation must not influence simulation outcomes.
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
  `DEFAULT_WIDTH`/`DEFAULT_HEIGHT` (120 × 100) in `Micropolis`, and the format depends on it, so larger maps need such
  an extension.
- Saving must be **atomic** (`AtomicFile`): write to a temporary file in the same directory, flush, then move
  with `ATOMIC_MOVE`/`REPLACE_EXISTING`. A crash during saving must never destroy the previous save.
- Stored settings are a compatibility contract too: never derive a storage location from a package or class name.
  `UserSettings` keeps its preferences node pinned to `/micropolisj/gui`, because `userNodeForPackage` would have
  reset the settings of players when the class moved.

### 6.3 GUI and player experience

- The thread rules of the UI toolkit are absolute: access the UI only from its UI thread and never block that thread
  (no I/O, no long computations, no `sleep`). In the current Swing front end this is the Event Dispatch Thread (EDT):
  use `SwingWorker` for long work, Swing `Timer` for periodic UI work, and marshal engine events with
  `SwingUtilities.invokeLater` if they can originate off the EDT.
- Pause the simulation timer around modal dialogs and file operations (`SimulationLoop.whilePaused`).
- Respect HiDPI: no hard-coded pixel sizes for fonts and dialogs; scale tile rendering cleanly. `sun.java2d.uiScale`
  is read once when AWT starts, and Linux Java ignores the desktop scaling except `GDK_SCALE`, and only whole factors –
  set the scale before the first AWT use (`DisplayScaling`).
- Feedback within 100 ms for every input; confirm destructive actions (bulldozing landmarks,
  new city without saving, quitting with unsaved changes).
- Messages to the player are short, actionable and localized (`MessageFormat` for parameters,
  proper plural handling via `ChoiceFormat` where needed).

### 6.4 Accessibility

Required for every new or changed piece of UI, so that more people can play; thresholds, background and sources
(Xbox, Game Accessibility Guidelines, AbleGamers APX) are in [`docs/UI_GUIDELINES.md`](docs/UI_GUIDELINES.md).
Existing gaps are roadmap items (section 9), not a reason to add new ones.

- **Text**: body height ≥ 18 px at 1080p, scalable to 200 %; no text in images; layouts grow with longer
  translations.
- **Contrast**: text ≥ 4.5:1, large text and inactive elements ≥ 3:1, meaningful icons and lines ≥ 3:1. Test
  color constants for contrast in unit tests.
- **Color and sound** are never the only channel: add a label, shape or pattern (overlays, graphs and the demand
  indicator need legends or patterns usable for color-blind players), and show every audible warning.
- **Input**: everything works with keyboard only and mouse only, without held or simultaneous keys where
  avoidable; menus have mnemonics and accelerators, focus order is logical; new shortcuts are defined in the bundles
  like existing ones, never hard-coded.
- **Focus** is visible, moves into opened dialogs and returns afterwards; Esc closes every dialog.
- **Screen readers**: every control, icon-only buttons included, has a localized accessible name.
- **Motion**: no more than 3 flashes per second; new blinking, shaking or moving effects can be switched off.
- **Time**: nothing the player must read or act on disappears on a timer without a way to read it again.
- **Settings** are persisted; assistance never locks a player out of content.

### 6.5 Interface design and player experience

- **Place information by the four-level model** (Fagerholt & Lorentzon): the state of one place belongs on the map
  (diegetic or spatial), city-wide numbers in panels (non-diegetic), meta screen effects only as an optional extra.
- **Review UI changes against Hodent's usability pillars**: signs and feedback, clarity, form follows function,
  consistency, minimum workload, error prevention and recovery, flexibility.
- **Engagement** comes from visible goals and progress and from difficulty the player controls, not from
  interruptions, pressure or forced effects (more in 6.9).
- **References** such as Game UI Database and Interface In Game are for studying patterns only; never copy their
  artwork or layouts, because it is third-party work (section 8).

### 6.6 Quality requirements from stores and platforms

Micropolis will not be published in any store (maintainer decision). The quality requirements of stores and console
certification that make sense for a desktop game still apply to every change, because they describe what players may
expect; sources are in [`docs/UI_GUIDELINES.md`](docs/UI_GUIDELINES.md).

- **Start**: a fresh installation starts on a clean machine without further downloads; an unsupported system gets a
  message that says so.
- **Stability**: the game never crashes or freezes, also not after the computer sleeps and resumes; it stays
  responsive and handles exceptions.
- **Saves**: a save is never lost or damaged, and overwriting one needs the player's consent.
- **Exit**: the player can quit from a menu, the game shuts down cleanly, and nothing keeps running afterwards.
- **System**: no auto-start, no change to operating system settings without consent, no self-updater, and
  uninstalling removes the program cleanly.
- **Errors**: messages say in the player's language what happened and what to do; stack traces are optional details.
- **Honesty**: README, release notes and screenshots match the build; only features and accessibility support that
  really work are claimed; supported input devices and system requirements are named.
- **Languages**: every language offered is complete (`BundleCompletenessTest`).
- **Display**: windows and dialogs fit on 1280 × 800.
- **Privacy**: no data collection, no advertisements, no rating prompts (network rules in section 8). Sharing that the
  player explicitly starts or opts into (highscores, problem reports, update checks) is allowed; README says so as soon
  as such a feature exists.

Do not add store SDKs, store packaging or requirements that only serve a listing (age ratings, achievements,
controller certification, sandboxing), because no store release will happen.

### 6.7 Desktop conventions

From the Apple HIG, Microsoft Fluent / Windows, GNOME HIG and Material Design, so that the game behaves as players
expect; details, the shortcut table and a worked example are in [`docs/UI_GUIDELINES.md`](docs/UI_GUIDELINES.md). One
behavior on all operating systems, without platform variants, so there is only one interface to build and test. Vendor
visual styles, icons and fonts are not copied (section 8). These rules apply to new and changed UI.

- **Shortcuts**: the standard keys for standard commands (Ctrl-based); never reassign them.
- **Menus**: disable items that do not apply instead of hiding them; an ellipsis (…) only when more input is needed.
- **Dialogs**: buttons name the action instead of Yes/No/OK; primary action at the far right, secondary actions to
  its left, Cancel/Quit or a destructive alternative at the far left, set apart; Esc cancels; Enter never confirms
  something destructive; no dialog only to inform and no stacked dialogs.
- **Visual hierarchy**: exactly one primary action per dialog, set as default button (Enter) and filled with the
  palette's accent color; all other buttons plain and alike, so the next step is obvious at a glance.
- **Layout**: the same window margin on all sides (16 px), 8 px between related controls, 16 px between groups, from
  shared constants; window sized from its content, no large empty areas; controls sit next to what they act on
  (preview navigation under the preview), and every group of options has a label naming the setting.
- **Controls**: radio buttons (2–5 options) left-aligned under their label, or a segmented control; compact arrow
  buttons with tooltip and accessible name for stepping through items; generous button padding; previews in a
  hairline frame with slightly rounded corners instead of bevel borders.
- **Wording**: in English, title case for menu items, buttons, titles and tooltips, sentence case for other labels
  and messages; labels short and action-oriented (*Play*, *Next*), without words the context already gives; never
  assemble sentences from fragments.
- **Targets and spacing**: controls at least 24 × 24 px at 100 % scaling, spacing on an 8 px grid, a tooltip on every
  icon-only control.

### 6.8 Energy and sustainability

The game runs for hours, often paused or in the background, so idle work costs most; background and sources are in
[`docs/SUSTAINABILITY.md`](docs/SUSTAINABILITY.md).

- No new periodic timer, animation or repaint that runs while nothing changes, the game is paused or the window is
  minimized.
- Saving energy that the player can notice, such as pausing in the background, is a persisted option.
- A change to the game loop or painting reports CPU load running, paused and minimized in the PR.
- New content about ecology, economy or technology is checked against the pitfalls in the same document, and no
  problem is shown without something the player can do about it, because hopelessness makes players turn away.

### 6.9 Game design and enjoyment

The game must stay engaging, exciting, fun, pleasant and beautiful; frameworks, review questions and sources are in
[`docs/GAME_DESIGN.md`](docs/GAME_DESIGN.md).

- **No feature creep**: every change to the game answers one question with yes: *does it make the same moment more
  fluid or more exciting?* "Modern games do it this way" is not a reason. Features the maintainer has decided on
  (recorded as issues) and changes that make the game faster or more efficient without essentially changing its
  graphics are not feature creep.
- **Two modes**: the classic mode is the original game, graphics and rules, and is the default; the optional modern
  mode shows the same city with revised game graphics and deliberate deviations from the original, such as seasons,
  because players choose between the two (maintainer decision, [#226](https://github.com/dheid/micropolis/issues/226)).
  There is one choice, not a separate view and rule mode. For now the mode covers the game graphics (map, tiles,
  sprites, animations, tool icons, mini map) and the sounds and music, not the desktop interface around the map.
  Classic mode keeps the simulation results and save files of the original; the city file stores the mode and its
  switches. The modern mode is a superset: everything the classic mode offers is also available in it, unchanged or
  optionally adapted (for example to its art direction), so that choosing the modern mode never costs a feature.
- **Toggles**: aids, displays and changed rules can be switched off in the settings, and rules start with the classic
  behavior, so that the original feel is always one click away; every deviation of the modern mode is a switch of its
  own, documented in the PR.
- **Aesthetic consistency**: the classic mode (map, tiles, sprites, animations, tool icons, sounds and music) keeps the
  technical limits of the original: color palette, resolution, sound quality and style. Anything that looks or sounds
  too modern or too smooth breaks the illusion. The graphics and sounds of the modern mode may differ in palette,
  resolution, sound quality and style, but follow one art direction of their own. The user interface around the map
  (windows, dialogs, menus, buttons) may be made somewhat more attractive. Accessibility (6.4) comes first where the
  two conflict.
- **Experience first** (MDA): a design issue names what the player should feel, and a rule change is checked for the
  behavior it produces in a running city, not only for the rule itself.
- **Core loop first** (30 seconds of fun): zoning, connecting and watching growth must be enjoyable by itself; polish
  it before adding features, and vary its context instead of repeating it.
- **Meaningful play**: every player action has a visible result now and a consequence later.
- **Learning and flow**: the city brings new problems as it grows, challenge stays between boring and overwhelming,
  and solved chores are not asked for again.
- **Autonomy and competence** (SDT/PENS): several ways to succeed, understandable causes, controls that need no
  thought, and goals the player may ignore.
- **Game feel**: immediate and predictable response; sound and animation confirm actions and never delay or hide them.
- **Beauty**: new graphics and sounds keep the map readable.
- **Cursed problems**: when two promises to the player contradict each other, say so in the issue and decide which
  one gives way, instead of compromising both by accident.
- **Playtest**: a change to how the game plays is tried in a running game by playing, and the PR reports what was
  observed, because tests cannot judge fun. The headless playtest ([`docs/PLAYTESTING.md`](docs/PLAYTESTING.md))
  helps to reproduce and measure, not to judge fun.
- **No manipulation**: no habit or pressure tricks (daily rewards, waiting timers, pull-back notifications).

---

## 7. Performance

The default map is 120 × 100 tiles; the simulation must stay smooth at the fastest speed on a
low-end laptop. Targets:

|                     Budget                     |                 Target                  |
|------------------------------------------------|-----------------------------------------|
| One simulation step (full city, fastest speed) | ≤ 2 ms average on a mid-range CPU       |
| Frame time while scrolling / animating         | ≤ 16 ms (60 fps)                        |
| Startup to playable window                     | ≤ 2 s                                   |
| Steady-state allocation in the simulation loop | ~0 bytes per step (no garbage per tile) |

Rules:

- **Measure first.** Optimize only with evidence: JDK Flight Recorder (`-XX:StartFlightRecording`),
  `jcmd`, or a JMH benchmark in a dedicated source set. Put numbers before/after into the PR.
- Hot paths (map scan, `TileBehavior` and its subclasses, power scan, traffic generation, `animate()`, tile
  painting): primitive arrays, no boxing, no streams/lambdas/iterators allocating per call, no
  string concatenation, no logging, no exceptions for control flow.
- Prefer flat or row-major arrays and cache-friendly iteration order; avoid recomputation by
  maintaining incremental state (dirty flags, counters) – but keep it testable.
- Rendering: repaint only dirty regions (`repaint(Rectangle)`), cache tile images as
  compatible/accelerated images, never decode or scale images inside `paintComponent`, never
  allocate large objects per frame.
- Load resources once (tiles, sounds, bundles) and reuse them; release audio resources after
  playback.
- Big-O matters: no O(n²) scans over the whole map inside per-tile processing.
- Do not trade readability for micro-optimizations that were not measured to matter.

---

## 8. Security and robustness

Micropolis is an offline desktop game, but city files are shared between people and must be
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
  an opt-in for players.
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

Goal: **10/10** in the [OpenSSF Scorecard](https://scorecard.dev/viewer/?uri=github.com/dheid/micropolis)
(plan and open work: milestone "OpenSSF Scorecard 10/10"; 7.3 on 2026-12-12, with Code-Review, CII-Best-Practices,
Signed-Releases, Fuzzing and Branch-Protection still low). Every rule below protects one Scorecard check; **a change
must never lower the score.** Look at the current result before and after touching CI, build, packaging or release
files:

```bash
curl -s https://api.securityscorecards.dev/projects/github.com/dheid/micropolis \
  | python3 -c "import sys,json;d=json.load(sys.stdin);print(d['score']);[print(c['score'],c['name'],c['reason']) for c in d['checks']]"
```

|          Check           |                                                                                                                                                                                                                                                Rule for every change                                                                                                                                                                                                                                                 |
|--------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Token-Permissions        | Each workflow starts with top-level `permissions: contents: read` (or `{}`). Grant write scopes **per job**, only the scopes that job needs. Never `write-all`, never write permissions at top level.                                                                                                                                                                                                                                                                                                                |
| Pinned-Dependencies      | Pin every `uses:` (first- and third-party) to the full 40-character commit SHA with the version as trailing comment: `uses: actions/checkout@<sha> # v7.0.1`. Look the SHA up with `gh api repos/OWNER/REPO/commits/TAG --jq .sha`. No `curl \| sh`, no unpinned `pip`/`npm` installs in workflows or scripts. Dependabot keeps SHA pins current. Maven plugins keep explicit versions (enforcer).                                                                                                                   |
| Dangerous-Workflow       | No `pull_request_target`/`workflow_run` workflow that checks out or runs pull request code. Never put `${{ github.event.* }}` values (titles, branch names, comment text) into `run:` – pass them through `env:`.                                                                                                                                                                                                                                                                                                    |
| SAST                     | CodeQL stays a required check, without workflow path filters: pull requests skip the analysis steps of a language whose sources or build did not change (`relevant` patterns in `codeql.yml`; extend them with new kinds of sources), pushes to `main` and the weekly run always analyze. Do not add the ruleset rule "Require code scanning results" again: it blocks pull requests whose analysis was skipped. Fix alerts; dismiss only under 5.3b, with a written reason; never delete the workflow to get green. |
| Vulnerabilities          | No dependency with a known vulnerability (`dependency-review` blocks it, `osv-scanner.yml` checks weekly). Handle Dependabot **security** PRs before anything else.                                                                                                                                                                                                                                                                                                                                                  |
| Binary-Artifacts         | Never commit compiled or opaque binaries (`.jar`, `.class`, `.exe`, `.dll`, `.so`, archives, installers). The Maven wrapper stays script-only (`mvnw`, `.mvn/wrapper/maven-wrapper.properties`). Images and sounds are fine.                                                                                                                                                                                                                                                                                         |
| Security-Policy          | Keep `SECURITY.md` accurate (contact, supported versions, automated checks).                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| License                  | `LICENSE` stays untouched; new files must be GPL-3.0 compatible.                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| Dependency-Update-Tool   | Keep `.github/dependabot.yml` covering Maven and GitHub Actions.                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| CI-Tests                 | Every pull request that changes code is built and tested on all three systems; never merge with CI red.                                                                                                                                                                                                                                                                                                                                                                                                              |
| Branch-Protection        | Everything reaches `main` through a pull request. Never push to `main`, never bypass or weaken the ruleset (pull request with resolved threads, required checks on an up-to-date branch, linear history, no force pushes or deletion). If a required check is renamed, update the ruleset in the same change and tell the maintainer (it requires `Build (<os>-latest)`, `semantic-title` and `Analyze (…)`).                                                                                                        |
| Code-Review              | Agents never approve or merge their own pull requests. Each change is reviewed by a human other than its author; keep `.github/CODEOWNERS` current.                                                                                                                                                                                                                                                                                                                                                                  |
| Signed-Releases          | Releases are built **only** by the release workflow (release-please → Package). Signatures and provenance files are attached to the release; never upload hand-built artifacts and never edit a published release.                                                                                                                                                                                                                                                                                                   |
| Fuzzing                  | Every new parser of external data (city files, future formats) gets a Jazzer `@FuzzTest` next to its unit tests.                                                                                                                                                                                                                                                                                                                                                                                                     |
| CII-Best-Practices       | Keep README, CONTRIBUTING, SECURITY and the test/CI setup truthful; they back the answers of the OpenSSF Best Practices badge.                                                                                                                                                                                                                                                                                                                                                                                       |
| Maintained, Contributors | Triage issues, keep `good first issue` / `help wanted` labels meaningful, answer contributors – activity and community are scored.                                                                                                                                                                                                                                                                                                                                                                                   |

Workflow hygiene:

- Never "optimize" or restructure workflows wholesale. Review workflow diffs line by line: a bulk cleanup once
  reverted `release.yml` to the old trigger and silently disabled release-please.
- New action or tool → justify it in the PR, pin it, and set minimal permissions in the same change.
- **Minimize pipeline run times – this is a standing goal, not a one-off.** Every change to a workflow, the
  build or the test suite must keep the wall-clock time of the pull-request pipeline equal or lower, and
  the Boy Scout Rule (5.5) applies: if you see a slow or redundant step, speed it up. Concretely: run independent
  jobs in parallel, avoid duplicate work across jobs and OSes, keep tests fast and free of sleeps, build
  only what a job needs, and fail early. Check the run time of the affected workflows before and after
  (`gh run list --workflow <file> --json databaseId,createdAt,updatedAt`) and report it in the PR.
- Keep pipelines cheap: set up JDK and caches only through the composite action `.github/actions/setup-java-maven`,
  whose `restore-keys` fallback keeps a `pom.xml` change from downloading everything again (Maven Central rate-limits
  with HTTP 429); `cache-warm.yml` fills the Windows/macOS caches that pull requests read. Cancel superseded runs
  (`concurrency`), set `timeout-minutes`, run coverage/formatting once (Linux) and skip tests in release builds that
  already passed in the PR.
- Never put `paths`/`paths-ignore` or a job-level `if` on a **required** check – a skipped matrix job reports an
  unexpanded name and blocks merging forever. Skip work with step conditions instead (as `build.yml` does for
  documentation-only pull requests).
- Secrets only as repository secrets, never echoed, never available to pull requests from forks.
- release-please: the XML updater for `pom.xml` must use `local-name()` in its xpath (`release-please-config.json`),
  because the POM has a default namespace – v2.1.0 once shipped with 2.0.0 artifacts. After touching the config, check
  that the release PR changes `pom.xml`.
- Releases stay drafts until the `sign` job of `package.yml` has attached the signatures and publishes them, because
  immutable releases accept no later uploads – attach new release files before that job.

---

## 9. Product roadmap toward an excellent Micropolis

Agents may pick items from this list when asked for improvements. Each item must follow every
rule above (tests, determinism, save compatibility, localization). Mark items as done here when
they land, and add new ideas with a short rationale. Planned work is tracked in the GitHub milestones.

**Reliability and comfort**

- [x] Atomic saving (`AtomicFile`) and periodic autosave with rotation (`Autosave`, last 3 autosaves).
- [x] Validated loader: out-of-range values are clamped, any byte sequence loads or is rejected
  (`LoadSanitizingTest`, `LoadFuzzTest`).
- [ ] Undo/redo for building and bulldozing (command pattern on top of `ToolEffect`).
- [x] "Unsaved changes" detection on every exit path (`UnsavedChanges`, `CityFiles.mayDiscard`).
- [x] Persisted preferences: sound, difficulty, zoom, smooth scaling, reduced motion, interface size, autosave,
  language, window bounds and recent cities (`UserSettings`).
- [ ] Persist the simulation speed.
- [ ] Localized, actionable message for unexpected errors and failed loading or saving; today the dialog shows the
  exception text (6.6, [#164](https://github.com/dheid/micropolis/issues/164)).
- [ ] Option to pause while the window is minimized or in the background (6.8).
- [ ] Stop the blink timer of the map while paused or minimized (6.8).

**Gameplay depth (classic-compatible, switchable)**

- [ ] Scenario mode with goals and time limits, defined in data files.
- [ ] Advisors that explain the top city problems with concrete, clickable suggestions
  (based on `CityEval`/`CityProblem`).
- [ ] Query tool tooltips showing why a zone does not grow (power, traffic, pollution, crime,
  land value).
- [ ] Additional overlays and graph ranges; exportable statistics (CSV).
- [ ] Optional larger map sizes (without breaking the classic 120 × 100 save format).

**Technical foundations**

- [x] Headless tests for as much behavior as possible: injectable environment, thin windows (#159).
- [x] Maven and JPMS modules `micropolis-engine` and `micropolis-gui` (#51).
- [x] Extract load/save, power grid, budget, disasters, demand, overlay scans, zones and sprites out of
  `engine.Micropolis`.
- [x] Golden-master simulation tests (`EngineGoldenMasterTest`, `DeterministicSimulationTest`).
- [x] Headless simulation runner for playtesting and balancing analysis (`micropolisj.playtest`, #170; compact
  versioned protocol, #171).
- [x] The playtest reports crashes, broken invariants and anomalies as findings with stable fingerprints (#172).
- [x] The playtest takes pictures of the map and the panels without a display, and of every finding (#173).
- [x] Deterministic replays (seed + recorded player actions) for bug reports and tests (#174); so far for playtest
  sessions, not for games played in the window.
- [ ] AI playtesting as its own scheduled CI workflow that reports only replay-confirmed findings
  ([#293](https://github.com/dheid/micropolis/issues/293)), because nobody plays every build by hand.
- [ ] JMH benchmarks for simulation step and rendering.
- [x] Remove the shared static `DEFAULT_PRNG`; inject a seeded `Random` per engine instance.

**Accessibility, i18n and presentation**

- [ ] Desktop conventions (6.7): shortcuts for Save As, Settings and Quit.
- [ ] Bring the existing dialogs in line with the dialog layout rules (6.7, `docs/UI_GUIDELINES.md`), starting with
  the start dialog (worked example there).
- [ ] Full keyboard play (cursor-based building), screen-reader friendly labels for dialogs.
- [ ] Color-blind-friendly overlay palettes (today the overlays and demand bars rely on color).
- [x] UI scaling setting and automatic scale on Linux (`DisplayScaling`, #102).
- [ ] HiDPI-crisp rendering ([#57](https://github.com/dheid/micropolis/issues/57)).
- [ ] Overlay legends drawn as localized text instead of images (`legendmm.png`, `legendpm.png`).
- [x] Option to switch off the earthquake shake and the blinking unpowered-zone bolt.
- [ ] Rebindable keys.
- [ ] Message history, so that news ticker messages can be read again.
- [x] A test that verifies every locale translates every text (`BundleCompletenessTest`; keys that need no translation
  are listed there).
- [ ] More translations.

---

## 10. Agent workflow

1. **Understand before changing**: search (`grep`/`rg`, IDE) for usages, read the relevant
   code and existing tests, check `git log` for context. Do not read the whole repository
   without need.
2. **Plan small**: prefer a sequence of small, reviewable, green commits over one big change.
3. **Test first** (5.4): write the failing test, run it and see it fail for the right reason, then implement the
   minimum, then refactor.
4. **Implement** following sections 5–8.
5. **Verify** with `mvnd -B verify` (section 3); for GUI changes also start the game and exercise the
   affected feature. Report honestly what was and was not verified.
6. **Review your own diff** as a strict reviewer: correctness, edge cases (map borders, zero
   funds, empty city, max population), thread-safety, determinism, save compatibility,
   localization, performance, Clean Code (5.6).
7. **Run all checks before every commit**: `mvnd -B verify` must pass, merge commits and small fixes
   included, because `package` and single tests skip PMD, SpotBugs and the coverage gates, so CI turns red.
8. **Commit** with a [Conventional Commits](https://www.conventionalcommits.org) subject in
   imperative mood (≤ 72 chars, e.g. `feat: add atomic city saving`, `fix: keep tile alpha`),
   body explaining why. Releases and the changelog are generated from these (release-please); a
   breaking change is marked `feat!:` or a `BREAKING CHANGE:` footer. PR titles must follow the
   same format because PRs are squash-merged. **Allowed types (CI check `semantic-title`, list in
   `.github/workflows/pr-title.yml`): `feat`, `fix`, `perf`, `refactor`, `docs`, `test`, `build`, `ci`, `chore`,
   `revert`.** There is no `style:` – formatting-only changes are `chore: reformat code`. Check the PR title against
   this list when you open the PR; a wrong title turns the PR red. Never push, force-push, tag, release or delete
   branches without the maintainer's explicit approval.
9. **Open the pull request** against `main` – the default branch is `main`, never `master` (`origin` has no `master`;
   a tool or prompt that says `master` is wrong). Fill in the PR template.
10. **Update this file** if you learned something future agents need (section 11).

GitHub tooling: `gh pr edit` and `gh issue view` fail with a GraphQL "Projects (classic)" error on this repository –
use the REST API instead, e.g. `gh api -X PATCH repos/dheid/micropolis/pulls/<n> -f title="…"`.

Issues (every issue an agent opens or triages):

- Always set exactly one `priority: P0–P3` label **and** exactly one T-shirt size label
  `size: XXS|XS|S|M|L|XL|XXL` for the estimated effort – an issue without both is incomplete. The maintainer
  requires this so the milestones can be sorted and planned. If unsure, estimate and say so in the issue.
- Assign every issue to a milestone (there are no roadmap/tracking issues; milestones group the planned work).
- Add an `area: …` label where one fits and link related issues instead of duplicating them.
- Add `area: checks` to every issue that introduces an automatic check in the build, because the maintainer filters
  these issues by that label.
- Add `bug prevention` to every issue that prevents defects or finds them before players do (tests, invariant checks,
  replays, playtesting, stricter compiler, build or review rules), so this work can be planned and prioritized
  together.
- Add `original parity` to every issue about a feature or look of the original game that Micropolis still lacks, so
  that the remaining gap to the original can be listed at once.

Do not:

- change the save format, balancing constants or public behavior silently;
- disable, skip or weaken tests, Spotless, compiler checks or CI to make a build pass, or suppress, exclude or
  baseline a finding instead of fixing it (5.3b);
- add frameworks (DI containers, logging frameworks, mocking libraries) without approval;
- leave TODOs without an explanation; prefer filing them into section 9 or as an issue.

---

## 11. Maintaining this file

This file is owned by everyone who works on the project, including agents. **Agents must update
it on their own** when they:

- discover a non-obvious fact about the code, build or tooling that cost time to find;
- receive a correction or new requirement from the maintainer that applies beyond the current
  task (record it as a rule, with the reason);
- introduce a new convention, module, command, quality gate or data format;
- finish or add a roadmap item (section 9).

Rules for edits:

- Put the information where it belongs (the matching section); use section 12 only for
  learnings that do not fit elsewhere yet.
- Keep entries short, concrete and verifiable (name classes, commands, files). Each rule states
  its reason in one clause. State each rule once and refer to it by section number elsewhere.
- Remove or correct entries that have become wrong – stale guidance is worse than none.
- Never weaken a quality, security or compatibility rule without the maintainer's explicit
  consent; tightening is welcome.
- Keep section numbers stable, because code, other documents and `.coderabbit.yaml` refer to them.
- Include changes to this file in the same commit as the change that motivated them, or in a
  separate commit `docs: update AGENTS.md: <topic>`.

---

## 12. Learnings and known issues

Dated, short entries (`YYYY-MM-DD – finding – consequence`). Move them into the proper section
once they turn into a general rule; delete them once fixed.

- 2026-12-12 – On a Linux machine without installed fonts Java draws no text, so panel pictures of the playtest fail
  there – install a font (maintainer decision: no font dependency).

