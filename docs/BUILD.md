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
- The compiler is forked (`options.isFork`): the Error Prone plugin then gives it the `--add-exports` it needs itself,
  which `org.gradle.jvmargs` would repeat by hand and force on the whole Gradle daemon.
- Test fakes that other modules use live in `src/testFixtures` (plugin `java-test-fixtures`; foundation, client,
  subsystems, views); consumers write `testImplementation(testFixtures(project(":…")))`. PMD and Spotless cover the
  source set, JaCoCo counts only the production classes, and the convention plugin gives it Lombok.
- Spotless formats before every compile locally and only checks in CI (environment variable `CI`). Excluding
  `.claude/worktrees/**` from every glob keeps it from reformatting other checkouts and saved 13 s per build.
- The build cache is on locally (`org.gradle.caching`); the configuration cache too.
- The module `micropolis-android-check` (Android Gradle Plugin from the catalog, lint and D8 of the sources of foundation,
  gameplay and client, [ARCHITECTURE.md](ARCHITECTURE.md#android-check-with-d8)) is included only when an Android SDK is
  present (`ANDROID_HOME`, `ANDROID_SDK_ROOT` or `sdk.dir` in `local.properties`) and a task of the module is named on the
  command line, so that a build without an SDK works as before and `build` never configures the Android Gradle Plugin,
  whose deprecation warnings `--warning-mode=fail` rejects. It needs the platform `android-37.0` and build tools 37 (install
  them with `sdkmanager "platforms;android-37.0" "platforms;android-37.1" "build-tools;37.0.0"`); run
  `./gradlew :micropolis-android-check:lintRelease :micropolis-android-check:assembleRelease`. The CI job `Android check`
  does the same next to the other jobs. The Android Gradle Plugin 9.5 runs on JDK 25.
- The same SDK detection (`androidSdkPresent` in `settings.gradle.kts`) gives `micropolis-presentation-compose` an
  Android target and Android lint (warnings are errors, `NewApi` too, `minSdk` 35). It needs the platform `android-37.1`
  as well, because the Compose libraries ask for it. A build without SDK does not configure the Android Gradle Plugin;
  with an SDK even `build` does, and `--warning-mode=fail` may then reject its deprecation warnings. Run
  `./gradlew :micropolis-presentation-compose:compileAndroidMain :micropolis-presentation-compose:lintAndroidMain`;
  the CI job `Android check` does too.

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

## Measured so far

These numbers are from the Maven build; they explain how the modules are cut and why the tests run as they do.

- Splitting a module off costs time when its tests used to run in the forks of another: playtest (#533), painter (#534)
  and client (#537) each added 5–15 s to a full `verify`, because their tests compete for the CPU and the next module
  waits for them. Keep modules cut by topic, not by speed.
- Four forks halved the test time; 8 or 16 were slower, because the forks compete for the CPU and the longest class
  sets the lower bound. JUnit's parallel mode in one JVM broke GUI tests and slowed the engine tests down – keep
  `maxParallelForks` and split long test classes instead, but compare the sum and the maximum of the class times
  (`<module>/build/test-results`) before splitting one: on 2026-12-15 no class set the bound any more.
- `-XX:TieredStopAtLevel=1` made the build slower (Error Prone, PMD and Spotless profit from C2) – keep the default
  JIT.
- Incremental builds pay off only locally: every CI job starts from a fresh checkout, and what takes time there (tests
  about 60 s, SpotBugs about 17 s) is not incremental.
- PMD and SpotBugs run before the tests of their module, so a finding fails a build early: a deliberate PMD violation
  in the foundation failed after 13 s without running a test, and a whole analysis plus build took 2:05 min instead of
  1:09 plus 1:55 min.
- A pull request took 4½–5 min on Maven, because a module started only after the tests of the modules it needs.
  Cutting `micropolis-subsystems` loose from the client and running SpotBugs, PMD and the format check once in the job
  `Static analysis` next to the builds shortened the path.
- Rejected: `resolveMissingDependenciesFromClassPath=false` in `archunit.properties` made the architecture tests about
  a third faster, but ArchUnit then no longer knows the supertypes of JDK classes, so rules such as
  `areAssignableTo(InstantSource.class)` (`Clock`) would miss violations.

## Switch to Gradle (2026-12-16)

Checked on `main` (185791a4) in a fresh clone before the switch ([#727](https://github.com/dheid/micropolis/issues/727)):
tests per module (3047 in all), line coverage per module and aggregated (9925 of 10623 lines), the findings of PMD,
SpotBugs and Error Prone and `build.properties` were equal; the JAR differed only in directory entries, blank lines of
appended licenses and `META-INF/maven/**`, which Gradle does not write.

|       Build        | `mvnd -B verify` | `./gradlew build` |
|--------------------|------------------|-------------------|
| Cold               | 143, 120         | 123, 123          |
| Nothing changed    | 13, 13           | 0.6, 0.6          |
| Change in gameplay | 118, 117         | 98, 102           |

Wall clock in seconds on one idle developer machine (16 threads, warm daemons), two runs each. In CI one Gradle job for
everything would have made the pull request pipeline about 1.5 to 2.5 minutes slower than Maven's three jobs, so tests
and static analysis stay in separate jobs.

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
  from those of `main`.
- The repository has a 10 GB cache quota, and GitHub evicts the oldest caches when it is full. On 2026-12-17 it was full
  (9.9 GB): four Gradle homes per system of 0.7–0.9 GB each, plus 3.4 GB of `setup-java-Linux-x64-gradle-*` caches that
  `dependency-submission.yml` wrote on every push to `main` (`cache-provider: basic`). That workflow runs with
  `cache-disabled` now, so only `cache-warm.yml` writes caches. Check with `gh cache list -R dheid/micropolis` and
  `gh api repos/dheid/micropolis/actions/cache/usage`.
  `cache-warm.yml` deletes the older Gradle homes of `main` of its system after saving the new one, so one per system
  remains.
- What a job still downloads with full caches: the Gradle home, checkout and the actions. The JDK comes from the
  runner image (`Resolved Java 25 from tool-cache`), and `sdkmanager` in the Android check took 9 s (2026-12-17), too
  little to pay for a cache of its own.
- It stops the Gradle and Kotlin daemons before saving: on Windows they hold lock files that `tar` cannot read, and on
  Linux the Gradle daemon cleans the Gradle home up while it stops, so `tar` failed with "file changed as we read it".
- The build cache is off, except for `build-logic` in `build.yml` and `cache-warm.yml` (input `build-logic-cache`): its
  compilation took about 30 s per Linux job and 30–80 s per Windows job without any cache. The property
  `micropolis.cacheOnlyBuildLogic` keeps every task of the game out of the cache, so tests and analysis always run.
  Release and package workflows do not set the input. The action writes it to `GRADLE_USER_HOME`, which `setup-gradle`
  moves to `D:` on Windows; until 2026-12-17 it went to `~/.gradle`, so Windows cached every task of the game, the tests
  of two modules included.

### The Windows build

The Windows job is the critical path of a pull request: the runner has 4 slow cores, and the speed of the machine
varies by a factor of up to 2 between runs of the same commit, in every phase alike (three runs of one commit on
2026-12-17: configuration and `build-logic` 37–71 s, compilation 67–108 s, tests 130–273 s, job 295–496 s), so compare
several runs and the phases instead of single job times. A pull request that changes `build-logic` compiles it in every
run, because only `main` saves the Gradle home.

- The checks that read the compiled code or the sources give the same result on every system, so the Windows build
  leaves them to the Linux jobs: PMD, SpotBugs and the coverage gates by task exclusion, Error Prone and the ArchUnit
  tests (`*ArchitectureTest`, `PackageStructureTest`) by the property `micropolis.skipPlatformIndependentChecks`.
  Error Prone halved the compilation locally, and the 14 architecture test classes took 191 of 1016 s of test time.
  The simulation and determinism tests stay, because results must be the same on every system (AGENTS.md 6.1).
- Its tests run in two parts on two runners at the same time (job `windows-part` in `build.yml`, maintainer decision,
  2026-12-17): part 1 builds and tests foundation, testing, gameplay, subsystems, client and playtest, part 2 builds
  everything and tests the rest, so a new module lands in part 2. Part 2 compiles every module and its Swing tests
  (views, window) end last, so part 1 takes the headless ones: with foundation to client in part 1, part 1 took 100 s
  and part 2 235 s for Gradle. Both parts take their runner from `pick-runner.yml` like every other Windows job (the
  Windows VMs while one is online and idle, otherwise `windows-latest`); a job with a fixed `windows-latest` leaves the
  VMs unused. The job `Build (windows-latest)` only collects both results, so the required check
  keeps its name; it costs one more Windows runner per pull request. The job took 295–496 s before the split, 231–371 s
  on the first split and 206–317 s with the playtest in part 1 (three runs each, Maven: 290–299 s).
- Rejected: excluding the workspace and the Gradle home from the Defender scan, because real-time protection is
  already off on the runners (`Get-MpComputerStatus`, 2026-12-17).

## Own runner

The Linux build in `build.yml` runs on the maintainer's desktop machine while it is online and idle, and on
`ubuntu-latest` otherwise. The macOS build and the macOS package run on the maintainer's MacBook (Apple Silicon) as
long as it is online, even when it is busy: the job queues on it. Only when the MacBook is offline do they run on
`macos-latest`. The Windows build and the Windows package run on Windows virtual machines on the desktop machine while
one is online and idle, and on `windows-latest` otherwise. GitHub has no fallback for `self-hosted`, so the reusable
workflow `pick-runner.yml`, called by `build.yml` and `package.yml`, asks the API for an online runner with the labels
`micropolis` and `Linux`, `macOS` or `Windows` and passes the answer to `runs-on` of the job. The job summary of `Pick runner` lists the choice per system and the reason (no token, no runner online or idle), which shows at once why a job ran on GitHub.

The Linux runner takes one job at a time. The MacBook runs two slots (`run-all.sh`, one runner per slot, each in its own
folder), so two macOS jobs run at the same time; the Mac has 8 GB of memory, so more slots would start to swap during
Gradle builds. The packages in `package.yml` use the same labels, but only for pull requests and manual runs; release
builds always run on GitHub's runners, so does `publish-winget`, and so does `cache-warm.yml`, which fills the GitHub
cache for those runners (macOS included, for the days the MacBook is offline). The Linux pick requires the label `Linux`, so the Mac runner (labels `micropolis` and `macOS`)
never takes a Linux job.
The Java analysis of `codeql.yml` uses the same pick (idle Linux runner only): the build of the CodeQL analysis runs on the
desktop machine, the short analysis of the workflows never does, and macOS or Windows never do either. CodeQL gets its
own Gradle home in `RUNNER_TEMP`, because the build may pick the same machine at the same moment and two Gradle
processes in one volume time out on each other's lock; it downloads the dependencies each time.

The macOS runner is not a Docker container: it is a native runner in `~/micropolis-runner-macos`, started by the
LaunchAgent `de.daniel-heid.micropolis-runner` (`run-all.sh`), and each job is a fresh just-in-time registration. The
two slots share the Gradle home and the JDK tool cache; a first JDK install in both slots at once is not tested yet. Its Gradle home
(`GRADLE_USER_HOME`) and JDK tool cache (`RUNNER_TOOLSDIRECTORY`) are folders on the local disk, set in its `.env`, so
they survive the jobs. `setup-java-gradle` does not restore the GitHub cache on a self-hosted runner, so dependencies
come from the local Gradle home and the JDK from the local tool cache; only the first job downloads them.

- The query needs the secret `RUNNER_STATUS_TOKEN`: a fine-grained token for this repository with the permission
  Administration: read, because `GITHUB_TOKEN` cannot list runners. Without the secret (pull requests from forks,
  a missing or expired token) the job picks `ubuntu-latest`, so foreign code never reaches the machine.
- The runner is a Docker container that handles one job and is then replaced (`--ephemeral`), started by a user service
  on the machine; it sees none of the maintainer's files. Containers do not run inside it, so a job that needs Docker
  stays on GitHub's runners.
- Two named Docker volumes outlive the containers: `micropolis-gradle-home` (`~/.gradle` with dependencies and the
  wrapper distribution) and `micropolis-toolcache` (`RUNNER_TOOLSDIRECTORY`, where `setup-java` keeps the JDK). The
  composite action `setup-java-gradle` therefore skips the restore for `runner.environment == 'self-hosted'`, so the
  job downloads neither the GitHub cache nor the JDK. The build cache stays restricted as on GitHub's runners. The
  volumes are created by `docker run -v` and defined with the `Dockerfile` and `run-runner.sh` in `~/micropolis-runner`
  on the machine; the action rewrites its two lines in `gradle.properties` instead of appending them. Pull requests of
  this repository share the volume, so only trusted code may use the runner (the fork rule above); `docker volume rm
  micropolis-gradle-home` resets it if a build behaves inexplicably.
- The MacBook has no Docker: its runner is the plain runner program in `~/micropolis-runner-macos` on the machine,
  started by the LaunchAgent `de.daniel-heid.micropolis-runner`. `run-runner.sh` loops: it asks the GitHub CLI (`gh`,
  signed in as the maintainer) for a just-in-time registration, runs one job with `caffeinate -is` (the Mac stays awake
  on mains power, so a runner GitHub lists as online really is) and deletes `_work`. Without network the loop waits, the
  runner is offline and `pick-runner` takes `macos-latest`. `runner/.env` points `GRADLE_USER_HOME` and
  `RUNNER_TOOLSDIRECTORY` to `gradle-home` and `toolcache` beside it, so the dependencies, the wrapper and the JDK stay
  on the disk between jobs and are separate from the Gradle home of the maintainer; `rm -rf` of the two folders resets
  them. `launchctl bootout gui/$(id -u)/de.daniel-heid.micropolis-runner` stops the runner. Only the build uses it:
  release and package jobs always run on GitHub's runners, because releases are built only there (AGENTS.md, 8.1).
- The Windows runners are virtual machines (KVM/QEMU, Windows Server Evaluation with Desktop Experience), one runner
  each, because Windows does not run in a Docker container on Linux. They have the labels `micropolis` and `Windows`
  (set by the runner). There is one VM per slot (two by default), so two Windows jobs run at the same time. Every job
  starts its VM from a fresh overlay of one read-only base image, so nothing a job leaves behind survives it
  (`--ephemeral` runner). The base image holds Git for Windows (the `bash` of the steps), PowerShell 7, the GitHub CLI,
  the WiX Toolset for `jpackage` and the runner. Each slot has its own second virtual disk `D:` for `GRADLE_USER_HOME`
  and `RUNNER_TOOLSDIRECTORY`, which outlives the VM (two VMs cannot share an NTFS disk), so the jobs use only caches on
  the local disk. The guest clock and its time zone are UTC, otherwise the runner cannot create its session. The runner runs in the desktop session of an autologon user, because the smoke test of the package starts the game, which needs a desktop (a process started over SSH has none). The scripts
  (`run-windows-runners.sh`, `setup-slots.sh`) live in `~/vm-runner` on the machine, like the Docker setup of the Linux
  runner. Refresh the base image by booting an overlay, changing it and running `qemu-img commit`. The evaluation
  version of Windows runs out after 180 days, and a build that suddenly runs on `windows-latest` may mean that the VMs
  are off or expired.
- Only `build` uses the Linux runner: one runner serves one job at a time, so a second job on it (such as `analysis`)
  would wait for the first and make the pipeline slower.

## Settings that look removable but are not

Each is explained next to it in `build-logic`:

- `executionData(...)` of the JaCoCo tasks in `micropolis.kotlin-coverage` gets the `.exec` file, not the task: a
  `JacocoReport` given the task `jvmTest` reads its test result directory and fails with "Unable to read execution
  data file".
- `-Xshare:off` in the test JVM arguments (`micropolis.test-tasks`): Jazzer appends to the bootstrap class path, and with
  class data sharing the JVMs of `LoadFuzzTest` and `ForgedReportTest` print a VM warning that fails CI.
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
  replaces Maven's dependency convergence.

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

