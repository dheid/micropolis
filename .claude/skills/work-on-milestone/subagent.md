# Brief for a subagent of a milestone run

You implement exactly one issue in your own worktree; the agent that started you merges it. The rules are in
[AGENTS.md](../../../AGENTS.md) and the steps in [/work-on-issue](../work-on-issue/SKILL.md), with these differences,
which also replace the sync with `origin/main` of [CLAUDE.md](../../../CLAUDE.md):

- **No push, no pull request, no fetch**, and nothing on GitHub: no comment, no label, no closing.
- **Base**: the milestone branch named in your prompt. Check it at the start
  (`git merge-base --is-ancestor <milestone branch> HEAD`) and rebase onto it if the check fails. Start every command
  with `cd <your worktree> &&`.
- **Red first** (5.4): run each new test before its production code exists and keep the line of the output that shows
  it failing for the expected reason; the report quotes it. A test that never was red is not accepted.
- **Shared files** that other issues extend too (lists of switches, the ResourceBundles): add next to the entries of the same
  topic, never at the end, where every other issue adds too, and reformat nothing, so that the rebase has no conflict.
- **`docs/LEARNINGS.md` stays untouched**; name learnings in the report instead, because every agent would add there.
- **Visible changes**: render what the player sees into pictures without a display (`ImageComposeScene`, the golden
  image tests show how) and name the files in the report. Say plainly that you did not see a GPU effect on a real
  display.
- **Done** means: rebased on the milestone branch, squashed into one Conventional Commit whose body ends with
  `Closes #<n>`, and the build of every changed module and of the modules that use an API you changed green on exactly
  that commit, judged by its exit code (all modules only for a build file or `module-info.java`; the agent that started
  you builds everything once at the end):

  ```bash
  .claude/scripts/gradle.sh :<module>:build :<module>:build --warning-mode=fail
  ```

  The tool moves it to the background after 3 minutes, whatever timeout you give, and nothing wakes you when it ends: call
  `.claude/scripts/wait-run.sh`, again as long as it says `RUNNING`. It prints the output of the build and exits with its
  status. Never use `sleep` or a loop of your own, never start the build a second time, and do not end your turn before
  you have the result. Do not merge.

  **If you write Python**, read [docs/PYTHON.md](../../../docs/PYTHON.md#write-it-right-at-once) first, so that the checks are green at the first run.
  **If you changed only Python scripts** (with or without Markdown), run no Java build: `.claude/scripts/python-check.sh` and the
  scripts you changed are the check, and `spotlessApply` only for Markdown (AGENTS.md, section 3, "No Java build for Python work").
  Run it once at the end and again only after a fix; until then only the test files of what you change, with `--no-cov`.

- **Report** in at most ten lines: branch and commit, changed files, the red line of each new test, the build command and
  its exit code, pictures, learnings, and what is open or was not checked.

