Work through all open issues of a GitHub milestone of dheid/micropolis as the coordinating agent: subagents implement
one issue each in a worktree, you merge them one after another into one milestone branch and open one pull request at
the end. Use when asked to work through, implement or finish a milestone; the argument is the milestone number.

<!-- No YAML front matter: Spotless' Markdown formatter (flexmark) breaks it, so Claude Code takes the name from the
directory and the description from the first paragraph. -->

# Work on a milestone

Milestone: `$ARGUMENTS`. You coordinate and review; subagents write the code. The rules are in
[AGENTS.md](../../../AGENTS.md); this skill replaces step 9 of its section 10 and the sync with `origin/main` of
[CLAUDE.md](../../../CLAUDE.md) until the pull request at the end. What a subagent has to do is in
[subagent.md](subagent.md), in the repository, so that it survives a cleared scratchpad.

## 1. Start

Run in the main checkout (the first line of `git worktree list`), not in a worktree, because you merge there.

```bash
git status --short                                   # must be empty, otherwise stop and report
git fetch -q origin main && git switch main && git pull --ff-only origin main
git switch -c milestone/<number>-<short-name>        # the milestone branch; `main` stays equal to `origin/main`
gh api 'repos/dheid/micropolis/issues?milestone=<number>&state=open&per_page=100' \
  --jq '.[] | "#\(.number) \(.title) | \([.labels[].name] | join(","))"'
```

Read every issue with its comments. The maintainer does not use the main checkout while you run.

## 2. Ask before the first agent starts

Collect what the issues leave open and what would cause rework if decided later: values marked as a proposal
(balancing, limits, defaults), what happens to existing cities, saves and settings, which mode or scenario gets a
change, and how something visible should look. Ask the maintainer all of it in **one** list, each question with your
recommendation, and wait for the answers; start meanwhile only issues no question touches. Reason: in the milestone
before, such decisions arrived one by one and the same code was changed three times.

## 3. Plan

- Dependencies are in the section `### Blocked by` of an issue and in sentences like "after #n", also to issues outside
  the milestone. A blocker is done when its issue is closed on GitHub or its commit is in the milestone branch
  (`git log main..HEAD --grep '#<n>'`); the label `blocked` alone says nothing.
- Estimate which files each issue changes. Two issues that change the same files never run at the same time; put them
  in the same lane, one after the other. Files many issues only add to (a list of switches, the ResourceBundles):
  agents add next to the entries of the same topic, not at the end, and reformat nothing.
- Skip an issue that needs a decision you did not get, whose blocker outside the milestone is open, or that only
  collects other issues; name it with the reason at the end.
- Show the plan (lanes, order, skipped issues) and start without asking again. The state of the run is the history of
  the milestone branch, so it needs no file.

## 4. Run

- **At most two subagents at a time** (maintainer decision): eight parallel builds drove the machine to a load of 30,
  with test timeouts, repeated builds and a wrong merge. Do not wait for the load to drop; just never start a third.
- **Split an issue that spans several layers** (output, logic, settings) into parts that are merged one after another: in
  milestone 40 a single agent changed 164 files in 45 minutes, while most others needed 5 to 15.
- One issue per subagent, `isolation: "worktree"`, and `model` and `effort` set explicitly from the labels `model:` and
  `effort:` of the issue.
- The prompt names the issue, the milestone branch, the answers of the maintainer that concern the issue and tells the
  agent to rebase onto the milestone branch first and only then to read and follow
  `.claude/skills/work-on-milestone/subagent.md` and the rules in AGENTS.md again, because its worktree starts at `main`
  and shows the rules without the changes of this milestone. Name rules that changed during the run in the prompt, and send
  them to the agents that already run.

## 5. Merge

One branch after another, in the main checkout:

1. The report must quote the failing output of each new test before its code existed (5.4). Without it send the agent
   back.
2. Read the diff against the "Done when" list of the issue; the report is no proof. No golden image of the classic
   look may change, and nothing outside the issue.
3. Run the build of the changed modules (and of those that use a changed API) yourself in the worktree of the agent and
   judge it by the exit code alone, never by the report or by words in the output. The tree is the one the agent built,
   so the build cache answers quickly; the build of all modules runs once, at the end (step 7). A branch that changes only
   Python scripts gets `.claude/scripts/python-check.sh` instead, no Java build (AGENTS.md, section 3):

   ```bash
   cd <worktree> && .claude/scripts/gradle.sh :<module>:build :<module>:build --warning-mode=fail
   ```
4. `git merge --ff-only <branch>`. If it fails because the milestone branch moved, send the agent back with
   `SendMessage`: rebase, build, report again.
5. Start the next issue of the plan that became free.

An agent that fails twice on the same issue: leave the issue, go on with the others and report it.

## 6. What the player sees

Skiko gets no OpenGL context under Xvfb, so no agent sees a GPU effect as the maintainer does; nearly every optical
defect of the milestone before was found by the maintainer. For every issue that changes what the player sees, send
the pictures the subagent rendered to the maintainer right after the merge and go on. Collect the observations that
come back and hand them to **one** agent per batch, not one agent and one full build per observation.

## 7. Finish

1. Add the learnings the agents reported to `docs/LEARNINGS.md` in a commit of their own (section 11).
2. Run `.claude/scripts/gradle.sh build --warning-mode=fail` once on the finished branch, judged by its exit code.
3. Open the pull request with [/open-pr](../open-pr/SKILL.md); its body has one `Closes #<n>` line per merged issue,
   because the squash merge keeps only the body.
4. Report: merged issues with their commit, skipped ones with the reason, open questions, and what nobody looked at.

