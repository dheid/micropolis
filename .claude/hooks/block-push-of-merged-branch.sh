#!/usr/bin/env bash
# PreToolUse hook for Claude Code: refuses a `git push` of a branch whose pull request was already
# merged, because auto-merge deletes the branch and the push would recreate it on origin
# (AGENTS.md, section 10, step 9). Deleting a branch is let through. Without network or gh it lets
# the push through, because it must not block work.
set -uo pipefail

input=$(cat)
command=$(jq -r '.tool_input.command // empty' <<<"$input")
directory=$(jq -r '.cwd // empty' <<<"$input")
[[ "$command" =~ (^|[^[:alnum:]_-])git([[:space:]]+-C[[:space:]]+[^[:space:]]+)?[[:space:]]+push([[:space:]]|$) ]] || exit 0
[[ "$command" =~ [[:space:]](--delete|-d)([[:space:]]|$) ]] && exit 0
[[ -n "$directory" ]] && cd "$directory" 2>/dev/null

# The branch is the refspec after the remote, or the current branch without one.
read -ra words <<<"${command#*push}"
positional=()
for word in "${words[@]}"; do
  [[ "$word" =~ ^(\&\&|\|\||\;|\||\>|2\>) ]] && break
  [[ "$word" == -* ]] || positional+=("$word")
done
branch=${positional[1]:-$(git rev-parse --abbrev-ref HEAD 2>/dev/null)}
branch=${branch#+}
branch=${branch%%:*}
[[ -z "$branch" || "$branch" == HEAD ]] && branch=$(git rev-parse --abbrev-ref HEAD 2>/dev/null)
[[ -z "$branch" || "$branch" == HEAD || "$branch" == main ]] && exit 0

repository=$(git remote get-url origin 2>/dev/null | sed -E 's#^.*github\.com[:/]##; s#\.git$##')
[[ "$repository" == */* ]] || exit 0
owner=${repository%%/*}
pulls=$(gh api "repos/$repository/pulls?head=$owner:$branch&state=all" \
  --jq '[.[] | {number, state, merged: (.merged_at != null)}]' 2>/dev/null) || exit 0
open=$(jq '[.[] | select(.state == "open")] | length' <<<"$pulls")
merged=$(jq -r '[.[] | select(.merged) | "#\(.number)"] | join(", ")' <<<"$pulls")
[[ "$open" -eq 0 && -n "$merged" ]] || exit 0

jq -n --arg reason "The pull request $merged of branch $branch was already merged and its branch deleted; this push would recreate it on origin. Fetch main and start a new branch from origin/main (AGENTS.md, section 10, step 9)." \
  '{hookSpecificOutput: {hookEventName: "PreToolUse", permissionDecision: "deny", permissionDecisionReason: $reason}}'
