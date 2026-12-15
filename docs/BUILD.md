# Build notes

Background for the build rules in [AGENTS.md](../AGENTS.md) section 3: how to measure a build, what was measured, and
the settings that look removable but are not.

## Measuring a build

Run the build with `-Dorg.slf4j.simpleLogger.showDateTime=true -Dorg.slf4j.simpleLogger.dateTimeFormat=HH:mm:ss.SSS
-Dorg.slf4j.simpleLogger.showThreadName=true`; the time between two `--- plugin:goal @ module ---` lines of the same
thread is the duration of a plugin. Sort test times with `LC_ALL=C sort -n`, because a German locale reads `17.86` as
1786.

## Measured so far (2026-12-13)

- Splitting off `micropolis-presentation-playtest` (#533, 2026-12-14, 16 cores, `clean test-compile pmd:check spotbugs:check`
  then `verify`): analysis 33 s → 39 s, `verify` 63 s → 78 s. The playtest tests (about 16 s) used to run in the
  engine's forks next to its longest class; now they run after the engine, and gui waited for both, because the painter
  in gui needed the playtest.
- Moving the painter into `micropolis-presentation-painter` (#534, same machine and commands): analysis 39 s, `verify` 78 s →
  81 s. gui and playtest now build in parallel, but their tests compete for the CPU (playtest 16 s → 26 s, gui 28 s →
  36 s), and painter adds about 13 s after gui (the three whole-game architecture tests, the aggregated coverage report
  and the player JAR, which gui did before).
- Splitting off `micropolis-presentation-client` (#537, same machine and commands, main measured in a fresh worktree right before):
  analysis 54 s → 43 s (both cold, so mostly noise), `verify` 78 s → 90 s. The client tests (about 10 s, most of it
  `SampleCityTest`) ran in gui's forks before; now gui waits for them.
- Moving the player JAR and the whole-game checks into `micropolis-distribution` (#551) does not add work: the same
  tests, report and JAR run once, in a module behind both window and painter (not timed separately).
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

## Static analysis before the tests (2026-12-15)

PMD and SpotBugs are bound to `process-test-classes`, so one `verify` replaces `test-compile pmd:check spotbugs:check`
followed by `verify`: `clean verify` of all modules took 2:05 min instead of 1:09 min plus 1:55 min (16 cores, mvnd),
and a deliberate PMD violation in the foundation failed after 13 s without running a test.

## Pull request CI (2026-12-15)

A pull request took 4½–5 min; `verify` alone took 240–280 s on Linux and 210–250 s on Windows. The GitHub log showed
that the modules ran almost one after another despite `--threads=1C`, because Maven 3 starts a module only after the
tests of the modules it needs: foundation 21 s → gameplay 54 s → client 36 s → subsystems 33 s → views 31 s →
window 41 s → distribution 19 s made up about 235 s.

- `micropolis-subsystems` needed the client only for one test of the client's texts (now in the client module), so it
  waited for the client without reason; it now runs next to client and playtest.
- SpotBugs (about 73 s in all modules) and PMD (about 18 s) ran in every module on that path; CI runs them, with
  `spotless:check`, in the job `Static analysis` next to the builds.
- Rejected: `resolveMissingDependenciesFromClassPath=false` in `archunit.properties` made the architecture tests about
  a third faster, but ArchUnit then no longer knows the supertypes of JDK classes, so rules such as
  `areAssignableTo(InstantSource.class)` (`Clock`) would miss violations. Limiting only the resolution of annotation,
  generic and enclosing types saved nothing measurable.
- The largest remaining lever is Maven 4's concurrent builder, which starts a module once the classes it needs are
  compiled instead of after their tests.

## Maven Daemon

`mvnd` bundles its own Maven version (mvnd 1.0.6: Maven 3.9.16), while CI uses the wrapper's version from
`.mvn/wrapper/maven-wrapper.properties`, so plugin or Maven warnings and enforcer results can differ. mvnd does not read
a project's `.mvn/mvnd.properties`; daemon options of the project go into `.mvn/maven.config`, where plain Maven ignores
them.

## Settings that look removable but are not

Each is explained next to it in `pom.xml`:

- `-Xshare:off` in the Surefire `argLine`: Jazzer appends to the bootstrap class path, and with class data sharing
  the JVMs of `LoadFuzzTest` and `ForgedReportTest` print a VM warning that fails CI.
- Surefire sets `jazzer.hooks=false`, because Jazzer's hooks only help while fuzzing: replaying the seeds they made
  the fuzz tests about four times slower and logged hundreds of lines. The sanitizers therefore only check while
  fuzzing; the profile `fuzzing`, active when `JAZZER_FUZZ` is set, switches the hooks on.
- JaCoCo writes its agent to `jacocoArgLine`, and the Surefire `argLine` combines both, because Surefire's late
  `@{argLine}` reads only POM properties and a POM default for `argLine` would hide `-DargLine=…`.
- `junit-platform-launcher` is pinned to `junit.jupiter.version`, because `jazzer-junit` asks for 1.9, which breaks
  test discovery with Jupiter 6.
- Surefire sets `slf4j.internal.verbosity=ERROR`, because ArchUnit logs through SLF4J without a provider.

Spotless keeps its index of formatted files in `.cache/spotless` instead of `target/`, so that `clean` does not make it
check every file again. Excluding `.claude/worktrees/**` from every glob saved 13 s per build, and kept
`spotless:apply` from reformatting other checkouts.
