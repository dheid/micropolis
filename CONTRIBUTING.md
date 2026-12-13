# 🤝 Contributing to Micropolis

Welcome, Mayor! Whether you fix a typo, translate a menu or rebuild the traffic simulation – thank you.
This page is the whole manual. Players: you want the [README](README.md) instead.

> **Short version:** [open or pick an issue](#1-start-with-an-issue) → [branch](#3-work-on-it) → code + tests →
> `./mvnw verify` → [pull request](#4-open-a-pull-request) with a Conventional-Commits title → review → squash merge.

## 1. Start with an issue

- **Found a bug or have an idea?** [Create an issue](https://github.com/dheid/micropolis/issues/new/choose) – the forms
  guide you. Search first; duplicates only slow everyone down.
- **Want to code something?** Take an existing issue. The [milestones](https://github.com/dheid/micropolis/milestones) group all
  planned work. Every open issue belongs to a milestone and carries labels:
  `priority: P0–P3` (P0 = users are blocked), `size: XXS–XXL` (T-shirt size of the effort) and `area: …`.
  Every issue gets exactly one priority and one size; maintainers set them during triage.
  Beginners: filter for [`good first issue`](https://github.com/dheid/micropolis/labels/good%20first%20issue).
- **New issues are assigned to the maintainer automatically** (`assign-issues.yml`). That is triage, not a claim: the
  assignee does not mean the work is taken.
- **Say hello before you start** (a comment on the issue is enough), so two people don't build the same thing.
  Larger changes (size L and up) or anything that changes gameplay: agree on the approach in the issue first –
  it saves you a rejected PR.
- **Write in English.** Issues, pull requests, comments, commit messages, code, code comments, release notes and
  documentation are all in English, so every contributor can follow. Only the translation files under
  `micropolis-gui/src/main/resources/strings` contain other languages.
- **Small fix?** A pull request without an issue is fine for typos, docs and obvious one-liners.

## 2. Set up your machine

You need:

|  Tool   |     Version     |                                  Notes                                   |
|---------|-----------------|--------------------------------------------------------------------------|
| JDK     | **25 or newer** | e.g. [Temurin](https://adoptium.net/). The build refuses older versions. |
| Git     | any recent      |                                                                          |
| Maven   | –               | Not needed: use the wrapper `./mvnw` (Windows: `mvnw.cmd`).              |
| IDE     | any             | IntelliJ IDEA / Eclipse / VS Code: just open `pom.xml`.                  |
| Display | –               | Only to *play*. Build and tests run headless.                            |

```bash
git clone https://github.com/dheid/micropolis.git      # or your fork
cd micropolis
./mvnw verify                          # build, format, test, coverage check (~40 s)
java -jar target/micropolis-*.jar      # play what you built
```

Useful commands:

|            Command             |                                   What it does                                    |
|--------------------------------|-----------------------------------------------------------------------------------|
| `./mvnw verify`                | The full check – what CI runs. Do this before every push.                         |
| `./mvnw test -Dtest=ToolsTest` | One test class (`#method` for a single test)                                      |
| `./mvnw spotless:check`        | Is everything formatted? (`spotless:apply` fixes it)                              |
| `packaging/package.sh`         | Build the native installer for your OS (needs `jpackage`, i.e. the JDK)           |
| `packaging/smoke-test.sh`      | Install that installer and check the game starts (CI runs it; Linux needs `xvfb`) |

Builds run in parallel by default, one thread per CPU core (`.mvn/maven.config`); `-T1` switches that off. The tests of
a module run in four JVMs at once; `-DforkCount=1` runs them one after another. Spotless remembers in `.cache/spotless`
which files are already formatted; delete that folder if you ever doubt it.

Faster local builds: the [Maven Daemon](https://maven.apache.org/tools/mvnd.html) `mvnd` (1.x) takes the same
arguments as `./mvnw` and keeps a warm JVM between builds, so a single test runs in about a second instead of three.
Install it yourself (e.g. `sdk install mvnd`); the project needs no extra setup, because the daemon reads
`.mvn/jvm.config`. mvnd brings its own Maven version, while CI uses the wrapper's, so run `./mvnw verify` before you
push. `mvnd --stop` ends the daemons, and with them any build that is still running.

The code uses [Lombok](https://projectlombok.org), which the Maven build handles by itself. An IDE needs Lombok
support with annotation processing enabled (bundled with IntelliJ IDEA; Eclipse and VS Code need the Lombok plugin).

Good to know:

- **Every build reformats your code** (Spotless: Google Java Style, 100 columns, also `pom.xml` and Markdown).
  Don't fight it. If it touches files you did not change on purpose, revert those hunks – keep diffs focused.
- **Static analysis fails the build**: Error Prone (with NullAway) runs inside `javac`, SpotBugs and PMD run in
  `verify`; CI runs the latter two on Linux only. Fix new findings. Only packages annotated `@NullMarked` (JSpecify, `package-info.java`) are
  null-checked; `engine` and `gui` are, and new packages should be too. Suppressing a finding of any check is a
  last resort (rules in [`AGENTS.md`](AGENTS.md), section 5.3b). `spotbugs-baseline.xml` holds only deliberate
  suppressions, each with its reason: fix new findings instead of adding entries. Error Prone needs the `--add-exports` flags in `.mvn/jvm.config`; keep that file.
  PMD runs all its Java categories from `pmd-ruleset.xml`, tests included; a rule is excluded only where it
  contradicts `AGENTS.md`, Google Java Style or the compiler checks, with the reason next to it. SpotBugs reports
  findings of every confidence level.
  Its baseline `pmd-baseline.properties` lists known findings as `class=Rule,Rule`: remove entries when you fix
  them, never add new ones. An entry hides every finding of that rule in that class, so do not rely on the build to
  catch a new one there.
- Warnings fail the build: compiler warnings everywhere, warnings of Maven plugins and the JVM in the Linux CI job.
  CI runs `spotless:check` on Linux, so unformatted code (run `./mvnw spotless:apply` and commit) fails the build.
- Coverage report after `verify`: `micropolis-gui/target/site/jacoco-aggregate/index.html` (both modules together).
  Each module also has its own gate and report in `<module>/target/site/jacoco/`.
- Test tools shared by both modules live in `micropolis-testing`. The code rules the build enforces are listed in
  [AGENTS.md](AGENTS.md), section 5.3a.
- The game has two modules: `micropolis-engine` (the simulation, no UI) and `micropolis-gui` (the Swing front
  end). The runnable JAR with both is written to `target/` in the repository root.

## 3. Work on it

1. **Branch** off `main`: `<type>/<issue>-<short-name>`, e.g. `fix/18-tile-transparency`.
2. **Code.** The architecture in one line: `micropolisj.engine` is the pure simulation and **must never** import
   `micropolisj.gui`, `java.awt`, `javax.swing` or another UI toolkit; the front end (currently Swing) lives in `micropolisj.gui` and listens to the engine.
   [ArchUnit](https://www.archunit.org) tests check this and the other structural rules in every build (see Test below).
   Details on style, performance, save-file compatibility and game rules: **[AGENTS.md](AGENTS.md)** – it is the project's
   rulebook, not just for AI agents. Please read at least sections 4 (Definition of Done) and 5 (style).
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

### Playtesting without a window

[`docs/PLAYTESTING.md`](docs/PLAYTESTING.md) describes a headless session that plays the game from text commands, to reproduce findings (with pictures of them) or
to try a change over many game years. Its scenarios (`--scenario NAME`) give a playtest a goal, and AI agents follow
[`docs/PLAYTEST_AGENT.md`](docs/PLAYTEST_AGENT.md).

### Code style and clean code

Google Java Style is enforced by Spotless. Beyond formatting, the project follows the Clean Code principles listed in
[AGENTS.md section 5.6](AGENTS.md) (meaningful names, small functions and classes that do one thing, SOLID, DRY, KISS,
YAGNI, Tell-don't-ask, clean error handling, F.I.R.S.T. tests). Rules reviewers check in every PR:

- **No `var`.** Always declare the concrete type, in tests too (PMD checks this, except for
  lambda parameters).
- **Smallest possible access level.** Start with `private` and widen only when another class really needs it. Never
  widen visibility just to make something testable and never use `@VisibleForTesting`.
- **Reuse before writing.** No own code for generally known principles, techniques, protocols or algorithms that a
  stable, well maintained library with a large community implements. Use the JDK or such a library instead of own code and boilerplate
  ([AGENTS.md section 5.7](AGENTS.md)). Earlier decisions are listed in [docs/LIBRARIES.md](docs/LIBRARIES.md).
- **Split instead of loosening.** If code is hard to test through its existing API, extract a small focused class and
  test that.

### UI and accessibility

Changing anything players see or operate? Follow [AGENTS.md sections 6.3 to 6.7](AGENTS.md): keyboard and mouse,
contrast, never color or sound alone, scalable and translatable text, no flashing. Dialogs have one highlighted
primary action at the far right, the same margins and spacing, labeled option groups and short button labels.
Background, sources and a worked example are in [docs/UI_GUIDELINES.md](docs/UI_GUIDELINES.md). In the PR, say how you
checked it.

### Boy Scout Rule

**Leave it cleaner than you found it** – in code, tests, build files, CI workflows and docs alike. Fix small things you
stumble over (a stale comment, dead code, a missing test, an outdated doc, a slow pipeline step), but put them in a
separate commit so the review of the real change stays easy. Too big for this PR? Open an issue instead.

### Writing tests

**We work test-driven.** Every feature and bug fix starts with a failing test:

1. **Red:** write a test for the wanted behavior (for a bug: one that reproduces it) and run it. It must fail for the
   right reason – an assertion, not a typo.
2. **Green:** write the least code that makes it pass.
3. **Refactor:** tidy up while the tests stay green.

In the PR, say how the test failed before your change. Pure docs, formatting and CI changes are exempt. Code that is hard to
test (GUI)? Move the logic into the engine or a small class and test that.

JUnit Jupiter + AssertJ, same package as the class under test.

- `TestTown.town(seed)` / `TestTown.flatCity(seed)` build small cities. **Always seed the randomness**
  (`new Micropolis(new Random(seed))`) – tests must be reproducible.
- `DeterministicSimulationTest` is the *golden master*: it pins what a seeded city looks like after 40,000 ticks.
  If it fails after your change, you changed the simulation. Deliberate? Update the snapshot and explain why in the PR.
  Not deliberate? You found a bug. 🕵️
- `RenderingTest` draws `ReferenceCity` (map, sprites, tool cursor, mini map overlays) and compares it pixel by pixel
  with the images in `micropolis-gui/src/test/resources/rendering/`. A differing image is written to `micropolis-gui/target/rendering/`. Look at it:
  is the change wanted, copy it over the expected image and show both in the PR; otherwise it is a rendering bug.
- **Architecture rules** are [ArchUnit](https://www.archunit.org) tests that fail the build on a violation, listing
  every offending call: `SimulationArchitectureTest` (engine: headless, file access only for loading and saving, tools
  change the city only through `ToolEffect`), `DeterminismArchitectureTest` (engine: no wall clock, randomness only
  from the injected generator, one thread),
  `ArchitectureTest` (whole game, in the gui module because only it sees both modules: layers, no package cycles, no
  mutable static fields, logging through `System.Logger`, no deserialization), `PackageStructureTest` (no cycles
  between subpackages, the city model does not depend on gameplay) and `FrontEndArchitectureTest` (only the
  adapters behind `UserPrompts`, `SoundOutput`, `PreferenceStore`, `Browser` and `Scheduler` touch the environment).
  Package patterns are in `micropolisj.testing.GamePackages`. A new adapter is added to its rule; a rule is never
  weakened to make a build pass.
- `LoadFuzzTest` fuzzes the city loader with [Jazzer](https://github.com/CodeIntelligenceTesting/jazzer). The normal
  build only replays its seed cities; `JAZZER_FUZZ=1 ./mvnw test -Dtest=LoadFuzzTest` fuzzes for five minutes. If it
  finds a crash, turn the `crash-*` file into a small test in `LoadSanitizingTest` before you fix it.
- **Never relax access for tests.** Test through the real API (same package is fine); no `@VisibleForTesting`, no
  reflection. If you cannot test it, split the class.
- **One assertion per test.** A test checks one behavior with one `assertThat(...)` chain; a second behavior gets its
  own test. That way a failure names exactly what broke.
- Test the **engine** where possible. The GUI is hard to test; keep logic out of it.
- **Out of memory?** A test JVM that throws `OutOfMemoryError` writes a heap dump `<module>/target/java_pid*.hprof`; in CI it
  is attached to the failed run as `heap-dumps-<os>` for one day. Open it in
  [Eclipse Memory Analyzer](https://eclipse.dev/mat/) and start with the *Leak Suspects* report. Reproduce it faster
  with a small heap: `./mvnw test -Dtest=SomeTest -DargLine=-Xmx256m`. Other JVM crashes leave an `hs_err_pid*.log`
  in the project directory instead.
- The build fails below the coverage threshold `jacoco.minimum.line.coverage` of each module (`pom.xml`, overridden in
  `micropolis-engine/pom.xml` and `micropolis-gui/pom.xml`). Added lots of tests? Raise the numbers.

## 4. Open a pull request

- **Title = future commit message**, Conventional Commits style (`fix: keep alpha channel of tiles`). PRs are squash-merged and the
  title ends up on `main` and in the changelog. A CI check enforces it: allowed types are `feat`, `fix`, `perf`,
  `refactor`, `docs`, `test`, `build`, `ci`, `chore`, `revert` (not `style`), followed by `: ` and a description.
- Fill in the [PR template](.github/PULL_REQUEST_TEMPLATE.md) – the checklist is the Definition of Done in short.
  Link the issue with `Closes #123` (or `Part of #123` if the issue stays open).
- Keep it small and focused: one logical change per PR. Mixed refactorings are hard to review.
- Visible change? Add a screenshot or GIF. Say on which OS you tried it.
- Draft PRs are fine for early feedback.
- **Keep the pipelines fast.** Run times of the CI workflows are minimized on purpose: a change to a workflow, the
  build or the tests must not make the pull-request pipeline slower. Mention before/after run times in the PR.

**What CI checks** (all must be green before merging):

|               Check                |                                                                                                                   Meaning                                                                                                                   |
|------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `Build (ubuntu / windows / macos)` | Build and tests on all three systems; formatting and the coverage gate run on Linux. Documentation-only PRs (Markdown, `docs/`, issue/PR templates) skip the work but still report the check. After merging, `main` is only built on Linux. |
| `semantic-title`                   | PR title follows Conventional Commits with an allowed type (see above)                                                                                                                                                                      |
| `Analyze (java-kotlin / actions)`  | Static security analysis of Java code and workflows                                                                                                                                                                                         |
| `dependency-review`                | New dependencies have no known vulnerabilities                                                                                                                                                                                              |
| `Package (…)`                      | Installers still build, install and start – only runs if you touch `packaging/` or the Package workflow                                                                                                                                     |

## 5. Review and merge

- The maintainer ([@dheid](https://github.com/dheid)) is requested automatically ([CODEOWNERS](.github/CODEOWNERS)).
  It's a hobby project – replies can take a few days. A friendly ping after a week is fine.
- [CodeRabbit](https://www.coderabbit.ai) also comments on pull requests ([`.coderabbit.yaml`](.coderabbit.yaml)). Its
  comments are suggestions: fix what is right, otherwise say why and resolve the thread. It never approves.
- **Reviewers look at:** does it solve the issue, are there tests, is the engine still GUI-free, do old save files still load,
  are strings translated, is the diff minimal. Style nitpicks are the formatter's job, not the reviewer's.
- Review comments are a conversation, not a verdict. Push fixes as new commits (they are squashed anyway);
  resolve each thread once it is addressed – unresolved threads block merging.
- Rules on `main`: pull request required, squash or rebase only, linear history, no force pushes, branch must be up to date,
  required checks green. Everyone can review; you are welcome to review other people's PRs!

## 6. Releases (maintainers)

Releases are automated with [release-please](https://github.com/googleapis/release-please); nobody edits versions by hand.

1. Merged PRs with `fix:` / `feat:` titles land on `main`. The **Release** workflow keeps a pull request
   *"chore(main): release x.y.z"* up to date. It contains the new version in `pom.xml` and the generated `CHANGELOG.md`.
2. **Merging that PR is the release:** a tag `vx.y.z` and a **draft** GitHub release are created, the JAR and its
   CycloneDX SBOM are attached, and the **Package** workflow builds the installers for Windows, macOS and Linux
   and attaches them too. It then adds `SHA256SUMS`, a [Sigstore](https://www.sigstore.dev) signature
   (`*.sigstore.json`) of every file and the SLSA provenance (`multiple.intoto.jsonl`), and publishes the release.
3. **Where do users get it?** On the [Releases page](https://github.com/dheid/micropolis/releases). The README
   links to `releases/latest`. Nothing is published to Maven Central (yet).

Troubleshooting:

- *Release still a draft?* A job failed. Open the **Release** run and use *Re-run failed jobs*; never publish the
  draft or upload files by hand. If the workflow itself needed a fix: Actions → **Package** → *Run workflow* → enter
  the tag (e.g. `v2.3.0`); the provenance then names the commit of `main` the workflow ran on.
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

One-time repository settings these workflows rely on: *Settings → Actions → "Allow GitHub Actions to create and approve pull requests"*,
*"Allow auto-merge"* (for Dependabot), *General → Releases → "Enable release immutability"*, and the branch ruleset's required checks matching the `Build (…)` jobs above.

## 7. Dependencies and security

- **Dependabot** opens grouped update PRs weekly (Maven and GitHub Actions). Minor and patch updates are merged automatically once CI is
  green; major updates need a human.
- **Workflows and supply chain:** the project tracks the [OpenSSF Scorecard](https://scorecard.dev/viewer/?uri=github.com/dheid/micropolis) (goal 10/10, milestone [OpenSSF Scorecard 10/10](https://github.com/dheid/micropolis/milestones)). Rules for touching `.github/`, packaging or releases (least-privilege permissions, actions pinned by commit SHA, no PR code in privileged workflows) are in [AGENTS.md §8.1](AGENTS.md).
- **Runtime dependencies are welcome** where a mature library replaces own code. A new dependency needs a
  justification in the PR: what it does that the JDK doesn't, why it is mature and maintained, and a
  GPL-3.0-compatible license.
- **Vulnerability?** Don't open a public issue – see [SECURITY.md](SECURITY.md).

## 8. Translations, docs and robots

- Translating the game needs no Java: [docs/TRANSLATING.md](docs/TRANSLATING.md).
- UI, accessibility, desktop style and store quality guidelines: [docs/UI_GUIDELINES.md](docs/UI_GUIDELINES.md).
- Three principles for anything players notice: no feature creep, switchable, a game that looks and sounds like the original (the user interface around it may look nicer).
- Game design and enjoyment: [docs/GAME_DESIGN.md](docs/GAME_DESIGN.md).
- Energy use and sustainability: [docs/SUSTAINABILITY.md](docs/SUSTAINABILITY.md).
- The save format is described in [docs/SAVE_FORMAT.md](docs/SAVE_FORMAT.md).
- Changing behavior, options, commands or file formats? Update the existing documentation that describes them
  (`README.md`, `docs/`, this file) in the same pull request – search the docs for statements your change makes
  outdated, don't only add new text.
- Using an AI coding assistant? It reads [AGENTS.md](AGENTS.md) (`CLAUDE.md` points there). You are responsible for what it
  writes – read the diff before you push.

By contributing you agree that your work is licensed under the [GPL v3](LICENSE). Be kind: [Code of Conduct](CODE_OF_CONDUCT.md).
