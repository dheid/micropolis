# Supply chain and the OpenSSF Scorecard

The binding rules for every change to `.github/`, the Gradle plugins, `packaging/` or the release configuration;
[AGENTS.md](../AGENTS.md) section 8.1 points here and lists the ones broken most easily.

Goal: **10/10** in the [OpenSSF Scorecard](https://scorecard.dev/viewer/?uri=github.com/dheid/micropolis)
(plan and open work: milestone "OpenSSF Scorecard 10/10"; 7.3 on 2026-12-12, with Code-Review, CII-Best-Practices,
Signed-Releases, Fuzzing and Branch-Protection still low). Every rule below protects one Scorecard check; **a change
must never lower the score.** Look at the current result before and after touching CI, build, packaging or release
files:

```bash
curl -s https://api.securityscorecards.dev/projects/github.com/dheid/micropolis \
  | python3 -c "import sys,json;d=json.load(sys.stdin);print(d['score']);[print(c['score'],c['name'],c['reason']) for c in d['checks']]"
```

- **Token-Permissions**: Each workflow starts with top-level `permissions: contents: read` (or `{}`). Grant write
  scopes **per job**, only the scopes that job needs. Never `write-all`, never write permissions at top level.
- **Pinned-Dependencies**: Pin every `uses:` (first- and third-party) to the full 40-character commit SHA with the
  version as trailing comment: `uses: actions/checkout@<sha> # v7.0.1`. Look the SHA up with `gh api
  repos/OWNER/REPO/commits/TAG --jq .sha`. No `curl \
- **Dangerous-Workflow**: No `pull_request_target`/`workflow_run` workflow that checks out or runs pull request code.
  Never put `${{ github.event.* }}` values (titles, branch names, comment text) into `run:` – pass them through
  `env:`.
- **SAST**: CodeQL stays a required check, without workflow path filters: pull requests skip the analysis steps of a
  language whose sources or build did not change (`relevant` patterns in `codeql.yml`; extend them with new kinds of
  sources), pushes to `main` and the weekly run always analyze. Do not add the ruleset rule "Require code scanning
  results" again: it blocks pull requests whose analysis was skipped. Fix alerts; dismiss only under AGENTS.md 5.3b,
  with a written reason; never delete the workflow to get green.
- **Vulnerabilities**: No dependency with a known vulnerability (`dependency-review` blocks it, fed for Gradle by `dependency-submission*.yml`; `osv-scanner.yml`
  checks the `gradle.lockfile`s weekly). Handle Dependabot **security** PRs before anything else.
- **Binary-Artifacts**: Never commit compiled or opaque binaries (`.jar`, `.class`, `.exe`, `.dll`, `.so`, archives,
  installers). The only
  exception is `gradle/wrapper/gradle-wrapper.jar` ([BUILD.md](BUILD.md)):
  Scorecard accepts it because `gradle/actions/setup-gradle` validates it in CI. Images and sounds are fine.
- **Security-Policy**: Keep `SECURITY.md` accurate (contact, supported versions, automated checks).
- **License**: `LICENSE` stays untouched; new files must be GPL-3.0 compatible.
- **Dependency-Update-Tool**: Keep `.github/dependabot.yml` covering Gradle (the root and `build-logic/`), GitHub Actions and the npm packages of `website/`
  (commit `website/package-lock.json`, install with `npm ci`).
- **CI-Tests**: Every pull request that changes code is built and tested on Linux, Windows and macOS (macOS on the maintainer's MacBook while it is online, see docs/BUILD.md, "Own runner"); never merge with CI red.
- **Branch-Protection**: Everything reaches `main` through a pull request. Never push to `main`, never bypass or
  weaken the ruleset (pull request with resolved threads, required checks, linear history, no
  force pushes or deletion). If a required check is renamed, update the ruleset in the same change and tell the
  maintainer (it requires `Build (<os>-latest)`, `Static analysis`, `Android check`, `semantic-title` and `Analyze (…)`).
  Approvals (at least one, stale ones dismissed, last push and code owner required) follow once a second reviewer
  exists (#85), because they block a single maintainer. Scorecard needs the secret `SCORECARD_TOKEN` (fine-grained
  token, read-only *Administration*) to see the whole ruleset.
- **Code-Review**: Agents never approve a pull request and never merge one themselves. While the project has one
  maintainer, no approval is required (#85): a pull request of the maintainer, written with agents or not, is merged by
  GitHub (auto-merge, switched on only when the maintainer asks) once the required checks are green and every thread is
  resolved, and CodeRabbit and Copilot comment on it. A pull request of anyone else is reviewed by the maintainer
  before it is merged. Once a second reviewer exists, each change is reviewed by a human other than its author. Keep
  `.github/CODEOWNERS` current.
- **Signed-Releases**: Releases are built **only** by the release workflow (release-please → Package). Signatures and
  provenance files are attached to the release; never upload hand-built artifacts and never edit a published release.
- **Fuzzing**: Every new parser of external data (city files, future formats) gets a Jazzer `@FuzzTest` next to its
  unit tests.
- **CII-Best-Practices**: Keep README, CONTRIBUTING, SECURITY and the test/CI setup truthful; they back the answers of
  the OpenSSF Best Practices badge; its proposed answers are in `.bestpractices.json`, which the badge site reads from the
  repository root, so update it when an answer changes.
- **Maintained, Contributors**: Triage issues, keep `good first issue` / `help wanted` labels meaningful, answer
  contributors – activity and community are scored.

Workflow hygiene:

- Never "optimize" or restructure workflows wholesale. Review workflow diffs line by line: a bulk cleanup once
  reverted `release.yml` to the old trigger and silently disabled release-please.
- New action or tool → justify it in the PR, pin it, and set minimal permissions in the same change.
- **Minimize pipeline run times – this is a standing goal, not a one-off.** Every change to a workflow, the
  build or the test suite must keep the wall-clock time of the pull-request pipeline equal or lower, and
  the Boy Scout Rule (AGENTS.md 5.5) applies: if you see a slow or redundant step, speed it up. Concretely: run independent
  jobs in parallel, avoid duplicate work across jobs and OSes, keep tests fast and free of sleeps, build
  only what a job needs, and fail early. Check the run time of the affected workflows before and after
  (`gh run list --workflow <file> --json databaseId,createdAt,updatedAt`) and report it in the PR.
- Keep pipelines cheap: set up JDK and caches only through the composite action `.github/actions/setup-java-gradle`,
  whose dependency cache keeps a build change from downloading everything again (Maven Central rate-limits with
  HTTP 429); `cache-warm.yml` fills the caches that pull requests read. Cancel superseded runs of pull requests
  (`concurrency`; a run of `build.yml` on `main` finishes, because it fills the game cache), set `timeout-minutes`, run coverage/formatting once (Linux) and skip tests in release builds that
  already passed in the PR.
- Never put `paths`/`paths-ignore` or a job-level `if` on a **required** check – a skipped matrix job reports an
  unexpanded name and blocks merging forever, and a skipped job counts as passed. Skip work with step conditions instead
  (as `build.yml` does for changes without code, `detect-code-change`). The one exception is a required job that only collects
  the results of the jobs it `needs`, such as `Build (windows-latest)`: without `always()` it would be skipped, and
  so pass, when one of them fails or the run is cancelled, so its `if` may hold `always()` and the event it runs for, and
  it fails unless all of them succeeded (maintainer decision, 2026-12-17).
- Secrets only as repository secrets or, for a job that deploys, as secrets of an environment that only `main` may deploy
  to (`apt-repository`); never echoed, never available to pull requests from forks.
- release-please: the version lives in `gradle.properties`, between the `x-release-please-start-version` and
  `-end` comments, and the `generic` updater in `release-please-config.json` finds it there. After touching the
  config or those comments, check that the release PR changes `gradle.properties`.
- Releases stay drafts until the `sign` job of `package.yml` has attached the signatures and publishes them, because
  immutable releases accept no later uploads – attach new release files before that job.

