# CLAUDE.md

Alle Projektregeln für Agents sind in [AGENTS.md](AGENTS.md) zu finden; bitte lese sie und befolge diese.

## Before every task: sync with origin/main

Before starting any work (before reading code, editing, or answering a question about the repository), fetch and update to the latest `origin/main`:

```bash
git fetch origin main
git switch main            # if not already on main and the working tree is clean
git pull --ff-only origin main
```

If the working tree has uncommitted changes or the local branch cannot be fast-forwarded, do not overwrite anything: report the situation to the user first.

Exception: during a milestone run (`/work-on-milestone`) the coordinating agent and its subagents stay on their branches and follow that skill instead, because the issues of a milestone are merged locally and reach `origin` in one pull request.

@AGENTS.md
