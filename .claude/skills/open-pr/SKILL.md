# Open a pull request

Push the current branch of dheid/micropolis, open the pull request with the filled-in template, bind it and switch on
Auto-fix and Auto-merge (maintainer decision for this project). Use when the user asks for a pull request or says
"create PR"; the rules are in [AGENTS.md](../../../AGENTS.md) section 10, steps 8 and 9.

## 1. Check

```bash
git status --short                                  # nothing uncommitted (commit first, section 10 step 7)
git fetch -q origin main && git log --oneline HEAD..origin/main | head   # main moved? merge it only if needed
gh pr list -R dheid/micropolis --head "$(git branch --show-current)" --json url,number,isDraft
```

- A pull request for the branch exists: push the new commits, report its URL and stop (leave draft state as it is).
- Before a push check that an earlier pull request of the branch was not merged meanwhile (AGENTS.md section 10,
  step 9).

## 2. Write the body

Copy `.github/PULL_REQUEST_TEMPLATE.md` to the scratchpad, fill in every section, delete the HTML hints and tick only what is true. Without an issue write `None` in the `Closes #` line (the PR number is not known yet, never guess it). Say honestly what was not run
or not tested. The title is `<type>: <subject>` with a type from `feat fix perf refactor docs test build ci chore
revert`, at most 72 characters.

## 3. Push and open

Push without asking (maintainer decision), never force-push. Never as a draft (maintainer
decision), always against `main`.

```bash
git push -q -u origin HEAD
gh pr create -R dheid/micropolis --base main --title '<type>: <subject>' --body-file <filled template>
```

## 4. Bind and switch on the automation

1. `mcp__ccd_pr__get_status`; if it does not report the pull request, `mcp__ccd_pr__bind_pr` with its URL.
2. `mcp__ccd_pr__set_monitor` and `mcp__ccd_pr__set_auto_merge` in one message (both need the `url` of the pull request):
   `set_monitor` with `auto_fix: true` and `url`, and `set_auto_merge` with `enabled: true`, `merge_method: squash` and `url`; it merges only once the checks are green.
3. Do the whole sequence (commit, push, `gh pr create`, bind, switch on) in one go without reporting in between.
4. Never approve or merge the pull request yourself (AGENTS.md 8.1). Do not poll CI: the app wakes the session.

Report the URL in a `<pr-created>` tag on its own line.
