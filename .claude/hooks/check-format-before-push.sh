#!/usr/bin/env bash
# PreToolUse hook for Claude Code: runs `./gradlew spotlessCheck` and then `classes testClasses` before a
# `git push`, because CI fails the jobs "Quick check" and "Static analysis" on formatting drift and on
# compiler findings (Error Prone, NullAway) after a minute or more, while the checks take seconds here with
# a warm daemon and the build cache (AGENTS.md, section 3). The format check runs alone first, because the
# compile tasks apply the formatting locally and would hide the drift. Deleting a branch is let through, and
# so is a push without Gradle at hand, because the hook must not block work.
set -uo pipefail

input=$(cat)
command=$(jq -r '.tool_input.command // empty' <<<"$input")
directory=$(jq -r '.cwd // empty' <<<"$input")
[[ "$command" =~ (^|[^[:alnum:]_-])git([[:space:]]+-C[[:space:]]+[^[:space:]]+)?[[:space:]]+push([[:space:]]|$) ]] || exit 0
[[ "$command" =~ [[:space:]](--delete|-d)([[:space:]]|$) ]] && exit 0
[[ -z "$directory" ]] || cd "$directory" 2>/dev/null || exit 0
[[ -x ./gradlew ]] || exit 0

deny() {
  jq -n --arg reason "$1 $(tail -n 15 <<<"$2")" \
    '{hookSpecificOutput: {hookEventName: "PreToolUse", permissionDecision: "deny", permissionDecisionReason: $reason}}'
  exit 0
}

if ! output=$(./gradlew spotlessCheck --quiet --warning-mode=fail 2>&1); then
  deny "spotlessCheck fails, so CI would fail too. Run ./gradlew spotlessApply, commit the result and push again." "$output"
fi
if ! output=$(./gradlew classes testClasses --quiet --warning-mode=fail 2>&1); then
  # the compiler's own lines name file and finding; Gradle's summary at the end does not
  findings=$(grep -E '(error|warning):|^e: |^w: ' <<<"$output" | awk '!seen[$0]++' | head -n 15)
  [[ -n "$findings" ]] || findings=$(tail -n 15 <<<"$output")
  deny "The code does not compile without findings (javac, Error Prone, NullAway), so CI would fail too. Fix it, commit and push again." "$findings"
fi
exit 0
