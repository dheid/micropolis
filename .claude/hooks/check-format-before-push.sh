#!/usr/bin/env bash
# PreToolUse hook for Claude Code: runs `./gradlew spotlessCheck` before a `git push`, because CI fails
# the job "Static analysis" on formatting drift after minutes of compiling, while the check takes a few
# seconds here (AGENTS.md, section 3). Deleting a branch is let through, and so is a push without
# Gradle at hand, because the hook must not block work.
set -uo pipefail

input=$(cat)
command=$(jq -r '.tool_input.command // empty' <<<"$input")
directory=$(jq -r '.cwd // empty' <<<"$input")
[[ "$command" =~ (^|[^[:alnum:]_-])git([[:space:]]+-C[[:space:]]+[^[:space:]]+)?[[:space:]]+push([[:space:]]|$) ]] || exit 0
[[ "$command" =~ [[:space:]](--delete|-d)([[:space:]]|$) ]] && exit 0
[[ -z "$directory" ]] || cd "$directory" 2>/dev/null || exit 0
[[ -x ./gradlew ]] || exit 0

if output=$(./gradlew spotlessCheck --quiet --warning-mode=fail 2>&1); then
  exit 0
fi

jq -n --arg reason "spotlessCheck fails, so CI would fail too. Run ./gradlew spotlessApply, commit the result and push again. $(tail -n 15 <<<"$output")" \
  '{hookSpecificOutput: {hookEventName: "PreToolUse", permissionDecision: "deny", permissionDecisionReason: $reason}}'
