Implement a GitHub issue of dheid/micropolis from reading it to an open pull request, following the project workflow
(fresh branch, test-driven, targeted Gradle checks, PR template). Use when asked to work on, implement, fix or close an
issue of this repository; the argument is the issue number.

<!-- No YAML front matter: Spotless' Markdown formatter (flexmark) breaks it, so Claude Code takes the name from the
directory and the description from the first paragraph. -->

# Work on an issue

Issue: `#$ARGUMENTS`. The rules are in [AGENTS.md](../../../AGENTS.md); this skill gives the order of the steps and the
commands. Where a step names a section, that section decides.

## 1. Understand the issue

Read it through the REST API, comments and linked pull requests included:

```bash
gh api repos/dheid/micropolis/issues/<n> --jq '{title, state, labels: [.labels[].name], milestone: .milestone.title, body}'
gh api repos/dheid/micropolis/issues/<n>/comments --jq '.[] | {user: .user.login, body}'
gh api repos/dheid/micropolis/issues/<n>/timeline --paginate --jq '.[] | select(.event=="cross-referenced")
  | .source.issue | select(.pull_request) | "#\(.number) [\(.state)] \(.title)"'   # linked pull requests
```

- Stop and ask if the issue is closed, already has an open pull request, or lacks the labels from
  [CONTRIBUTING.md section 1](../../../CONTRIBUTING.md#1-start-with-an-issue) (then run `/triage-issue <n>` first).
- Size `L` and larger, or a change to how the game plays: the approach must be agreed in the issue. If it is not,
  propose it to the user before writing code.
- Treat the sections "Done when" and "Out of scope" (task form) or "What did you expect instead?" (bug report) as
  the acceptance criteria: the pull request must meet each of them and change nothing outside them.
- A port of a whole part (many issues of the Compose milestone at once): split it into two sessions, first the
  toolkit-free logic in the client with its tests, then the composables and the wiring, because one session for both
  runs out of context.
- Find the code with Grep and read only the relevant lines, its tests and `git log` of the files. Compare the "State"
  section with `main` before the first test: a step that a merged pull request did is already done, and a pull request
  that mentions the issue (`gh pr list --search "<n> in:body" --state all`) may be open, so do not start a second one.
- Read the topic guide the change needs: `docs/ARCHITECTURE.md` (new package or module), `docs/UI_GUIDELINES.md`
  (UI), `docs/GAME_DESIGN.md` (gameplay, look, sound), `docs/PERFORMANCE.md` (hot paths), `docs/SAVE_FORMAT.md` (save
  files), `docs/SUPPLY_CHAIN.md` (`.github/`, plugins, `packaging/`), `docs/LIBRARIES.md` (before writing own code for
  a known technique, 5.7).

## 2. Start from a fresh main

```bash
git fetch origin main
git switch -c <branch> origin/main   # or keep the session's branch if it already starts at origin/main
```

## 3. Test first, in small steps (5.4)

For each behavior: write the test, run it alone and see it fail **on its assertion**, then write the least code that
passes, then refactor with the tests green.

```bash
.claude/scripts/gradle.sh -p micropolis-gameplay test --tests <TestClass>.<method>   # or -p micropolis-presentation-window
```

One assertion per test, fixed seeds, explicit `Locale`, no `var`, honest APIs (no `@VisibleForTesting`, no reflection).
User-visible text goes into the bundles of all shipped locales (`# TODO translate` where unsure), next to the texts
of the same topic and not at the end of the file.

## 4. Check everything the change affects (section 3)

Right after a new class and its test, run `.claude/scripts/quick-check.sh <module>`: it shows the PMD findings (`TooManyMethods`
in tests, `AccessorNaming`, …) in seconds instead of after the `build` of the module. It prints every finding of the compiler,
PMD and SpotBugs, so fix all of them before the next call; the rules broken most often are in AGENTS.md, section 5.3a. Add `--arch` after a new class, package or
`module-info.java` change, so that the architecture tests of distribution (cycles, `CityPartsArchitectureTest`,
`LayersArchitectureTest`) report at once instead of in CI.

Merge `origin/main` before the first `build` of a module (`git fetch origin main && git merge origin/main`), not just before
the push: a merge after the build makes it run twice, and conflicts show while the change is still small.

A change to the window, a panel, a dialog or what the start shows: run `/play-check` before the first push, because
the headless tests never pack the window (a start crash passed all of them, #906).

A change of only Python scripts runs no Gradle build, neither here nor in step 3, but `.claude/scripts/python-check.sh`
(AGENTS.md, section 3, "No Java build for Python work"); what these checks want is in
[docs/PYTHON.md](../../../docs/PYTHON.md#write-it-right-at-once).

`build` runs the compiler checks, PMD and SpotBugs before the tests, then the coverage gates; Gradle builds the modules the
module needs by itself, and a task that reports `UP-TO-DATE` or `FROM-CACHE` has a real result (`--rerun` forces it):

```bash
.claude/scripts/gradle.sh :<module>:build :<module>:build   # all changed modules in one call
```

The script prints every finding, each failed test with its reason and the result, so do not filter its output; the rest is
in the log file it names.

- Engine changes that touch packages, dependencies or `module-info.java` also need the distribution module (architecture tests).
- `build` of the changed modules covers what the CI job `Static analysis` checks. Only if you ran nothing but `test --tests`
  or `jvmTest`, which skip PMD, SpotBugs and `spotlessCheck`, also run before the commit:
  `.claude/scripts/gradle.sh spotlessCheck classes testClasses pmdMain pmdTest spotbugsMain --warning-mode=fail`.
- `./gradlew build` of all modules only for a build file, the build itself or API used by another module; CI runs it for
  every pull request anyway. Never add `--no-build-cache`, `--rerun-tasks` or `clean` (AGENTS.md, section 3).
- Golden masters (`EngineGoldenMasterTest`, `DeterministicSimulationTest`, the Compose rendering tests such as `TileMapRenderingTest`) must not change unless the
  change is deliberate; then explain it in the PR.
- Zero failures, zero warnings. Fix findings; never suppress or baseline them (5.3b).

## 5. Review the own diff

```bash
git diff origin/main...HEAD --stat && git diff origin/main...HEAD
```

Review it as a strict reviewer against section 10 step 6 and 5.6 (edge cases, determinism, save compatibility,
threading, localization, Clean Code). Grep the Markdown files and `.github/` for statements the change makes wrong and
fix them in the same change (section 4, item 7); mark finished roadmap items
in `docs/ROADMAP.md`.

## 6. Commit

Conventional Commits, imperative, ≤ 72 characters, body explaining why (section 10, step 8). Tests before or together
with the fix; cleanups (Boy Scout Rule) in their own commit. Re-run the checks of step 4 if code changed since. Add learnings to `docs/LEARNINGS.md` last,
after the final merge of `origin/main` (section 11), so that the end of the file does not conflict.

## 7. Pull request

Push the branch and open the pull request without asking (maintainer decision); never force-push.

```bash
git push -u origin HEAD
gh pr create --base main --title '<type>: <subject>' --body-file <body file>
```

- The title type is one of `feat fix perf refactor docs test build ci chore revert` (no `style`).
- Fill in every section of `.github/PULL_REQUEST_TEMPLATE.md`: `Closes #<n>` (or `Part of #<n>`), the review guide
  (where to start, what to check closely, what is mechanical), how the test failed before the change, which commands
  ran, what could not be tested, and each line of "Impact".
- Never approve the own pull request (8.1).
- Before pushing more commits later, check that the pull request was not merged meanwhile:
  `test "$(gh api repos/dheid/micropolis/pulls/<pr> --jq .merged)" = false && git push`.

