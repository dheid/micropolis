# 🤝 Contributing to Micropolis

Welcome, Mayor! Whether you fix a typo, translate a menu or rebuild the traffic simulation – thank you.
This page is the whole manual. Players: you want the [README](README.md) or the
[reference of the game](docs/PLAYING.md) instead.

> **Short version:** [open or pick an issue](#1-start-with-an-issue) → [branch](#3-work-on-it) → code + tests →
> build, test and check it → [pull request](#4-open-a-pull-request) with a Conventional-Commits title → review → squash merge.

## 1. Start with an issue

- **Found a bug or have an idea?** [Create an issue](https://github.com/dheid/micropolis/issues/new/choose) – the forms
  guide you. Search first; duplicates only slow everyone down. Players use the bug report or the feature request;
  contributors who know which code has to change use the task form, which asks for steps, acceptance criteria and the
  checking command, so that anyone – a newcomer or a small AI model with low effort – can finish it without asking
  back.
- **Have a question, or an idea you want to talk about first?** Use the
  [discussions](https://github.com/dheid/micropolis/discussions); issues are for work that can be done.
- **Want to code something?** Take an existing issue. The [milestones](https://github.com/dheid/micropolis/milestones) group all
  planned work. Every open issue belongs to a milestone and carries labels:
  `priority: P0–P3` (P0 = users are blocked), `size: XXS–XXL` (T-shirt size of the effort) and `area: …`. Maintainers set them during triage (rules below).
  Beginners: filter for [`good first issue`](https://github.com/dheid/micropolis/labels/good%20first%20issue).
- **New issues are assigned to the maintainer automatically** (`assign-issues.yml`). That is triage, not a claim: the
  assignee does not mean the work is taken.
- **Say hello before you start** (a comment on the issue is enough), so two people don't build the same thing.
  Larger changes (size L and up) or anything that changes gameplay: agree on the approach in the issue first –
  it saves you a rejected PR.
- **Write in English.** Issues, pull requests, comments, commit messages, code, code comments, release notes and
  documentation are all in English, so every contributor can follow. Only the translation files under
  `micropolis-presentation-client/src/main/resources/strings` contain other languages.
- **Small fix?** A pull request without an issue is fine for typos, docs and obvious one-liners.

Rules for every issue a maintainer or an agent opens or triages:

- Always set exactly one `priority: P0–P3` label **and** exactly one T-shirt size label
  `size: XXS|XS|S|M|L|XL|XXL` for the estimated effort – an issue without both is incomplete. The maintainer
  requires this so the milestones can be sorted and planned. If unsure, estimate and say so in the issue.
- Always set exactly one `model:` and one `effort:` label with the recommended Claude model and effort level, as
  listed in [AGENTS.md section 10](AGENTS.md#10-agent-workflow).
- Assign every issue to a milestone (there are no roadmap/tracking issues; milestones group the planned work).
- Add an `area: …` label where one fits and link related issues instead of duplicating them.
- Add `area: checks` to every issue that introduces an automatic check in the build, because the maintainer filters
  these issues by that label.
- Add `bug prevention` to every issue that prevents defects or finds them before players do (tests, invariant checks,
  replays, playtesting, stricter compiler, build or review rules), so this work can be planned and prioritized
  together.
- Add `original parity` to every issue about a feature or look of the original game that Micropolis still lacks, so
  that the remaining gap to the original can be listed at once.

## 2. Set up your machine

You need:

|  Tool   |     Version     |                                                 Notes                                                 |
|---------|-----------------|-------------------------------------------------------------------------------------------------------|
| JDK     | **25 or newer** | e.g. [Temurin](https://adoptium.net/). The build refuses older versions.                              |
| Git     | any recent      |                                                                                                       |
| IDE     | any             | IntelliJ IDEA / Eclipse / VS Code: open the folder as a Gradle project.                               |
| Display | –               | Only to *play*. Build and tests run headless.                                                         |
| Fonts   | DejaVu          | Linux only: the tests draw in it ([why](docs/BUILD.md#fonts-of-the-tests)), e.g. `fonts-dejavu-core`. |

Nothing else needs installing: the Gradle wrapper `./gradlew` downloads Gradle itself, and Gradle uses the JDK on your
`PATH` or in `JAVA_HOME` (it downloads none, so make that the JDK 25). The first build downloads the dependencies.

```bash
git clone https://github.com/dheid/micropolis.git      # or your fork
cd micropolis
./gradlew build                        # format, build, test, all checks (a few minutes the first time)
java -jar build/libs/micropolis-*.jar  # play what you built
.githooks/install.sh                   # optional: check formatting and compile before each push
```

The pre-push hook (`.githooks/pre-push`) stops a push while `spotlessCheck` fails or the code does not compile
without findings, which CI would report only after a minute or more; with a warm daemon it takes a few seconds. It
serves all worktrees of the clone and leaves other local hooks and `core.hooksPath` alone; `git push --no-verify`
skips it once.

### Working offline

While online, and again after pulling `main`, run:

```bash
tools/prepare-offline.sh
```

It builds (which downloads Gradle, the dependencies and the analysis tools), installs the website packages and, with a
signed-in GitHub CLI, saves the open issues to `build/offline/issues.json` and the coverage of `main` to
`build/main-coverage`. Afterwards `./gradlew` and the game work without network and need no `--offline`. The website
reads the latest release from GitHub, so build it with the made-up one:
`MICROPOLIS_RELEASE_JSON=tests/fixtures/release.json npm run build`. The Android check is not covered; it needs an
Android SDK.

Useful commands:

|                                 Command                                 |                                                                                                                                                                                                                                           What it does                                                                                                                                                                                                                                            |
|-------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `./gradlew build`                                                       | The full check of all modules – what CI runs; for changes to a build file, the build or what another module uses                                                                                                                                                                                                                                                                                                                                                                                  |
| `./gradlew -p micropolis-gameplay build`                                | One module with all its checks; the modules it needs are built automatically                                                                                                                                                                                                                                                                                                                                                                                                                      |
| `./gradlew -p micropolis-gameplay pmdMain pmdTest spotbugsMain`         | PMD and SpotBugs of one module in seconds, without tests                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| `./gradlew test --tests ToolsTest`                                      | One test class (`ToolsTest.method` for a single test)                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| `./gradlew spotlessCheck`                                               | Is everything formatted? (`spotlessApply` fixes it)                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| `packaging/package.sh`                                                  | Build the native installer for your OS (needs `jpackage`, i.e. the JDK)                                                                                                                                                                                                                                                                                                                                                                                                                           |
| `packaging/package.sh appimage`                                         | Build the AppImage and its `.zsync` file (Linux, needs `zsyncmake`; downloads the pinned `appimagetool`)                                                                                                                                                                                                                                                                                                                                                                                          |
| `packaging/check-metadata.sh`                                           | Check publisher, license, homepage, translations and AppStream data of the Linux packages (needs `appstreamcli`)                                                                                                                                                                                                                                                                                                                                                                                  |
| `packaging/smoke-test.sh`                                               | Install that installer, check the game starts and, on Linux, that it installs from an APT repository and replaces the old package, nothing stays running, no auto-start entry exists and uninstalling is clean, on Windows also that it uninstalls again (CI runs it; Linux needs `xvfb`, `xdotool` and `sudo`); `packaging/smoke-test.sh --staged-snap` starts the staged snap content of `package.sh snap` in a private `/tmp` (needs `bwrap`) and shows window problems of the snap in seconds |
| `packaging/check-msi-upgrade.ps1 -OldMsi … -NewMsi … -NewVersion x.y.z` | Check that the new MSI upgrades the old one silently and uninstalls cleanly (CI runs it). To try it without CI, run it in Windows Sandbox with both MSIs and the script in a mapped folder, never on a PC with the game installed                                                                                                                                                                                                                                                                 |
| `packaging/apt-repository.sh`                                           | Build a signed APT repository from deb packages (needs `apt-ftparchive` and `gpg`; the website workflow publishes it)                                                                                                                                                                                                                                                                                                                                                                             |
| `packaging/apt-releases.sh`                                             | Choose the releases whose deb packages fit the APT repository (reads `<tag> <bytes>` lines, newest first)                                                                                                                                                                                                                                                                                                                                                                                         |
| `packaging/check-site-size.sh <directory>`                              | Fail if the finished website is above the 1 GB of GitHub Pages                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| `packaging/package.sh snap`, then `snapcraft pack`                      | Build the snap of `snap/snapcraft.yaml` from the app image (needs snapcraft and LXD; CI uses `snapcore/action-build`); `packaging/smoke-test.sh <file.snap>` checks, installs and starts it                                                                                                                                                                                                                                                                                                       |

Good to know (details and the reasons behind them: [AGENTS.md section 3](AGENTS.md#3-commands)):

- **Every build reformats your code** (Spotless: Google Java Style, 100 columns, also the Kotlin build scripts and Markdown; CI only checks).
  Don't fight it. If it touches files you did not change on purpose, revert those hunks – keep diffs focused.
- **No command is mandatory**, but before a commit everything your change can affect must be built, tested and
  checked – pick the commands that cover it ([AGENTS.md section 3](AGENTS.md#3-commands), "Choosing the checks"). A change
  of only Python scripts needs the [Python checks](docs/PYTHON.md) and no Gradle build, one of only `score-server/` its
  [own tests](score-server/README.md#test-it).
- **Static analysis and warnings fail the build**: Error Prone with NullAway inside `javac`, SpotBugs and PMD in
  every `build` before the tests (a plain `test` skips them), compiler warnings everywhere. Fix new findings; suppressing one is
  a last resort ([AGENTS.md section 5.3b](AGENTS.md#53b-suppressions-are-the-very-last-resort)), and baselines never grow.
- Builds need no `clean` ([AGENTS.md section 3](AGENTS.md#3-commands)).
- Builds run in parallel, and the tests of a module in four JVMs. Gradle keeps a warm daemon between builds, so a
  single test runs in about a second, and its build cache skips every task whose inputs did not change: `UP-TO-DATE`
  and `FROM-CACHE` are real results, and `--rerun` forces a task ([AGENTS.md section 3](AGENTS.md#3-commands)).
  `./gradlew --stop` ends the daemons, and with them any build that is still running.
- The code uses [Lombok](https://projectlombok.org): an IDE needs Lombok support with annotation processing enabled
  (bundled with IntelliJ IDEA; Eclipse and VS Code need the Lombok plugin).
- Kotlin (`micropolis-presentation-compose`): IntelliJ IDEA with its bundled Kotlin plugin; Android Studio for the Android
  target. Both open the folder as a Gradle project, like the Java modules.
- Coverage report: `./gradlew :micropolis-distribution:testCodeCoverageReport` writes
  `micropolis-distribution/build/reports/jacoco/testCodeCoverageReport/html/index.html`, and `jacocoTestReport` the one of
  a module, which has its own gate, to `<module>/build/reports/jacoco/test/`; `build` only checks the gates.
- Modules: `micropolis-foundation` (tile data, geometry and the contracts the simulation and drawing share),
  `micropolis-gameplay` (the simulation, no UI), `micropolis-presentation-client` (the presentation without a UI toolkit),
  `micropolis-music` (the music files, no code), `micropolis-sounds` (the sound files of the modern mode, no code),
  `micropolis-presentation-playtest` (the headless playtest session),
  `micropolis-presentation-window` (the Java code of the desktop front end), `micropolis-presentation-compose` (its Kotlin and Compose part),
  `micropolis-presentation-painter` (the pictures of the playtest), `micropolis-distribution` (the player JAR and the
  checks of the whole game) and `micropolis-testing` (shared test tools); see
  [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md#modules). The runnable JAR with all of them is written to `build/libs/` in the repository root.

## 3. Work on it

1. **Branch** off `main`: `<type>/<issue>-<short-name>`, e.g. `fix/18-tile-transparency`.
2. **Code.** The architecture in one line: `micropolisj.gameplay` is the pure simulation and **must never** import
   `micropolisj.subsystem`, `micropolisj.presentation`, `java.awt`, `javax.swing` or another UI toolkit; the front end (Compose Multiplatform) lives in
   `micropolisj.subsystem` and `micropolisj.presentation` and listens to the engine. [ArchUnit](https://www.archunit.org) tests check this and the other
   structural rules in every build. All rules on architecture, style, tests, performance, save files, UI and game
   design are in **[AGENTS.md](AGENTS.md)** – the project's rulebook, not just for AI agents. Please read at least
   sections 4 (Definition of Done) and 5 (code quality).
3. **Test** – see below.
4. **Commit** small and often, with [Conventional Commits](https://www.conventionalcommits.org):

   |                           Prefix                            |        Use for         |    Release effect     |
   |-------------------------------------------------------------|------------------------|-----------------------|
   | `fix:`                                                      | bug fixes              | patch (2.0.0 → 2.0.1) |
   | `feat:`                                                     | new features           | minor (2.0.0 → 2.1.0) |
   | `feat!:` / `BREAKING CHANGE:` footer                        | incompatible changes   | major                 |
   | `docs:` `test:` `refactor:` `perf:` `build:` `ci:` `chore:` | everything else        | none by itself        |
   | `revert:`                                                   | undo an earlier change | none by itself        |

   These are the **only** allowed types – there is no `style:`. Formatting-only changes are `chore: reformat code`.
   Cleanups you make on the way (Boy Scout Rule: leave everything a little cleaner than you found it) go into a commit
   of their own.

### Playtesting without a window

[`docs/PLAYTESTING.md`](docs/PLAYTESTING.md) describes a headless session that plays the game from text commands, to reproduce findings (with pictures of them) or
to try a change over many game years. Its scenarios (`--scenario NAME`) give a playtest a goal, and AI agents follow
[`docs/PLAYTEST_AGENT.md`](docs/PLAYTEST_AGENT.md).

### Code style, UI and game design

Reviewers check the rules of [AGENTS.md](AGENTS.md); the ones newcomers trip over most: no `var`, encapsulated state and
cohesive packages (no `@VisibleForTesting` – split the class instead), a library instead of own
code for solved problems ([section 5.7](AGENTS.md#57-reuse-before-writing), earlier decisions in
[docs/LIBRARIES.md](docs/LIBRARIES.md)) and one assertion per test. Changing anything players see or operate? Follow
[AGENTS.md section 6.3](AGENTS.md#63-gui-and-player-experience) and the [rules in
docs/UI_GUIDELINES.md](docs/UI_GUIDELINES.md#rules) (background and a worked example there too) and say in the PR how
you checked it. Changing how the game plays, looks or sounds? Follow the
[rules in docs/GAME_DESIGN.md](docs/GAME_DESIGN.md#rules).

**Tool icons.** The unselected tool icons without the checkerboard (`ic*flat.png`, key `tool.<TOOL>.flat_icon`) are
generated from the existing icon pairs, never edited by hand: after adding a tool icon, run
`uv run python tools/flatten_tool_icons.py` ([docs/PYTHON.md](docs/PYTHON.md)); `--check` reports
icons whose pixels differ from the script's output. `FlatToolIconsTest` checks the committed icons. The tool palette (`ToolPalettePanel`) shows them as the unselected icons; the originals stay for the selected ones.

### Writing tests

**We work test-driven** ([AGENTS.md section 5.4](AGENTS.md#54-tests)): every feature and bug fix starts with a test
that fails for the right reason, then the least code that makes it pass, then a cleanup. In the PR, say how the test
failed before your change. Pure docs, formatting and CI changes are exempt. Tests use JUnit Jupiter + AssertJ and live
in the package of the class under test. Practical help:

- `TownFixture.town(seed)` / `TownFixture.flatCity(seed)` build small cities. **Always seed the randomness**
  (`new City(new Random(seed))`) – tests must be reproducible.
- Engine tests of tile behaviors, sprites and disasters need the parts of a city, not the whole `City`:
  `TownFixture.townParts(seed)` / `TownFixture.flatParts(seed)` return the `CityParts` of the same cities, instead of
  building them by hand.
- `DeterministicSimulationTest` and `EngineGoldenMasterTest` are the *golden masters*: they pin what seeded cities
  look like after many simulation steps (40,000 in `DeterministicSimulationTest`).
  If it fails after your change, you changed the simulation. Deliberate? Update the snapshot and explain why in the PR.
  Not deliberate? You found a bug. 🕵️
- The Compose rendering tests of the classic look (`TileMapRenderingTest`, `CityMapRenderingTest`, `MiniMapPictureRenderingTest`
  …) compare drawn pictures pixel by pixel with the images in
  `micropolis-presentation-compose/src/jvmTest/resources/rendering/`. A differing image is written to
  `micropolis-presentation-compose/build/rendering/`. Look at it:
  is the change wanted, copy it over the expected image and show both in the PR; otherwise it is a rendering bug.
- **Architecture rules** are [ArchUnit](https://www.archunit.org) tests that fail the build on a violation, listing
  every offending call; the list of rules is in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md#architecture-tests). A new adapter or
  package is added to its rule; a rule is never weakened to make a build pass.
- `LoadFuzzTest` fuzzes the city loader with [Jazzer](https://github.com/CodeIntelligenceTesting/jazzer). The normal
  build only replays its seed cities; `JAZZER_FUZZ=1 ./gradlew -p micropolis-gameplay test --tests LoadFuzzTest --rerun` fuzzes for five minutes. If it
  finds a crash, turn the `crash-*` file into a small test in `LoadSanitizingTest` before you fix it.
- **Out of memory?** A test JVM that throws `OutOfMemoryError` writes a heap dump `<module>/build/java_pid*.hprof`; in CI it
  is attached to the failed run as `heap-dumps-<os>` for one day. Open it in
  [Eclipse Memory Analyzer](https://eclipse.dev/mat/) and start with the *Leak Suspects* report. Reproduce it faster
  with a small heap: lower `maxHeapSize` in `build-logic/src/main/kotlin/micropolis.test-tasks.gradle.kts` for the run. Other JVM crashes leave an `hs_err_pid*.log`
  in the project directory instead.
- The build fails below the coverage threshold `coverageGate` of each module (set in the
  `build.gradle.kts` of each module). Added lots of tests? Raise the numbers.

## 4. Open a pull request

- **Title = future commit message**, Conventional Commits style (`fix: keep alpha channel of tiles`). PRs are squash-merged and the
  title ends up on `main` and in the changelog. A CI check enforces it: one of the types in the table above, followed
  by `: ` and a description.
- Fill in the [PR template](.github/PULL_REQUEST_TEMPLATE.md) – it tells reviewers where to start, how the change
  was verified and what it affects; the checklist is the Definition of Done in short.
  Link the issue with `Closes #123` (or `Part of #123` if the issue stays open).
- Keep it small and focused: one logical change per PR. Mixed refactorings are hard to review.
- Visible change? Add a screenshot or GIF. Say on which OS you tried it.
- Draft PRs are fine for early feedback.
- **Keep the pipelines fast.** A change to a workflow, the build or the tests must not make the pull-request pipeline
  slower ([docs/SUPPLY_CHAIN.md](docs/SUPPLY_CHAIN.md)); mention before/after run times
  in the PR.

A merge conflict cancels the checks still running for the pull request
([`cancel-on-conflict.yml`](.github/workflows/cancel-on-conflict.yml)); solving it and pushing starts them again.
A failed build, analysis or CodeQL job cancels them too ([docs/BUILD.md](docs/BUILD.md#abort-on-a-failed-check)), so fix the
job that failed, not the cancelled ones.

**What CI checks** (all must be green before merging):

|               Check                |                                                                                                                                                                                                                                                                                                                  Meaning                                                                                                                                                                                                                                                                                                                   |
|------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `Build (ubuntu / windows / macos)` | Build and tests on Linux, Windows and macOS (macOS runs on the maintainer's MacBook while it is online, otherwise on GitHub's runner); the coverage gates run on Linux. Changes of only documentation (Markdown, `docs/`, issue/PR templates), Python scripts (the check `Python`), the score server (`score-server/` without its public keys `*.pem`, which the game contains) or the files of the agents (`.claude/`) and PRs that change only the website (`website/`, `website.yml`; its own workflow checks them) skip the work but still report the check; so do pushes to `main` that change nothing else since its last green run. |
| `Static analysis`                  | Formatting (`spotlessCheck`), compiler checks, PMD and SpotBugs on Linux, next to the builds, so they do not delay the tests. Skips the work for the same changes as the builds but still reports the check.                                                                                                                                                                                                                                                                                                                                                                                                                               |
| `Quick check`                      | Formatting and compilation with Error Prone and NullAway only, reusing the compiled code of `main`, so most mistakes show up within about a minute. Not a required check; `Static analysis` repeats it.                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| `Android check`                    | Lint and D8 of foundation, gameplay and client against Android (`minSdk` 35, API 37), next to the builds                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| `Python`                           | Ruff (lint and format), mypy and pytest of the [Python scripts](docs/PYTHON.md). Skips the work unless a Python file, `pyproject.toml`, `uv.lock`, the workflow or the folder of the music or of the modern sounds changes, but still reports the check.                                                                                                                                                                                                                                                                                                                                                                                   |
| `Shell scripts` (ShellCheck)       | Runs only when a shell script in `packaging/` (or `.shellcheckrc`) changes; every ShellCheck finding, warnings included, fails it. Run `shellcheck packaging/*.sh packaging/icons/generate.sh` locally. Not a required check.                                                                                                                                                                                                                                                                                                                                                                                                              |
| `Report server`                    | Runs only when `report-server/` changes: the test of the PHP script that takes problem reports                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| `Score server`                     | Runs only when `score-server/` changes: the test of the PHP scripts that take published highscores; builds no Java                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| `Score checker`                    | Runs only when `score-server/checker/` or the check of the runs in the playtest module changes: the test of the program that replays published highscores, with the game built from the cache of `main`                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| `semantic-title`                   | PR title follows Conventional Commits with an allowed type (see above)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| `Analyze (java-kotlin / actions)`  | Static security analysis of Java code and workflows                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| `dependency-review`                | New dependencies have no known vulnerabilities                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| `Package (…)`                      | Installers still build, install and start – only runs if you touch `packaging/` or the Package workflow                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |

## 5. Review and merge

- The maintainer ([@dheid](https://github.com/dheid)) is requested automatically ([CODEOWNERS](.github/CODEOWNERS)).
  It's a hobby project – replies can take a few days. A friendly ping after a week is fine.
- [CodeRabbit](https://www.coderabbit.ai) ([`.coderabbit.yaml`](.coderabbit.yaml)) and GitHub Copilot also comment on
  pull requests. Their comments are suggestions: fix what is right, otherwise say why and resolve the thread. They
  never approve.
- **Reviewers look at:** does it solve the issue, are there tests, is the engine still GUI-free, do old save files still load,
  are strings translated, is the diff minimal. Style nitpicks are the formatter's job, not the reviewer's.
- Review comments are a conversation, not a verdict. Push fixes as new commits (they are squashed anyway);
  resolve each thread once it is addressed – unresolved threads block merging.
- Rules on `main`: pull request required, squash or rebase only, linear history, no force pushes,
  required checks green (`Build` on Linux, Windows and macOS, `Static analysis`, `Android check`, `Python`, `semantic-title`, CodeQL `Analyze`). Once a second reviewer exists (#85), one approving review of someone other than the last pusher, the dismissal of stale approvals and the approval of a code owner are required too. Everyone can review; you are welcome to review other people's PRs!

## 6. Releases (maintainers)

Releases are automated with [release-please](https://github.com/googleapis/release-please); nobody edits versions by hand.

1. Merged PRs with `fix:` / `feat:` titles land on `main`. The **Release** workflow keeps a pull request
   *"chore(main): release x.y.z"* up to date. It contains the new version in `gradle.properties` and the generated `CHANGELOG.md`.
2. **Write the news for players** before merging it: an entry for the version in `website/src/news.json`, merged to `main` in a pull
   request of its own, because release-please overwrites the release PR. Give it a title and at most three points that start with the
   benefit, without technical terms, or `"points": []` if nothing changes for players (the site then keeps showing the
   previous news). The commit status `release-news` of the release PR stays pending until the entry exists (it is updated by every push to `main`
   that changes the news, workflow `release-news.yml`), so the PR is not red meanwhile; add `release-news` to the required
   checks of `main` to make the merge wait for it, and reread the text if more features landed since.
3. **Merging that PR is the release:** a tag `vx.y.z` and a **draft** GitHub release are created, the JAR and its
   CycloneDX SBOM are attached, contributors other than the maintainer and bots are thanked in the
   release notes, and the **Package** workflow builds the installers for Windows, macOS and Linux
   and attaches them too. It then adds `SHA256SUMS`, a [Sigstore](https://www.sigstore.dev) signature
   (`*.sigstore.json`) of every file and the SLSA provenance (`multiple.intoto.jsonl`), and publishes the release.
   Then the **Release** workflow uploads the snap of the release to the `stable` channel of the Snap Store and the portable archives to itch.io, pushes the new version to the AUR and submits it to winget and Chocolatey.
4. **Where do users get it?** On the [Releases page](https://github.com/dheid/micropolis/releases). The README
   links to `releases/latest`. Nothing is published to a Maven repository (yet). The website deployment after the release
   adds the deb package to the APT repository ([the website](#the-website)), and the Homebrew tap
   [dheid/homebrew-micropolis](https://github.com/dheid/homebrew-micropolis) takes the release up by itself within a
   day: its *Autobump* workflow finds it, updates the formula, builds and tests it on Linux and macOS (Apple Silicon) and
   only then publishes it; it needs no secret here. A failed test leaves the branch `autobump` in the tap
   for a look; *Actions → Autobump → Run workflow* there retries without waiting.

Troubleshooting:

- *Release still a draft?* A job failed. Open the **Release** run and use *Re-run failed jobs*; never publish the
  draft or upload files by hand. If `Package (macos-latest)` found no runner of GitHub and the MacBook is online now,
  re-run the job **Pick runner** instead ([own runner](docs/BUILD.md#own-runner)). If the workflow itself
  needed a fix: Actions → **Package** → *Run workflow* → enter the tag (e.g. `v2.3.0`); the provenance then names the commit of `main` the workflow ran on.
- *CI doesn't run on the release PR?* PRs created with the default `GITHUB_TOKEN` don't trigger workflows. Add a
  personal access token or GitHub App token as secret `RELEASE_PLEASE_TOKEN`.

**Windows code signing** ([SignPath Foundation](https://signpath.org), macOS stays unsigned). The Package
workflow signs the MSI and the launcher in the portable ZIP when the repository secret `SIGNPATH_API_TOKEN`
exists; otherwise it skips signing. Setup after acceptance:

- Install the SignPath GitHub app, create the project and signing policy, and copy
  [`packaging/signpath-artifact-configuration.xml`](packaging/signpath-artifact-configuration.xml) into its
  artifact configuration.
- Add the secret `SIGNPATH_API_TOKEN` and the variables `SIGNPATH_ORGANIZATION_ID`, `SIGNPATH_PROJECT_SLUG`
  and `SIGNPATH_SIGNING_POLICY_SLUG`.
- Approve each signing request in SignPath within an hour of the release; after a timeout, use
  *Re-run failed jobs* on the **Release** run.
- After the first signed release, update the README (start warning and code signing policy) and mention the
  policy in the release notes.

**Stable MSI URL.** Each release also carries the MSI as `Micropolis.msi`, so that
<https://github.com/dheid/micropolis/releases/latest/download/Micropolis.msi> always serves the latest one, for app
lists such as [Ninite](https://ninite.com/) ([#686](https://github.com/dheid/micropolis/issues/686)). It is signed
once Windows code signing is set up. `msiexec /i Micropolis.msi /qn /norestart` installs it without dialogs, for the
current user.

**Snap Store** ([snapcraft.io/micropolis-java](https://snapcraft.io/micropolis-java), the Ubuntu App Center). The name
`micropolis` belongs to another publisher, so the snap is called `micropolis-java` like the deb package. Setup, once:

- Register the name with the store account of the project: `snapcraft register micropolis-java`.
- Create store credentials that can only upload and release this snap, and store the output as secret
  `SNAPCRAFT_STORE_CREDENTIALS` of the environment `snap-store` (*Settings → Environments*, deployment branches
  limited to `main`):

  ```bash
  snapcraft export-login --snaps micropolis-java --acls package_access,package_push,package_update,package_release snap-store.txt
  ```

  Paste the content of `snap-store.txt` into the secret and delete the file.

- After the first upload, set the category *Games*, the screenshots of `packaging/screenshots/` and the website on the
  listing page of snapcraft.io. Until the page is saved, the store takes name, summary, description, icon, license and
  links from the snap; afterwards it keeps what the page says, so change these there too, or push them from the `.snap`
  file of a release with `snapcraft upload-metadata <file.snap> --force`, which overwrites the edits of the page.
  **Screenshots are the exception**: `upload-metadata` pushes only summary, description and icon, and the store never
  reads the AppStream screenshots, so after retaking `packaging/screenshots/` replace the five pictures by hand on the
  *Media* tab of the listing page (the App Center showed the pictures of the Swing front end for weeks).

Without the secret the release is published without the store upload and the run shows a warning. The credentials
expire (one year by default); renew them in time.

**itch.io** ([dheid.itch.io/micropolis](https://dheid.itch.io/micropolis)). The job `publish-itch` unpacks the portable
archives of the release and uploads each with [butler](https://itch.io/docs/butler/), itch.io's upload tool, to the
channel `windows`, `macos` or `linux`. The top level of the archives (`Micropolis/`, `Micropolis.app/`) stays as it is,
because the install instructions on the page name it. Setup, once:

- Create the environment `itch-io` (*Settings → Environments*, deployment branches limited to `main`).
- Create the key: [install butler](https://itch.io/docs/butler/installing.html) and log in with the account that owns
  the page; the browser opens, and butler writes the key to the file:

  ```bash
  butler --identity itch-key.txt login
  ```

  Paste the content of `itch-key.txt` into the secret `BUTLER_API_KEY` of the environment and delete the file. The key
  is not limited to this game, so revoke it at once on the [API keys page](https://itch.io/user/settings/api-keys)
  (source `wharf`) if it ever leaks.

Without the secret the release is published without the upload and the run shows a warning. If an upload fails, *Re-run
failed jobs* skips the channels that already have the build. Dependabot does not see butler, so raise `BUTLER_VERSION`
and `BUTLER_SHA256` (of the downloaded ZIP) in `release.yml` by hand. The text and the pictures of the page are edited
on itch.io; no job changes them.

**Flathub** ([`packaging/flatpak`](packaging/flatpak), [#712](https://github.com/dheid/micropolis/issues/712); not
submitted yet, [#692](https://github.com/dheid/micropolis/issues/692)). The manifest installs the release JAR with the
Java runtime of the OpenJDK extension, because Flathub builds without network. After acceptance the copy in the
repository `flathub/io.github.dheid.micropolis` is the one that counts. Releases then arrive there as a pull request of
Flathub's bot, which reads the `x-checker-data` of the manifest; the maintainer merges it, so no job or secret here.
Build and check locally on Linux (a few GB of downloads):

```bash
flatpak remote-add --user --if-not-exists flathub https://dl.flathub.org/repo/flathub.flatpakrepo
flatpak install --user flathub org.flatpak.Builder
manifest="$PWD/packaging/flatpak/io.github.dheid.micropolis.yml"
mkdir -p ../flatpak-build && cd ../flatpak-build
flatpak run --command=flathub-build org.flatpak.Builder --install "$manifest"
flatpak run --command=flatpak-builder-lint org.flatpak.Builder manifest "$manifest"
flatpak run --command=flatpak-builder-lint org.flatpak.Builder repo repo
flatpak run io.github.dheid.micropolis
```

`flathub-build` installs the runtimes and builds as Flathub does, with the screenshots mirrored, without which the
check of the repository fails. If it stops at `rofiles-fuse`, add `--disable-rofiles-fuse`.

**Arch User Repository** ([`packaging/aur/micropolisj/PKGBUILD`](packaging/aur/micropolisj/PKGBUILD), built
from the source archive of the release tag). The name `micropolis-java` is held there by a package of another, older
Java port, so the package is called `micropolisj`. Setup, once:

- Create an SSH key for this job only, add its public half to your AUR account and store the private half as secret
  `AUR_SSH_PRIVATE_KEY` of the environment `aur` (deployment branches limited to `main`).
- Before pushing a changed `PKGBUILD`, check it in a clean chroot (`extra-x86_64-build` of `devtools`) and run
  `namcap` on it and on the package. Its "may not be needed" warnings for the X11, font and sound libraries are wrong,
  because the Java runtime loads them.
- After the first upload, add `yay -S micropolisj` to the README, and ask for adoption into `extra` once the
  package has votes.

Without the secret the release is published without the AUR upload and the run shows a warning.

**Open Build Service** ([`packaging/obs/`](packaging/obs/micropolis-java.spec), the `zypper` repository for openSUSE
Tumbleweed; it installs the release JAR, because OBS builds without network). No job publishes it. Upload, once:

- Create an account on [build.opensuse.org](https://build.opensuse.org/) and add the repository *openSUSE Tumbleweed*
  to your home project `home:<user>`.
- `osc co home:<user>`, `osc mkpac micropolis-java` in the checkout, copy `micropolis-java.spec` and `_service` into
  the new folder, `osc add` both and `osc ci`. OBS fetches the JAR and the source archive itself (`download_files`).

After a release, set `Version:` in the spec here, copy it to the checkout, run `osc service manualrun` (it fetches the
sources, so a wrong address shows before the upload; do not add the files) and `osc ci`. Factory, the official
repository, is out of reach, because it wants every dependency built from a package of its own
([#691](https://github.com/dheid/micropolis/issues/691)).

**MacPorts** ([`packaging/macports/games/micropolis-java/Portfile`](packaging/macports/games/micropolis-java/Portfile),
installs the release JAR, because MacPorts has no network while it builds). No job publishes it. Submission, once, on
a Mac:

- Copy the folder `games/micropolis-java` into a fork of [macports/macports-ports](https://github.com/macports/macports-ports),
  run `port lint --nitpick` and `sudo port -vs install` there (in a folder that the user
  `macports` can read, which a home folder is not; `-t`, the trace mode, crashes with MacPorts 2.12.7 on macOS 27), start the game (sound,
  file dialogs), then open the pull request.

After a release, update the port with `port bump micropolis-java` on a Mac, or set the version and the `checksums` of
the new JAR by hand, copy the change here and open a pull request to `macports-ports`.

**winget** (`DanielHeid.Micropolis` in [microsoft/winget-pkgs](https://github.com/microsoft/winget-pkgs)). The job
`publish-winget` only updates a listed package and only submits a signed MSI, so set up Windows code signing first.
Then, once:

- Fork `microsoft/winget-pkgs` and create a classic personal access token of the fork owner with the scope
  `public_repo` only.
- Submit the first version of a signed release with [komac](https://github.com/russellbanks/Komac):
  `komac new DanielHeid.Micropolis --urls <URL of the MSI>`. Use installer type `wix` and scope `user` (the MSI installs
  per user), upgrade behavior `install`, moniker `micropolis`, publisher `Daniel Heid`, license `GPL-3.0-or-later`,
  the homepage, the text of [`packaging/description.txt`](packaging/description.txt), the tags `game`, `city-builder`
  and `simulation`, and the release notes URL.
- Before submitting, run `winget validate --manifest <folder>`, and in Windows Sandbox `winget install --manifest
  <folder>`, start the game from the Start menu (icon, sound) and `winget uninstall` it. Answer the moderators until
  the pull request is merged.
- Store the token as secret `WINGET_TOKEN` of the environment `winget` (deployment branches limited to `main`).
- Add `winget install DanielHeid.Micropolis` to the README, whose section the website install page shows. After the
  next release, check in Windows Sandbox that `winget upgrade` keeps settings and saved cities.

Without the secret or without a valid signature the release is published without the winget submission and the run
shows a warning. The runner image of `windows-latest` has no winget, so the job installs it before `winget validate`
with the PowerShell module `Microsoft.WinGet.Client` (`Install-Module`, then `Repair-WinGetPackageManager -Version`).
Dependabot does not see komac or these two, so raise `KOMAC_VERSION` and `KOMAC_SHA256`, `WINGET_CLIENT_MODULE_VERSION`
and `WINGET_VERSION` in `release.yml` by hand, for example when winget asks for a newer manifest version. The token
expires; renew it in time.

**Chocolatey** (`micropolis-java` in the [Chocolatey Community Repository](https://community.chocolatey.org/packages);
the id is free, checked on 2026-12-20). The package in [`packaging/chocolatey`](packaging/chocolatey) holds no
installer: its install script downloads the MSI of the release and checks its SHA-256. The job `publish-chocolatey`
fills in the checksum, the description and the release notes URL (`prepare.ps1`), runs `choco pack`, installs and
removes the package once on the runner and then pushes it. After a change to the package files run
`packaging/chocolatey/check.ps1` (a second, without `choco` or a release). Like winget it only pushes a signed MSI, so set up Windows code signing first.
Then, once:

- Create an account on community.chocolatey.org and copy its API key.
- Store the key as secret `CHOCOLATEY_API_KEY` of the environment `chocolatey` (deployment branches limited to `main`).
- The first version goes through moderation (validator, verifier, VirusTotal and a human review). Paste every note of
  the validator into issue #684, so that it can be fixed in `packaging/chocolatey`. Check in Windows Sandbox that
  `choco install micropolis-java` works from an administrator shell: the MSI installs per user, so it lands in the
  profile of the account that runs Chocolatey.
- Add `choco install micropolis-java` to the README only after the package is approved.

Without the secret or without a valid signature the release is published without the Chocolatey push and the run shows a
warning. The Chocolatey runner image has `choco` installed, so the job does not install it.

One-time repository settings these workflows rely on: *Settings → Actions → "Allow GitHub Actions to create and approve pull requests"*,
*"Allow auto-merge"* (for Dependabot), *General → Releases → "Enable release immutability"*, and the branch ruleset's required checks matching the `Build (…)`, `Static analysis`, `Android check` and `Python` jobs above.

## 7. Dependencies and security

- **Dependabot** opens grouped update PRs weekly (Gradle, GitHub Actions and the npm packages of the website). Minor and patch updates are merged automatically once CI is
  green; major updates need a human.
- **Workflows and supply chain:** the project tracks the [OpenSSF Scorecard](https://scorecard.dev/viewer/?uri=github.com/dheid/micropolis) (goal 10/10, milestone [OpenSSF Scorecard 10/10](https://github.com/dheid/micropolis/milestones)). Rules for touching `.github/`, packaging or releases (least-privilege permissions, actions pinned by commit SHA, no PR code in privileged workflows) are in [docs/SUPPLY_CHAIN.md](docs/SUPPLY_CHAIN.md).
- **Runtime dependencies are welcome** where a mature library replaces own code. A new dependency needs a
  justification in the PR: what it does that the JDK doesn't, why it is mature and maintained, and a
  GPL-3.0-compatible license.
- **Vulnerability?** Don't open a public issue – see [SECURITY.md](SECURITY.md).

## 8. Translations, docs and robots

- The homepage (`website/`, design in [website/DESIGN.md](website/DESIGN.md)): [The website](#the-website) below.
- Translating the game needs no Java: [docs/TRANSLATING.md](docs/TRANSLATING.md).
- UI, accessibility, desktop style and store quality guidelines: [docs/UI_GUIDELINES.md](docs/UI_GUIDELINES.md).
- Game design and enjoyment: [docs/GAME_DESIGN.md](docs/GAME_DESIGN.md).
- Energy use and sustainability: [docs/SUSTAINABILITY.md](docs/SUSTAINABILITY.md).
- Modules, packages and architecture tests: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
- Adding a tool, building type, disaster or overlay: [docs/EXTENDING.md](docs/EXTENDING.md).
- How mods work, their limits and rules: [docs/MODS.md](docs/MODS.md).
- Drawing tiles, buildings and icons in the style of the game: [docs/DRAWING.md](docs/DRAWING.md).
- The Python scripts, their checks and tests: [docs/PYTHON.md](docs/PYTHON.md).
- Composing and rendering music with Python scripts: [docs/MUSIC.md](docs/MUSIC.md); how it should
  sound: [docs/MUSIC_DIRECTION.md](docs/MUSIC_DIRECTION.md).
- Making and checking sound effects with Python scripts: [docs/SOUNDS.md](docs/SOUNDS.md); how they
  should sound: [docs/SOUND_DIRECTION.md](docs/SOUND_DIRECTION.md).
- The lessons of the tutorial and their cities: [docs/TUTORIAL.md](docs/TUTORIAL.md).
- Performance budgets and hot-path rules: [docs/PERFORMANCE.md](docs/PERFORMANCE.md).
- Pitfalls of the code, the build and the tools, by topic: [docs/LEARNINGS.md](docs/LEARNINGS.md).
- The save format is described in [docs/SAVE_FORMAT.md](docs/SAVE_FORMAT.md).
- Privacy and security of the planned online highscores: [docs/HIGHSCORES.md](docs/HIGHSCORES.md).
- Changing behavior, options, commands or file formats? Update the existing documentation that describes them
  (`README.md`, `docs/`, above all [docs/PLAYING.md](docs/PLAYING.md) for the behavior of the game, this file, `AGENTS.md`) in the same pull request – search the docs for statements your change
  makes outdated, don't only add new text. Each fact lives in one place; link to it instead of repeating it.
- Using an AI coding assistant? It reads [AGENTS.md](AGENTS.md); for Claude Code, add a local, ignored `CLAUDE.md` containing `@AGENTS.md`. You are responsible for what it
  writes – read the diff before you push.

By contributing you agree that your work is licensed under the [GPL v3](LICENSE). Be kind: [Code of Conduct](CODE_OF_CONDUCT.md).

### The website

The homepage at https://micropolis.daniel-heid.de is an [Astro](https://astro.build) project in `website/`, outside the Gradle modules. It needs
Node.js 22 or newer and a game JAR with the playtest, because the playtest draws the pictures (docs/PLAYTESTING.md); the
workflow draws them in its own job with the JAR of the latest release, so the site is built without Gradle and without Java. The page
texts of *Install and play*, *Accessibility*, *Code signing policy* and *Credits and license* are the sections of
`README.md`, so change them there. The player manual is the set of pages in `website/src/manual/` (one folder per language, [how to translate it](docs/TRANSLATING.md#the-manual)); it is delivered
only on the website, never with the game, and every number in it is checked against the engine (sources and decisions in
[docs/LIBRARIES.md](docs/LIBRARIES.md#manual-of-the-gpl-release-287-checked-2026-12-14)). The latest release is read from
the GitHub API during the build.

```bash
cd website
npm ci
npm run pictures        # draws src/generated/pictures and public/preview.png; with the JAR in build/libs/, or give a JAR as argument:
                        #   npm run pictures -- ../release/micropolis-<version>.jar
                        # or write grey placeholders without a game: npm run pictures -- --placeholders
node scripts/generate-clips.mjs  # videos of the map effects into build/clips; --publish for the website and README (ffmpeg),
                        #   which also draws the banner of the README and docs/images/social-preview.png (Chrome)
npm run build           # writes dist/
                        # without network, with the made-up release of tests/fixtures/release.json:
                        #   MICROPOLIS_RELEASE_JSON=tests/fixtures/release.json npm run build
npm run check-links     # internal links and fragments, and no word glued to a link or code element
npm test                # the manual translations match, the release fixture has a file for every download, the news are short,
                        # the check for glued words finds them and the structured data fits every system
npm run preview         # serves dist/ at http://localhost:4321
```

`.github/workflows/website.yml` checks pull requests that change the site (a build with placeholder pictures and the link check, no game needed) and deploys it when a merge to `main` changes the site, the README
or the logo, and after every release (`release.yml` starts it, because the site shows the latest release); *Actions → Website → Run workflow*
starts it by hand, for example for the first deployment (it has no input). Maintainers: *Settings → Pages → Source* is *GitHub Actions*; the custom domain
`micropolis.daniel-heid.de` needs a `CNAME` record to GitHub Pages at the DNS provider and is entered in the same
settings page (with *Enforce HTTPS*, available once GitHub has issued the certificate); the domain `daniel-heid.de` is verified in the account's
*Settings → Pages* with a `_github-pages-challenge-dheid` TXT record, so that nobody else can take the subdomain over. The repository's
*Website* field (the link on the repository's start page) points to the same address, which is set once in `website/site.config.mjs`.

Each deployment also publishes deb packages of the latest releases as a signed APT repository below `/apt`
(`packaging/apt-repository.sh`; README.md, *Install with apt*), after checking it with `apt` on the runner. GitHub Pages
allows 1 GB for a site, so `packaging/apt-releases.sh` takes the newest package and older ones only while all stay within
its budget, three at most; `packaging/check-site-size.sh` stops the deployment of a site above 1 GB. Releases
before the package was called `micropolis-java` are left out. Maintainers create the signing key once, without a
passphrase, because the secret protects it:

```bash
gpg --quick-gen-key 'Micropolis APT repository <mail@daniel-heid.de>' ed25519 sign never
gpg --armor --export-secret-keys 'Micropolis APT repository'   # the value of the secret
```

and store it as secret `APT_SIGNING_KEY` of the environment `apt-repository` (*Settings → Environments*, deployment
branches limited to `main`). Keep a copy offline: players trust this key, so a new key makes them download it again.
Without the secret the site is deployed without the repository and the run shows a warning.
