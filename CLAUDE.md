# CLAUDE.md

Alle Projektregeln für Agents sind in [AGENTS.md](AGENTS.md) zu finden; bitte lese sie und befolge diese.

## Temporary: local work without GitHub

Until this section is removed (maintainer decision, to save the time of pull requests and CI while nobody else works
on the project), it replaces step 9 of section 10 in AGENTS.md and the end of `/work-on-issue` and `/open-pr`:

- No `git push`, no pull request, no fetch or pull from `origin`. The base of every branch is the local `main`, so
  check at the start that your branch contains it (`git merge-base --is-ancestor main HEAD`) and rebase if not.
- A blocker of an issue counts as done when its commit is in the local `main` (`git log main --grep '#<n>'`), because
  issues stay open on GitHub and keep their label `blocked` until the maintainer pushes.
- Done means: the branch is rebased on `main` and squashed into one Conventional Commit whose body ends with
  `Closes #<n>`, and `./gradlew build --warning-mode=fail` is green on exactly that commit.
- Then the branch is merged in the main checkout (the first line of `git worktree list`) with
  `git merge --ff-only <branch>`, so the history stays linear. A subagent does not merge: it reports its branch, and
  the agent that started it merges one branch after another. If the merge fails because `main` moved: rebase, build
  again, merge again.
- Do not close issues, change labels or comment on GitHub.

All other rules of AGENTS.md stay in force.

@AGENTS.md
