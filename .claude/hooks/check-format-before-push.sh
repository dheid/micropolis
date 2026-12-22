#!/usr/bin/env bash
# PreToolUse hook for Claude Code: runs the checks of the Git pre-push hook (.githooks/pre-push: formatting,
# then compiling with Error Prone and NullAway) before a `git push`, because CI fails on them after a minute
# or more, while they take seconds here (AGENTS.md, section 3). When that hook is installed
# (.githooks/install.sh), Git runs it on the push anyway, so this one steps aside instead of checking twice.
# Deleting a branch is let through, and so is a push without the script, because the hook must not block work.
set -uo pipefail

input=$(cat)
command=$(jq -r '.tool_input.command // empty' <<<"$input")
directory=$(jq -r '.cwd // empty' <<<"$input")
[[ "$command" =~ (^|[^[:alnum:]_-])git([[:space:]]+-C[[:space:]]+[^[:space:]]+)?[[:space:]]+push([[:space:]]|$) ]] || exit 0
[[ "$command" =~ [[:space:]](--delete|-d)([[:space:]]|$) ]] && exit 0
[[ -z "$directory" ]] || cd "$directory" 2>/dev/null || exit 0
cd "$(git rev-parse --show-toplevel 2>/dev/null)" 2>/dev/null || exit 0
[[ -x .githooks/pre-push ]] || exit 0
# hooks do not get the environment of the Bash commands, so they would start another daemon
# shellcheck source=/dev/null
[[ ! -r .claude/scripts/own-gradle-daemon.sh ]] || . .claude/scripts/own-gradle-daemon.sh
grep -qs 'installed by .githooks/install.sh' "$(git rev-parse --git-common-dir)/hooks/pre-push" && exit 0

if output=$(.githooks/pre-push </dev/null 2>&1); then
  exit 0
fi
jq -n --arg reason "$output" \
  '{hookSpecificOutput: {hookEventName: "PreToolUse", permissionDecision: "deny", permissionDecisionReason: $reason}}'
