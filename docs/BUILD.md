# Build notes

Background for the build rules in [AGENTS.md](../AGENTS.md) section 3: how the Gradle build is organized, how to
measure it, what was measured, and the settings that look removable but are not. The plan for what follows the build
(Kotlin, Compose, Android) is in [MIGRATION.md](MIGRATION.md).

## How the build is organized

- `settings.gradle.kts` lists the modules, allows repositories only there and requires JDK 25.
- `gradle/libs.versions.toml` holds the versions of all libraries and plugins; every module locks its class paths in a
  `gradle.lockfile` ([lock files](#gradle-lock-files)).
- `build-logic` holds one convention plugin per topic, each in its own file, so that changes to different topics do not
  collide. For the Java modules: `micropolis.java-module` (compiler, Error Prone, NullAway, dependency rules),
  `micropolis.testing` (test dependencies), `micropolis.coverage`, `micropolis.analysis` (PMD, SpotBugs) and
  `micropolis.player-jar` (shadow JAR, its tests, the SBOM). For `micropolis-presentation-compose`:
  `micropolis.kotlin-compose` (Kotlin Multiplatform, Compose, explicit API, warnings as errors, locks, the Android
  target and lint when an SDK is present) and `micropolis.kotlin-coverage` (the coverage gate on `jvmTest`). For both:
  `micropolis.test-tasks` (the `Test` tasks) and `micropolis.formatting` (Spotless). The Kotlin plugins apply none of
  the Java ones, because those apply the `java` plugin, which Kotlin Multiplatform rejects. Build files stay
  declarative; real build logic belongs in a tested Java class.
- `-Pmicropolis.fix` turns the compilation into a repair run: Error Prone patches the checks of `automaticFixes` in place and
  runs no other check, and `-Werror` is off, because a failed compilation writes no patch. `WildcardImport` is left out:
  its fix and that of `UnnecessarilyFullyQualified` lose an import when both hit one file.
- The compiler is forked (`options.isFork`): the Error Prone plugin then gives it the `--add-exports` it needs itself,
  which `org.gradle.jvmargs` would repeat by hand and force on the whole Gradle daemon.
- Test fakes that other modules use live in `src/testFixtures` (plugin `java-test-fixtures`; foundation, client,
  window); consumers write `testImplementation(testFixtures(project(":…")))`. PMD and Spotless cover the
  source set, JaCoCo counts only the production classes, and the convention plugin gives it Lombok.
- Spotless formats before every compile locally and only checks in CI (environment variable `CI`). Excluding
  `.claude/worktrees/**` from every glob keeps it from reformatting other checkouts and saved 13 s per build. `lineEndings` is fixed to LF: the default asks Git for the line ending of every file while Gradle
  stores the configuration cache, which made every source an input of it, so each edit configured the build anew (2026-12-22).
- The build cache is on locally (`org.gradle.caching`); the configuration cache too. Only `shadowJar` stays out of the
  build cache: the player JAR is large (85 MB then, about 500 MB with the music of 2026-12-24) and names the commit in its manifest, so every commit stored another copy that
  was hardly ever used again (115 copies, 9.8 of 11 GB, within two days on 2026-12-22), while packing it anew took 7–16 s at 85 MB.
- The module `micropolis-android-check` (Android Gradle Plugin from the catalog, lint and D8 of the sources of foundation,
  gameplay and client, [ARCHITECTURE.md](ARCHITECTURE.md#android-check-with-d8)) is included only when an Android SDK is
  present (`ANDROID_HOME`, `ANDROID_SDK_ROOT` or `sdk.dir` in `local.properties`) and a task of the module is named on the
  command line, so that a build without an SDK works as before and `build` never configures the Android Gradle Plugin,
  whose deprecation warnings `--warning-mode=fail` rejects. It needs the platform `android-37.0` and build tools 37 (install
  them with `sdkmanager "platforms;android-37.0" "platforms;android-37.1" "build-tools;37.0.0"`); run
  `./gradlew :micropolis-android-check:lintRelease :micropolis-android-check:assembleRelease`. The CI job `Android check`
  does the same next to the other jobs. The Android Gradle Plugin 9.5 runs on JDK 25.
- The same place (`androidRequested` in `settings.gradle.kts`) gives `micropolis-presentation-compose` an
  Android target and Android lint (warnings are errors, `NewApi` too, `minSdk` 35). It needs the platform `android-37.1`
  as well, because the Compose libraries ask for it. Only a build that names a task with `android` or
  `lint` in it (or an IDE import) configures the Android Gradle Plugin; `build` does not, even with an SDK, because it
  compiled all composables a second time and packed an Android library nobody used (since 2026-12-22). `build` and
  `check` do not lint either (maintainer decision 2026-12-22), because the three analyses took 163 s of task time in an
  uncached build. After changing a composable run
  `./gradlew :micropolis-presentation-compose:lintAndroidMain :micropolis-presentation-compose:lint`;
  the CI job `Android check` does too, together with `:micropolis-presentation-compose:lint` (the JVM code) and the
  tasks of `micropolis-android-check`, in one Gradle run so that the build is configured once.
- A build cache entry is found by its inputs, without the checkout path; the entries are in `~/.gradle/caches/build-cache-1`.

### The music and sounds modules

`micropolis-music` holds only the MP3 files (about 260 MB, most of the download of the game). Inside the client, each edit of a client class packed all
of them again into its JAR as soon as another module was tested, each edit of a text copied them again, and each new
piece made the test results of the client and all modules above it useless. So:

- Only `micropolis-distribution` depends on it (`runtimeOnly`). Do not add it to another module; a test that needs a file
  under `/music/` brings its own, as the client and the window module do. `ShadedJarMusicTest` checks that the player JAR has
  the music.
- The game started from the class path of the window module, for example by an IDE, therefore plays no music; with the class path of
  `micropolis-distribution` or from the player JAR it does.
- Its JAR is stored without compression, because MP3 files do not get smaller.
- It applies none of the conventions but `micropolis.formatting`, because it has no code.

`micropolis-sounds` holds the sound effects of the modern mode (`sounds/modern/`) for the same reasons and follows the same
rules: only distribution depends on it, a missing file is silent (or plays the classic sound of the same name), and a test
brings its own files, as the client does. `ShadedJarSoundsTest` checks that the player JAR has the folder, and
`ModernSoundsSourcesTest` that every file has its row in `SOURCES.md`. Unlike the music it is stored compressed, because
it holds WAV files.

### How to add a module

1. Add it to `include(…)` in `settings.gradle.kts`.
2. Give it a `build.gradle.kts` that applies the conventions `micropolis.java-module`, `micropolis.testing`,
   `micropolis.coverage`, `micropolis.analysis` and `micropolis.formatting` (`micropolis.player-jar` only for the
   module that builds the player JAR), sets its `coverageGate` and declares its dependencies: `api` for what its API
   exposes, `runtimeOnly` and `testImplementation` for the others, libraries from the version catalog.
3. Write the locks (`./gradlew allDependencies --write-locks`) and commit them.

## Measuring a build

`./gradlew build --profile` writes an HTML report with the time per task to `build/reports/profile/`; `--scan` needs a
Develocity account and is not used. Measure cold builds with `--no-build-cache` and `--rerun-tasks` (or a fresh clone),
and a change in between with a comment added to a class. Sort test times with `LC_ALL=C sort -n`, because a German
locale reads `17.86` as 1786.

To see where the tests of a module spend their time, record them with JFR through an init script outside of the
repository (`allprojects { tasks.withType<Test>().configureEach { jvmArgs("-XX:StartFlightRecording=settings=profile,filename=<folder>/") } }`,
`./gradlew -I <script> -p <module> test --rerun`) and count the samples by method. On 2026-12-22 that found one method of
the game, `CityMap.animate`, behind 48 % of the gameplay test time, which no build setting could have saved.

## Measured so far

Some of these numbers were measured before the switch to Gradle (2026-12-16); they explain how the modules are cut and
why the tests run as they do.

- Splitting a module off costs time when its tests used to run in the forks of another: playtest (#533), painter (#534)
  and client (#537) each added 5–15 s to a full build, because their tests compete for the CPU and the next module
  waits for them. Keep modules cut by topic, not by speed.
- Four forks halved the test time; 8 or 16 were slower, because the forks compete for the CPU and the longest class
  sets the lower bound. JUnit's parallel mode in one JVM broke GUI tests and slowed the engine tests down – keep
  `maxParallelForks` and split long test classes instead, but compare the sum and the maximum of the class times
  (`<module>/build/test-results`) before splitting one: on 2026-12-15 no class set the bound any more.
- A module whose tests share an expensive start runs them in one JVM (`maxParallelForks = 1` in its `build.gradle.kts`):
  the architecture tests of the distribution module read all classes of the game once per JVM (four times 7–11 s of class
  time on 2026-12-22, once 3 s afterwards), and the three painter classes each started Compose in a JVM of their own.
- C2 costs most of its CPU time in the short JVMs of a build, so `JvmArguments.kt` in `build-logic` sets the JIT per
  kind of JVM. The numbers are CPU seconds on the development machine with other builds running (2026-12-22), not build
  times of the reference machine:
  - javac with Error Prone and SpotBugs run without C2 (`WITHOUT_C2`). Main and test code of gameplay took 102 s in cold
    compilers and 53–64 s in warm ones, without C2 33 s and 20 s; SpotBugs took 51 s for gameplay, without C2 12 s. The
    time on the clock of one task stayed about the same, because C2 works in threads of its own, but they take the
    cores from the tasks and builds that run next to it.
  - Most test JVMs run without C2 too. The tests of gameplay and playtest simulate years in hot loops and check
    allocations that only C2 removes, so they keep it, but only for methods that run ten times as often as by default
    (`C2_FOR_HOT_CODE`): the test JVMs of gameplay took 54 instead of 104 s, those of playtest 29 instead of 58 s.
  - The Gradle daemon keeps the default, because Spotless and the configuration run in it again and again. Gradle has no
    setting for the JVM arguments of PMD, which would take 8 instead of 21 s for the main code of gameplay. The Kotlin
    daemon showed no difference.
- JaCoCo's agent rewrites every class it is not told to leave out. Until 2026-12-22 that included Compose, Kotlin, Guava
  and ArchUnit and took 45 % of the JFR samples of the foundation tests, 39 % in the painter, 24 % in the window and
  15 % in the client and compose module; `includes` now names only the packages of the game (`micropolis.test-tasks`).
- Garbage collection takes 2 % of the tests and less than 3 % of the compiler daemons, although Gradle gives those only
  512 MB, so neither another collector nor a larger heap is worth trying.
- Incremental builds pay off only locally: every CI job starts from a fresh checkout, and what takes time there (tests
  about 60 s, SpotBugs about 17 s) is not incremental.
- PMD and SpotBugs run before the tests of their module, so a finding fails a build early: a deliberate PMD violation
  in the foundation failed after 13 s without running a test, and a whole analysis plus build took 2:05 min instead of
  1:09 plus 1:55 min.
- Parallel sessions end each other's warm daemons: as soon as a second daemon with the same JVM arguments runs, Gradle
  stops the one used less recently after seconds of idling, whatever `org.gradle.daemon.idletimeout` says. That ended 375 of
  429 daemons within a week (2026-12-22); the first build of a daemon took 33 s in the median, a later one 10 s.
  Daemons with different JVM arguments leave each other alone, so in Claude Code every Bash command sources
  `.claude/scripts/own-gradle-daemon.sh` (`SessionStart` hook `own-gradle-daemon.sh`), which gives each checkout its own
  `-XX:HeapDumpPath`. Such a daemon takes 4–5 GB after some builds, so it pays off for a few sessions at a time; in your
  own terminal, source the script to use the same daemon.
- Tests and static analysis run in separate CI jobs: one job for everything made the pull request pipeline 1.5 to
  2.5 minutes slower.
- Rejected: `resolveMissingDependenciesFromClassPath=false` in `archunit.properties` made the architecture tests about
  a third faster, but ArchUnit then no longer knows the supertypes of JDK classes, so rules such as
  `areAssignableTo(InstantSource.class)` (`Clock`) would miss violations.

## Gradle CI caches

`.github/actions/setup-java-gradle` restores the Gradle home (dependencies, wrapper, compiled `build-logic`) with
`actions/cache`; `setup-gradle` runs with `cache-provider: external`.

- The key is the system and the hash of the build files (`*.gradle.kts`, lock files, version catalog, wrapper,
  `build-logic/src`). When it misses, `restore-keys` falls back to the newest Gradle home of `main`, so a pull request
  that changes the build downloads only what is new. The `basic` provider of `setup-gradle` restores only an exact key,
  so until 2026-12-17 every such pull request ran cold: 320–545 s for the Windows job instead of about 280–330 s
  ([#764](https://github.com/dheid/micropolis/issues/764)).
- `cache-warm.yml` is the only writer, on `main`, for Linux, Windows and macOS. It starts from an empty Gradle home, so the
  saved one holds only what the build needs and does not grow with every fallback. All jobs share one key per system,
  so the first one to finish would otherwise save it: the static analysis without the test dependencies, or CodeQL with
  even less. Pull requests that change the warm-up run it without saving, because their caches would only take space
  from those of `main`. On Linux it also runs the tasks of the job `Android check` after `build`, because `build` never
  includes `micropolis-android-check`, so the Gradle home lacked aapt2, the desugaring library and the other artifacts
  of the Android Gradle Plugin, which that job downloaded from Google's repository in every run.
- The repository has a 10 GB cache quota, and GitHub evicts the oldest caches when it is full. On 2026-12-17 it was full
  (9.9 GB): four Gradle homes per system of 0.7–0.9 GB each, plus 3.4 GB of `setup-java-Linux-x64-gradle-*` caches that
  `dependency-submission.yml` wrote on every push to `main` (`cache-provider: basic`). That workflow runs with
  `cache-disabled` now, so only `cache-warm.yml` writes caches; it restores the Gradle home of `cache-warm.yml` through
  `setup-java-gradle` instead, so the Kotlin plugins no longer come from Maven Central on every run (HTTP 429). Check with `gh cache list -R dheid/micropolis` and
  `gh api repos/dheid/micropolis/actions/cache/usage`.
- `cache-warm.yml` starts with an empty Gradle home, so it downloads everything from Maven Central, and a 429 there
  fails the job, saves no new Gradle home and leaves the pull requests with a stale one that downloads what is new
  (2026-12-19: three failed runs on `main`, then a pull request failed on `jna`). `setup-java-gradle` therefore writes
  `org.gradle.internal.repository.max.tentatives=8` and `initial.backoff=1000` into the Gradle home of every job, so
  that a download is tried for about two minutes (Gradle's default of three tries within three seconds did not outlast the
  limit). Until 2026-12-24 it set `max.retries`, a name Gradle 9.9.4 does not know and ignores without a warning, so
  every build gave up after three tries and 429 kept failing them; `cache-warm.yml` now checks that the installed Gradle
  knows the names. Check after a 429 that the newest run of
  `cache-warm.yml` on `main` succeeded: `gh run list -w cache-warm.yml -b main -L 3`.
  `cache-warm.yml` deletes the older Gradle homes of `main` of its system after saving the new one, so one per system
  remains. Until 2026-12-20 that failed on Windows, because `jq` ends its lines with CR LF there: seven Gradle homes
  (6.3 GB) were left and the quota was nearly full again.
- What a job still downloads with full caches: the Gradle home, checkout and the actions. The JDK comes from the
  runner image (`Resolved Java 25 from tool-cache`), and `sdkmanager` in the Android check
  (`.github/actions/install-android-platform`) took 9 s (2026-12-17), too little to pay for a cache of its own in the
  full cache quota.
- It stops the Gradle and Kotlin daemons before saving: on Windows they hold lock files that `tar` cannot read, and on
  Linux the Gradle daemon cleans the Gradle home up while it stops, so `tar` failed with "file changed as we read it".
- The build cache is off, except for `build-logic` in `build.yml`, `cache-warm.yml` and the CodeQL job `java-kotlin` (input `build-logic-cache`): its
  compilation took about 30 s per Linux job and 30–80 s per Windows job without any cache. The property
  `micropolis.cacheOnlyBuildLogic` keeps every task of the game out of the cache, so tests and analysis always run.
  Release and package workflows do not set the input.
- The game cache (input `game-cache`, maintainer decision 2026-12-18) is the exception for the Linux and Windows jobs of
  `build.yml`: when a job of `main` succeeds, it saves the build cache of the Gradle home under
  `gradle-game-cache-<job>-<system>-<commit>-<run>`; the same job of the next push and of every pull request restores
  the newest of them (`read`), so it reruns only the tasks whose inputs its change affects and takes
  the others `FROM-CACHE` (section 3 of AGENTS.md). A pull request can read the caches of `main` but never write one,
  so only a green build of `main` decides what is reused. Before, every pull request ran every task, about 6 minutes
  for the Linux build. Pushes to `main` reuse the outputs too (maintainer decision 2026-12-20, before they ran every task
  anew), so that `main` saves sooner: a pull request that starts while `main` still builds restores an entry from before
  the last merge, which happened to the Linux and Windows builds of 15 of 22 runs on 2026-12-20 and made a pull request that
  changed only a workflow run nearly all Linux tests. A change to something Gradle does not see as an input (fonts or
  other files of the runner image) shows up in the nightly run, which restores nothing (`fresh`). The entry grows with
  every push, and Gradle does not change the modification time of an entry it loads, so unused ones cannot be told
  apart; above 500 MiB the next push to `main` therefore starts empty (step `Limit the game cache`). The configuration
  cache is not saved, because none of 115 jobs reused it (2026-12-20): the parts of pull requests request other tasks,
  and for the same tasks an input of `build-logic` had changed. The job `Prune game caches` deletes the entries of older
  runs once the same job of the new run has saved one. A push to `main` does not cancel the run of the one before
  it (`cancel-in-progress` only for pull requests), because merges a few minutes apart otherwise keep the builds from
  saving: on 2026-12-20, 26 of the last 40 runs on `main` had been cancelled, and pull requests restored an entry from
  before a change of `build-logic`, which took 3 of 45 tasks from the cache. A push waits for the running build, and
  only the newest waiting one runs. Windows does the same (since 2026-12-18): a push to `main`
  runs one Windows part `all`, which builds everything and saves the entry `windows`, and both Windows parts of a
  pull request restore it; that costs one Windows run per merge, which nothing waits for. The parts must keep the same
  flags as that run, or the task keys differ and nothing is reused. Inputs that change with every commit defeat
  the cache, so they stay out of the task keys: the commit hash in `build.properties` is ignored for test class paths
  (`micropolis.test-tasks`), without which the tests of gameplay and of all modules above it never came from the cache
  (2026-12-20). Part 1 of the Linux build of a pull request and the Linux build of `main` run their build a second time
  as another commit and fail if a test runs again; `jarTest` does, because it checks the manifest that names the commit.
  Part 2 leaves its modules to `main`, because the second build took it 16–18 s (four runs, 2026-12-20). macOS uses the cache too (maintainer decision 2026-12-22): the MacBook keeps the build cache in its Gradle
  home between the jobs, which pull requests from forks never reach, and Gradle deletes entries unused for 7 days. On
  GitHub's macOS runner every task runs, because `main` does not build on macOS and so saves no entry; `cache-warm.yml`
  runs every task on macOS twice a week. The Linux
  build of a pull request also runs in two parts at the same time (job `linux-part`, collected by
  `Build (ubuntu-latest)`); only `main` writes the aggregated coverage report, which needs both parts. Part 2 builds and
  tests compose, painter and window, part 1 builds everything and tests the rest, so a new module lands in part 1. Until
  2026-12-22 it was cut like the Windows build, and part 2, which compiled every module, took 232–290 s and part 1
  118–144 s (four runs that took little from the cache). Now part 1 takes 188–225 s and part 2 168–180 s; with only
  compose in part 2 they took 178–256 s and 151–181 s (three runs each, without the game cache).
  The job `Quick check` of a pull request restores the entry of `Static analysis` and only checks the formatting and
  compiles (Error Prone, NullAway), so a mistake there fails within about a minute instead of after the tests; it is
  no required check, because `Static analysis` runs the same tasks again.
- Rejected: a merge queue, because the ruleset of `main` does not require branches to be up to date
  (`strict_required_status_checks_policy: false`), so it would only add a run of the checks before each merge. The action writes it to `GRADLE_USER_HOME`, which `setup-gradle`
  moves to `D:` on Windows; until 2026-12-17 it went to `~/.gradle`, so Windows cached every task of the game, the tests
  of two modules included.

### Abort on a failed check

When a job of `build.yml` or `codeql.yml` fails for a pull request, its job `Abort on red …` calls
`abort-pull-request.yml`, which cancels all runs still in progress for that commit, those of other workflows included
(maintainer decision, 2026-12-20; from 2026-12-18 only the quick check did so). The pull request cannot be merged
anyway, the runners are free again and the failed job is the one to read; its test reports are uploaded before the
abort. Consequences:

- The collectors `Build (ubuntu-latest)` and `Build (windows-latest)` run with `always()` and turn red in a cancelled
  run. With `!cancelled()` they would be skipped, which GitHub counts as passed, and auto-merge could merge a pull request
  whose Linux or Windows build failed last.
- The next push starts every check again. After a failure that was not caused by the change, rerun the failed jobs of
  each cancelled workflow (`gh run rerun <run> --failed`).
- A job that runs into its timeout counts as cancelled, not failed, and aborts nothing.
- Failures of the other workflows (`semantic-title`, `dependency-review`, `Package` …) abort nothing: a corrected title
  would not start the cancelled builds again, and the others run only for a few changes.
- The token of a pull request from a fork cannot cancel, so its runs go on.

### The Windows build

The Windows job is the critical path of a pull request: the runner has 4 slow cores, and the speed of the machine
varies by a factor of up to 2 between runs of the same commit, in every phase alike (three runs of one commit on
2026-12-17: configuration and `build-logic` 37–71 s, compilation 67–108 s, tests 130–273 s, job 295–496 s), so compare
several runs and the phases instead of single job times. A pull request that changes `build-logic` compiles it in every
run, because only `main` saves the Gradle home.

- The checks that read the compiled code or the sources give the same result on every system, so the Windows build
  leaves them to the Linux jobs: PMD, SpotBugs and the coverage gates by task exclusion, Error Prone and the ArchUnit
  tests (`*ArchitectureTest`, `PackageStructureTest`) by the property
  `micropolis.skipPlatformIndependentChecks`. Error Prone halved the compilation locally, the 14 architecture test
  classes took 191 of 1016 s of test time (2026-12-18). No build lints the compose module; the job `Android check` does.
  The simulation and determinism tests stay, because results must be the same on every system (AGENTS.md 6.1).
- Its tests run in two parts on two runners at the same time (job `windows-part` in `build.yml`, maintainer decision,
  2026-12-17): part 1 builds and tests foundation, testing, gameplay, client and playtest, part 2 builds
  everything and tests the rest, so a new module lands in part 2. Part 2 compiles every module and its tests that need
  Compose (compose, window) end last, so part 1 takes the headless ones: with foundation to client in part 1, part 1 took 100 s
  and part 2 235 s for Gradle. The job `Build (windows-latest)` only collects both results, so the required check
  keeps its name; it costs one more Windows runner per pull request. The job took 295–496 s before the split, 231–371 s
  on the first split and 206–317 s with the playtest in part 1 (three runs each).
- Rejected: only compose in part 2 and all other tests in part 1. Part 2 then took 237–277 s instead of 254–302 s, within
  the spread of the runners, and part 1 184–260 s instead of 135–160 s (four runs each, 2026-12-22), so a pull request
  waits about as long. Part 2 is bound by the compose module itself: about 110 s until its tests are compiled, one step
  after the other, then 90–110 s for `jvmTest`; the other modules mostly use cores that are idle meanwhile. Only
  splitting or speeding up `jvmTest` shortens it.
- Rejected: excluding the workspace and the Gradle home from the Defender scan, because real-time protection is
  already off on the runners (`Get-MpComputerStatus`, 2026-12-17).

## Own runner

Only the macOS build and the macOS package run on a machine of the maintainer: the MacBook (Apple Silicon), as long as
it is online, even when it is busy (the job queues on it); only when the MacBook is offline do they run on
`macos-latest`. Linux and Windows always run on GitHub's runners (`ubuntu-latest`, `windows-latest`); the Docker runners
on the desktop machine and the Windows virtual machines were removed on 2026-12-17 (maintainer decision). GitHub has no fallback for `self-hosted`, so the reusable workflow `pick-runner.yml`,
called by `build.yml` and `package.yml`, asks the API for an online runner with the labels `micropolis` and `macOS` and
passes the answer to `runs-on` of the job. The job summary of `Pick runner` lists the choice and the reason (no token,
no runner online), which shows at once why a job ran on GitHub.

The MacBook runs two slots (`run-all.sh`, one runner per slot, each in its own folder), so two macOS jobs run at the same
time; the Mac has 8 GB of memory, so more slots would start to swap during Gradle builds. The macOS package
of `package.yml` uses the same labels, for releases too (maintainer decision of 2026-12-24): GitHub has so few macOS runners
that it cancels a job after 15 minutes in the queue ("The job was not acquired by Runner of type hosted"), which stopped
4 of 7 attempts to build a release on 2026-12-23 and 24. All other jobs of a release and `cache-warm.yml`, which fills
the GitHub cache for GitHub's runners (macOS included, for the days the MacBook is offline), always run on GitHub's runners.

- The package job on the MacBook starts with an empty Gradle home in `RUNNER_TEMP`, so that no release file contains
  cached outputs of a pull request, nor a setting that a build in the other slot writes to the shared
  `gradle.properties`. It downloads all dependencies again for that. The JDK still comes from the shared tool cache.
- *Re-run failed jobs* keeps the choice of the first attempt, because `Pick runner` succeeded and does not run again. To
  move a waiting macOS job to the MacBook, cancel the run and re-run the job **Pick runner** by itself: GitHub then runs
  it and all jobs that need it again.
- The query needs the secret `RUNNER_STATUS_TOKEN`: a fine-grained token for this repository with the permission
  Administration: read, because `GITHUB_TOKEN` cannot list runners. Without the secret (pull requests from forks,
  a missing or expired token) the job picks `macos-latest`, so foreign code never reaches the machine.
- The MacBook has no Docker: its runner is the plain runner program in `~/micropolis-runner-macos` on the machine,
  started by the LaunchAgent `de.daniel-heid.micropolis-runner` (`run-all.sh`). Each job is a fresh just-in-time
  registration. `run-runner.sh` loops: it asks the GitHub CLI (`gh`, signed in as the maintainer) for the registration,
  runs one job with `caffeinate -is` (the Mac stays awake on mains power, so a runner GitHub lists as online really is)
  and deletes `_work`. Without network the loop waits, the runner is offline and `pick-runner` takes `macos-latest`.
- `runner/.env` points `GRADLE_USER_HOME` and `RUNNER_TOOLSDIRECTORY` to `gradle-home` and `toolcache` beside it, which
  the two slots share (a first JDK install in both slots at once is not tested yet), so the dependencies, the wrapper
  and the JDK stay on the disk between jobs and are separate from the Gradle home of the maintainer; `rm -rf` of the two
  folders resets them. `setup-java-gradle` does not restore the GitHub cache on a self-hosted runner, so dependencies
  come from the local Gradle home and the JDK from the local tool cache; only the first job downloads them.
  `launchctl bootout gui/$(id -u)/de.daniel-heid.micropolis-runner` stops the runner. The macOS build
  and the macOS package use it.

## Settings that look removable but are not

Each is explained next to it in `build-logic`:

- `executionData(...)` of the JaCoCo tasks in `micropolis.kotlin-coverage` gets the `.exec` file, not the task: a
  `JacocoReport` given the task `jvmTest` reads its test result directory and fails with "Unable to read execution
  data file".
- `-Xshare:off` (`WITHOUT_CLASS_DATA_SHARING`) for the tests of gameplay, client and playtest: Jazzer appends to the
  bootstrap class path, and with class data sharing the JVMs of `LoadFuzzTest` and `ForgedReportTest` print a VM warning
  that fails CI. A module that gets its first `FuzzTest` needs it too; the others start faster without it.
- `jazzer.hooks` is `false` unless `JAZZER_FUZZ` is set, because Jazzer's hooks only help while fuzzing: replaying the
  seeds they made the fuzz tests about four times slower and logged hundreds of lines. The sanitizers therefore only
  check while fuzzing, and a fuzzing run is never up to date or cached.
- `junit-platform-launcher` is pinned to the Jupiter version, because `jazzer-junit` asks for 1.9, which breaks test
  discovery with Jupiter 6.
- `slf4j.internal.verbosity=ERROR`, because ArchUnit logs through SLF4J without a provider.
- `filter.isFailOnNoMatchingTests = false`, so that `./gradlew test --tests SomeTest` finds the class in whichever
  module has it and does not fail in the others.
- `maxHeapSize = "2g"`: Gradle limits test JVMs to 512 MB, which the engine tests exceed.
- The heap dump path of a test JVM is passed as a `CommandLineArgumentProvider`, so that it is no part of the cache key.
- The test class paths force the versions declared in the build (`declaredVersions`), and `failOnVersionConflict`
  fails the build on any other version conflict.

## Gradle lock files

The OSV-Scanner cannot read `gradle/libs.versions.toml`, so every module locks its compile, runtime and test class paths
in `gradle.lockfile`. A version that differs from the lock fails the build. After changing a dependency, write the locks
again and commit them:

```bash
./gradlew allDependencies --write-locks
```

This command succeeds even if a class path cannot be resolved and then keeps its old lock, so search its output for
`FAILED`. A build that reports a lock constraint after that usually has a version conflict: add the library to
`declaredVersions` in `micropolis.java-module.gradle.kts`, so that the declared version wins over transitive ones. For the Compose libraries of the window module the catalog
bundle `compose-conflicts` does that (#806). A runtime that does not resolve is not reported by `allDependencies`;
list the conflicts of all class paths with `./gradlew -p <module> test --tests NoSuchTest 2>&1 | grep "Conflict found"`,
fix them, delete the lock file and write it again.

A dependency that depends on the system (the Compose Desktop runtime: Linux, macOS, Windows, x64 and arm64) is declared
for **every** system, because one lock file has to hold on all CI systems; a build that picks the runtime of the
current system fails on the others with "Did not resolve … which is part of the dependency lock state".

### Reading the log of a CI job

`gh run view --log-failed` waits until the whole run has ended. The log of a single job is available earlier:

```bash
gh api --allow-escape-sequences repos/dheid/micropolis/actions/jobs/<job id>/logs \
  | sed 's/\x1b\[[0-9;]*[A-Za-z]//g' | grep -E 'FAILED|What went wrong|Rule violated' -A3
```

Dependabot rewrites them itself. It does that on JDK 21 with an init script that uses deprecated API,
which is why `settings.gradle.kts` asks for JDK 25 only when no locks are written, and why `--warning-mode=fail` is an
argument of the CI job instead of a property in `gradle.properties`.

## Player JAR metadata

The `micropolis.player-jar` plugin (Shadow) writes what `gradle.properties` and git know into `META-INF/MANIFEST.MF` of
`build/libs/micropolis-<version>.jar`, so that players, packagers and scanners can tell what the JAR is (#527). Every
value is a Gradle property or comes from the repository; none is typed twice:

- `Implementation-*` and `Specification-*` (title, version, vendor, URL), `Bundle-Description`, `Bundle-DocURL`,
  `Bundle-License` (SPDX identifier), `SCM-Revision` (full commit hash), `SCM-Url`, `Build-Jdk-Spec` and `Build-Time`.
  `Build-Time` is the time of the commit, not of the build, so that the JAR stays reproducible. The commit is read
  with JGit, in a worktree too, so no `git` binary is needed; a source package without repository passes
  `-PscmRevision=<hash>` and `-PbuildTime=<time>`.
- `META-INF/licenses/micropolis/LICENSE` and `NOTICE` are the files of the repository root, next to the licenses of the
  libraries that `META-INF/LICENSE` and `META-INF/NOTICE` hold. `NOTICE` names the original source of the game.
- Without `mergeServiceFiles()` SLF4J would lose its backend and the game would log nothing, without any error.
- The CycloneDX BOM (`cyclonedxDirectBom`) stays out of the JAR: the release workflow creates it after the JAR exists,
  and a file that describes the JAR cannot come from the same build step without a second one.
- `ShadedJarManifestTest` and `ShadedJarLicenseTest` read the built JAR in the task `jarTest`, which runs after the
  JAR exists, and fail when an entry disappears; `test` leaves them out.

## ShellCheck for the packaging scripts

`.github/workflows/shellcheck.yml` runs ShellCheck over every `*.sh` file below `packaging/`, but only for pull
requests that change such a file, `.shellcheckrc` or the workflow itself (a `paths` filter is fine, because the check is
not required, unlike the ones in [SUPPLY_CHAIN.md](SUPPLY_CHAIN.md)). Any finding, warnings included, fails the job.
`.shellcheckrc` makes ShellCheck follow sourced files (`external-sources`, `source-path=SCRIPTDIR`), so a script that
uses variables of the script it is sourced from names it with `# shellcheck source=<file>` and a `source` line
instead of a suppression (AGENTS.md, 5.3b). Run it locally before changing a script:

```bash
find packaging -name '*.sh' -print0 | xargs -0 shellcheck
```

## Coverage reports and the coverage of main

A local `build` checks the coverage gates but writes no report (since 2026-12-22), because the reports read all classes
and execution data once more and took about 58 s of task time in an uncached build. Ask for them after a build; the tests
are up to date then, so it takes seconds:

```bash
./gradlew -p micropolis-gameplay jacocoTestReport          # <module>/build/reports/jacoco/test/ (XML, CSV, html/)
./gradlew :micropolis-distribution:testCodeCoverageReport  # all modules: micropolis-distribution/build/reports/jacoco/testCodeCoverageReport/
```

CI (environment variable `CI`) writes them in every build, those of the modules without the HTML pages.

To show that coverage did not decrease, compare with `main` instead of building it again: every push to `main` that needs a
build stores the `jacocoTestReport.csv` of each module as artifact `module-coverage` (30 days).

```bash
gh run download -R dheid/micropolis -n module-coverage -D build/main-coverage \
  "$(gh api 'repos/dheid/micropolis/actions/artifacts?name=module-coverage&per_page=1' --jq '.artifacts[0].workflow_run.id')"
awk -F, 'NR>1 {m+=$8; c+=$9} END {printf "%.2f %%\n", 100*c/(m+c)}' build/main-coverage/micropolis-gameplay/build/reports/jacoco/test/jacocoTestReport.csv
```

## Fonts of the tests

The game draws in the font of the system (maintainer decision: no font dependency), so the width of a text depends on
the machine. On Linux all test tasks therefore see only DejaVu Sans and DejaVu Sans Mono, through `FONTCONFIG_FILE` and
[`gradle/test-fonts.conf`](../gradle/test-fonts.conf): the fonts of the CI runners, so that a width or height test gives
the same result on a desktop as in CI. DejaVu is wider than most fonts of a desktop, so what fits in the tests fits
there too. The tests need these fonts installed (`fonts-dejavu-core` on Debian and Ubuntu, `ttf-dejavu` on Arch). They
have no Japanese, Chinese, Hindi or Bengali letters, so these texts are measured as boxes, as in CI. macOS and Windows
do not read the file and use their own fonts.

## Tests that hang

A test that never ends used to look like a slow build, once for 8 minutes until somebody asked. Two limits in
`micropolis.test-tasks` end it, both far above what the tests need, also while other sessions build (in a build of all modules on 2026-12-22 the
longest test took 29 s, `GuidedTripSearchesTest`, and the whole build 3 minutes):

- JUnit interrupts a test method after 5 minutes, and it fails with "timed out after 5 minutes". A test that needs longer on
  purpose, such as a probe over many simulated years, gets its own `@Timeout`.
- Gradle stops the whole test task after 10 minutes, because a test that computes in a loop ignores the interruption.
  Gradle lists the tests that ran at that moment as `SKIPPED`; `gradle.sh` prints them as `HUNG or skipped`.

Neither limit applies while fuzzing (`JAZZER_FUZZ`), the one of JUnit not in a debugger either.

## Static analysis

- The compiler runs `-Xlint:all` without the lints that contradict AGENTS.md, Error Prone with additional opt-in checks and
  NullAway (flags in `micropolis.java-module`). SpotBugs reports all confidence levels, main code only, into
  `<module>/build/reports/spotbugs/`; PMD checks all Java categories.
- CI runs SpotBugs, PMD and `spotlessCheck` once, in the Linux job `Static analysis` next to the builds, the coverage gates
  in the Linux build, and Error Prone and the architecture tests in all but the Windows build
  (`-Pmicropolis.skipPlatformIndependentChecks`).
- `spotbugs-baseline.xml` holds only justified suppressions. PMD has no baseline, because Gradle's PMD plugin knows none.
- `micropolis-distribution` has no code of its own, so its `spotbugsMain` is disabled.

