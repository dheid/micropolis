Triage a GitHub issue of dheid/micropolis, or open a new one, with the labels and milestone the project requires
(priority, size, model, effort, area, milestone). Use when asked to triage, label, estimate or open an issue for this
repository; the argument is an issue number or the description of a new issue.

<!-- No YAML front matter: Spotless' Markdown formatter (flexmark) breaks it, so Claude Code takes the name from the
directory and the description from the first paragraph. -->

# Triage an issue

Target: `$ARGUMENTS` – an issue number to triage, or the description of a new issue to open.

The rules are in [CONTRIBUTING.md section 1](../../../CONTRIBUTING.md#1-start-with-an-issue) and the `model:`/`effort:`
table in [AGENTS.md section 10](../../../AGENTS.md#10-agent-workflow). Read both before the first triage of a
session; this skill only gives the procedure.

## 1. Read

Use the REST API:

```bash
gh api repos/dheid/micropolis/issues/<n> --jq '{title, state, labels: [.labels[].name], milestone: .milestone.title, body}'
gh api repos/dheid/micropolis/issues/<n>/comments --jq '.[] | {user: .user.login, body}'
gh api repos/dheid/micropolis/milestones --jq '.[] | "\(.number) \(.title)"'
```

For a new issue, search for duplicates first and link related issues instead of repeating them:

```bash
gh api -X GET search/issues -f q='repo:dheid/micropolis is:issue <keywords>' --jq '.items[] | "#\(.number) [\(.state)] \(.title)"'
```

Look at the code the issue touches (Grep, a few lines) before estimating, because a size guessed from the title alone
is often wrong.

Check that the "State" section and the open checkboxes still match `main`: `git log --oneline -5 -- <path>` of each class
and file the issue names, and `gh pr list --search "<n> in:body" --state all` for pull requests that mention it. A step
that a merged pull request already did is ticked off in the issue (with the pull request), because an agent that starts
from a stale list redoes finished work (#922 asked for the timer-free design that #1041 had merged).

On Windows PowerShell, quote `gh` arguments for the shell: `--jq` expressions with `|` or `\(...)` break there. Read
with `--json <fields> | ConvertFrom-Json` and filter with `Where-Object` instead.

## 2. Decide

Exactly one of each, every time:

- `priority: P0`–`P3` (P0 = players are blocked)
- `size: XXS`–`XXL` (effort; if unsure, estimate and say so in a comment)
- `model: haiku|sonnet|opus` and `effort: low|medium|high|xhigh` – the setup a Claude session for this issue should
  start with. Rough guide: mechanical, local change → haiku/low; ordinary feature or fix → sonnet/medium; design,
  architecture, save format, simulation results or other high risk → opus/high, xhigh for the largest of those.
- one milestone (`Engine and architecture`, `Usability and accessibility`, `Graphics and sound` …)

And where they apply: one `area: …` label, `bug`/`enhancement`/`documentation`, `area: checks` (adds an automatic
build check), `bug prevention` (prevents or finds defects early), `original parity` (feature or look of the original
still missing), `good first issue`.

`model: haiku` with `effort: low` needs an issue that names the files, gives numbered steps, checkable acceptance
criteria and the verifying command (the headings of `.github/ISSUE_TEMPLATE/task.yml`). If one of them is missing and
you can find it in the code, add it in a comment on the issue; otherwise choose a larger model.

## 3. Confirm and apply

Show the proposal as one short table (label, value, one-line reason) and apply it after the user's OK, unless the
request already said to apply it. Labels and milestones are visible to everyone.

```bash
gh api -X POST repos/dheid/micropolis/issues/<n>/labels -f 'labels[]=priority: P2' -f 'labels[]=size: S' \
  -f 'labels[]=model: sonnet' -f 'labels[]=effort: medium' -f 'labels[]=area: testing'
gh api -X PATCH repos/dheid/micropolis/issues/<n> -F milestone=<milestone number>
```

To replace a wrong label of a group, remove it first (`gh api -X DELETE
"repos/dheid/micropolis/issues/<n>/labels/<url-encoded name>"`), so each group keeps exactly one.

A new issue is written in English and uses the headings of a form in `.github/ISSUE_TEMPLATE/` as `###` headings:
`task.yml` for code work (Goal, Steps, Done when, Tests and checks, Out of scope, Context and links, Does it touch any
of these?), `bug_report.yml` for a defect seen in the game. Create it with labels and milestone in one call:

```bash
gh api repos/dheid/micropolis/issues -f title='<title>' -F body=@<body file> \
  -f 'labels[]=…' -F milestone=<milestone number> --jq .html_url
```

## 4. Check

Read the labels back and confirm that each required group has exactly one entry and the milestone is set:

```bash
gh api repos/dheid/micropolis/issues/<n> --jq '[.labels[].name], .milestone.title'
```

To triage a whole milestone against the code, download the open issues once, list the files and classes they name that the code
lacks, edit the bodies as files and send back only the changed ones (`.claude/scripts/issues-sync.sh`, usage in its header).
