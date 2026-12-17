# Build notes

Background for the build rules in [AGENTS.md](../AGENTS.md) section 3: how to measure a build, what was measured, and
the settings that look removable but are not. It describes the Maven build, which stays the build of record until the
switch to Gradle; the plan, and which of these settings the Gradle build must carry over, are in
[MIGRATION.md](MIGRATION.md).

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
  (`CityDynamicsTest`, about 18 s then) set the lower bound. JUnit's parallel mode in one JVM broke GUI tests and
  slowed the engine tests down – keep `forkCount` and split long test classes instead. On 2026-12-15 no class set the
  bound any more: the engine's test classes took 82 s together (about 21 s on four forks) and the longest
  (`DeterministicSimulationTest`) 13 s, the client's 17 s against 6 s, so splitting a class would not shorten the
  build – compare sum and maximum (`target/surefire-reports`) before splitting one.
- `-XX:TieredStopAtLevel=1` made the build slower (Error Prone, PMD and Spotless profit from C2) – keep the default
  JIT.
- Gradle would save only 10–20 s of a cold `clean verify`, so speed alone was no reason to switch. The build moves to
  Gradle anyway (decision of 2026-12-16), because Compose Multiplatform and Android need it
  ([MIGRATION.md](MIGRATION.md)).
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
- The largest remaining lever was to start a module once the classes it needs are compiled instead of after their
  tests. Gradle does that by itself, so the Maven 4 concurrent builder is no longer pursued; the parity check of the
  Gradle build ([#727](https://github.com/dheid/micropolis/issues/727)) measures the gain.

## Build cache

The [Apache Maven Build Cache Extension](https://maven.apache.org/extensions/maven-build-cache-extension/)
(`.mvn/extensions.xml`, configuration in `.mvn/maven-build-cache-config.xml`) stores every successful module build in
`~/.m2/build-cache` under a hash of its inputs and restores it when the inputs come again. Measured on 2026-12-15 (16
cores, mvnd, `verify -pl micropolis-presentation-window -am`): 133 s without cache entries, 55 s after a change in the
window module only, 2 s without any change, and 6 s in a new worktree after another checkout had built the same code.

- Inputs: the module's sources and resources, its effective POM, the hashes of the reactor modules it uses, files that
  plugin settings name and the root files listed under `input/global` (`pmd-ruleset.xml`, the baselines,
  `lombok.config`, `.mvn/jvm.config`, `.mvn/maven.config`, `.mvn/test-logging.properties`). Left out: `.cache/`,
  because Spotless rewrites its index in every build, and the Markdown files of the root, which the views module's scan
  of the root (for `LICENSE`) would otherwise count.
- Shared by all checkouts: the parameters that hold the checkout path (PMD's rulesets and baseline, SpotBugs' filter,
  Spotless' index, the shade output) are left out of the key, the files they name are inputs instead, and Surefire
  names the logging configuration relative to the module. A new absolute path in a plugin setting splits the cache
  per checkout again: check with `grep -c worktrees ~/.m2/build-cache/v1.2/org.drjekyll/<module>/*/local/buildinfo.xml`.
- Restored besides the JAR: `target/site` and `target/jacoco.exec`, so that the aggregate coverage report stays
  complete in a checkout that did not run the tests itself.
- Not seen: the JDK and the Maven version, environment variables, and files a test reads without a plugin naming them;
  the commit hash in the engine's `build.properties` stays that of the cached build. After changing one of these, build
  with `-Dmaven.build.cache.skipCache=true`.
- A build that follows a failed one can restore `jacoco:prepare-agent` from the cache without its agent, so the tests
  run unmeasured and the gate reports 0 % of the lines covered (seen in `micropolis-foundation` after a failed
  compile). A coverage of exactly 0 is no real result: build again with `-Dmaven.build.cache.skipCache=true`.
- `~/.m2/build-cache` keeps the last three builds of each module and may be deleted at any time.
- `reconcile` keeps a build that skipped or narrowed a check (`-DskipTests`, `-Dpmd.skip`, `-Djacoco.skip` …) from
  standing in for a full one; `-Dtest` changes the effective POM (profile `targeted-test`) and gets its own key.
- `runAlways`: Spotless, because the root project's key does not cover the Markdown files it formats, and the shade
  plugin, because the player JAR goes to the root's `target/`, which a restore does not fill.
- CI sets `MAVEN_ARGS=-Dmaven.build.cache.enabled=false` (`.github/actions/setup-java-maven`): every job starts empty,
  and a release must not be assembled from cached modules.

## Maven Daemon

`mvnd` bundles its own Maven version (mvnd 1.0.6: Maven 3.9.16), while CI uses the wrapper's version from
`.mvn/wrapper/maven-wrapper.properties`, so plugin or Maven warnings and enforcer results can differ. mvnd does not read
a project's `.mvn/mvnd.properties`; daemon options of the project go into `.mvn/maven.config`, where plain Maven ignores
them.

## Gradle build in progress

The build is moving to Gradle ([MIGRATION.md](MIGRATION.md)). Maven stays the build of record until the switch; the
Gradle build does everything Maven does (`./gradlew build`, checked by the CI job `Gradle build (preview)`, which is not
required), see the parity check below.

- `settings.gradle.kts` lists the modules, allows repositories only there and requires JDK 25.
- `gradle/libs.versions.toml` holds the versions of the POMs; a version changed in one place is changed in the other.
- The compiler settings are in `micropolis.java-module`; where a module uses test classes of another, it depends on the
  `testArtifacts` configuration of that module.
- Error Prone and NullAway run with the `-Xep` flags of `pom.xml`; a flag changed in one place is changed in the other.
  The compiler is forked (`options.isFork`): the Error Prone plugin then gives it the `--add-exports` of
  `.mvn/jvm.config` itself, which `org.gradle.jvmargs` would repeat by hand and force on the whole Gradle daemon.
- `build-logic` holds one convention plugin per topic (`micropolis.java-module`, `testing`, `coverage`, `analysis`,
  `formatting`, `player-jar`), each in its own file, so that changes to different topics do not collide.

### How to add a module

1. Add it to `include(…)` in `settings.gradle.kts`.
2. Give it a `build.gradle.kts` that applies the conventions `micropolis.java-module`, `micropolis.testing`,
   `micropolis.coverage`, `micropolis.analysis` and `micropolis.formatting` (`micropolis.player-jar` only for the
   module that builds the player JAR) and declares its dependencies: `api` for those of compile scope in the POM,
   `runtimeOnly` and `testImplementation` for the others, libraries from the version catalog.
3. Keep build files declarative; build logic belongs in a tested Java class.

## Gradle against Maven (2026-12-16)

Checked on `main` (185791a4) before the switch ([#727](https://github.com/dheid/micropolis/issues/727)), in a fresh
clone, because Maven reads the commit of the main checkout in a worktree.

### Commands

```bash
mvnd -B verify cyclonedx:makeAggregateBom dependency:list -DoutputFile=target/deps.txt -Dmaven.build.cache.skipCache=true
./gradlew build cyclonedxDirectBom --no-build-cache
./gradlew :<module>:dependencies --configuration runtimeClasspath # and testRuntimeClasspath
```

Then compare per module: `target/deps.txt` (scopes compile and runtime, for tests also test and provided, without the
own modules) with the dependency tree; the number of `<testcase` elements in `target/surefire-reports` and
`build/test-results`; the last `LINE` counter of each `jacoco.xml`; `jar tf`, the manifest, the entry checksums
(`unzip -v`) and `build.properties` of both JARs; the components of both `*.cdx.json`. For the findings, add in turn
`var` to a test (PMD), `new Random().nextInt()` (SpotBugs) and `text.toUpperCase()` (Error Prone) to the foundation
and run both builds.

### Results

Tests per module (3047 in all), line coverage per module and aggregated (9925 of 10623 lines), the three findings and
`build.properties` are equal. The remaining differences are intended or harmless:

- **Dependencies**: all libraries have the same versions. Gradle also lists the platforms `junit-bom` and `jackson-bom`,
  which have no code. It has `jspecify` on the run-time class path, as Guava asks for it; the player JAR leaves it out.
  `lombok` and `apiguardian-api` are compile-only and therefore missing on the test run-time class path.
- **JAR**: besides `META-INF/maven/**`, which Gradle does not write, it has the directory entries `META-INF/licenses/`
  and `META-INF/licenses/micropolis/`. The appended licenses and the service files differ in blank and final lines,
  the manifest only in `Created-By`.
- **SBOM**: Maven lists `micropolis-distribution` as a component, which is the root component in Gradle; Gradle lists
  `jackson-bom`.
- **Findings**: Gradle writes SpotBugs findings only to `build/reports/spotbugs/`, not to the console.

### Times

Wall clock in seconds on one idle developer machine (16 threads, warm daemons); cold: outputs deleted and no build
cache; change: a comment added to a class of `micropolis-gameplay`. Two runs each.

|       Build        | `mvnd -B verify` | `./gradlew build` |
|--------------------|------------------|-------------------|
| Cold               | 143, 120         | 123, 123          |
| Nothing changed    | 13, 13           | 0.6, 0.6          |
| Change in gameplay | 118, 117         | 98, 102           |

CI, seconds per job in four pull requests (#746 to #749): Maven `Build (ubuntu-latest)` 188–222, `Build
(windows-latest)` 233–299 and `Static analysis` 101–155, which run next to each other; `Gradle build (preview)` 382–452
in one job, 439 of it in `./gradlew build` without build cache. **One Gradle job for everything would make the pull
request pipeline about 1.5 to 2.5 minutes slower.** The switch ([#728](https://github.com/dheid/micropolis/issues/728))
therefore keeps tests and static analysis in separate jobs, as Maven does, and measures them; Gradle on Windows has not
run yet.

## Gradle CI caches

`.github/actions/setup-java-gradle` keeps the Gradle home (dependencies, wrapper) between jobs.

- `cache-warm.yml` is the only writer on `main`, for Linux and Windows. All jobs share one key per system, so the
  first one to finish would otherwise save it: the static analysis without the test dependencies, or CodeQL with even
  less. A change to the build changes the key, and such a pull request runs cold.
- It stops the daemon before the cache is saved. On Windows the daemon holds lock files that `tar` cannot read, and
  until 2026-12-16 no Windows cache was ever saved this way.
- The build cache is off, except for `build-logic` in `build.yml` and `cache-warm.yml` (input `build-logic-cache`): its
  compilation took about 30 s per Linux job and 2 min per Windows job without any cache. The property
  `micropolis.cacheOnlyBuildLogic` keeps every task of the game out of the cache, so tests and analysis always run.
  Release and package workflows do not set the input.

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

## Gradle lock files

The OSV-Scanner cannot read `gradle/libs.versions.toml`, so every module locks its compile, runtime and test class paths
in `gradle.lockfile`. A version that differs from the lock fails the build. After changing a dependency, write the locks
again and commit them:

```bash
./gradlew allDependencies --write-locks
```

This command succeeds even if a class path cannot be resolved and then keeps its old lock, so search its output for
`FAILED`. A build that reports a lock constraint after that usually has a version conflict: add the library to
`declaredVersions` in `micropolis.java-module.gradle.kts`, so that the declared version wins over transitive ones.

Dependabot rewrites them itself (from #729 on). It does that on JDK 21 with an init script that uses deprecated API,
which is why `settings.gradle.kts` asks for JDK 25 only when no locks are written, and why `--warning-mode=fail` is an
argument of the CI job instead of a property in `gradle.properties`.

## Player JAR metadata

The shade plugin in `micropolis-distribution/pom.xml` writes what the POM and git know into `META-INF/MANIFEST.MF` of
`target/micropolis-<version>.jar`, so that players, packagers and scanners can tell what the JAR is (#527). Every value
is a POM property or comes from `git-commit-id-maven-plugin`; none is typed twice:

- `Implementation-*` and `Specification-*` (title, version, vendor, URL), `Bundle-Description`, `Bundle-DocURL`,
  `Bundle-License` (SPDX identifier in the root property `project.license.spdx`), `SCM-Revision` (full commit hash),
  `SCM-Url`, `Build-Jdk-Spec` and `Build-Time`. `Build-Time` is the time of the commit, not of the build, so that the
  JAR stays reproducible. The values of the root POM are read as `project.parent.*`, because the module's own
  `url`, `description` and `scm.url` get a suffix with its name.
- `META-INF/licenses/micropolis/LICENSE` and `NOTICE` are the files of the repository root, next to the licenses of the
  libraries that `META-INF/LICENSE` and `META-INF/NOTICE` hold. `NOTICE` names the original source of the game.
- The Maven metadata of the own modules (`META-INF/maven/org.drjekyll/<module>/`) stays in the JAR; the libraries bring
  their own.
- The CycloneDX BOM stays out of the JAR: the release workflow creates it after the JAR exists, and a file that
  describes the JAR cannot come from the same build step without a second one.
- `ShadedJarManifestTest` and `ShadedJarLicenseTest` read the built JAR in the `verify` phase (a second Surefire
  execution, because the JAR exists only after `package`) and fail when an entry disappears. `-Dtest=…` runs them only
  after `package`.
- The Gradle build (`micropolis.player-jar`, [MIGRATION.md](MIGRATION.md)) writes the same entries with the Shadow
  plugin and reads the commit with JGit, in a worktree too; a source package without repository passes
  `-PscmRevision=<hash>` and `-PbuildTime=<time>`. Gradle writes no `META-INF/maven/` entries, which is accepted.
- `git-commit-id` reads the repository of the main checkout in a worktree, so `SCM-Revision` and the `build=` entry of
  `build.properties` can show the commit of the main checkout there.

