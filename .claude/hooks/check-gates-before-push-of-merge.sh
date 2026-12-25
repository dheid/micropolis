#!/usr/bin/env bash
# PreToolUse hook for Claude Code: before a `git push` whose HEAD is a merge commit, runs the two gates that a
# merge of main breaks most often and that no module build of the other side catches: the package size rule
# (PackageStructureTest, all modules together) and the coverage gate of the window module, which sits at its
# measured ratio (docs/LEARNINGS.md). It takes about a minute instead of the full build, and only merges
# run it, because other commits were checked by the build of their module. Deleting a branch is let through,
# and so is a push without Gradle at hand, because the hook must not block work.
set -uo pipefail

input=$(cat)
command=$(jq -r '.tool_input.command // empty' <<<"$input")
directory=$(jq -r '.cwd // empty' <<<"$input")
[[ "$command" =~ (^|[^[:alnum:]_-])git([[:space:]]+-C[[:space:]]+[^[:space:]]+)?[[:space:]]+push([[:space:]]|$) ]] || exit 0
[[ "$command" =~ [[:space:]](--delete|-d)([[:space:]]|$) ]] && exit 0
[[ -z "$directory" ]] || cd "$directory" 2>/dev/null || exit 0
[[ -x ./gradlew ]] || exit 0
# a merge commit has a second parent
git rev-parse --verify --quiet 'HEAD^2' >/dev/null || exit 0
# a merge that changes only files the build does not read needs no check (AGENTS.md, section 10, step 7)
git diff --name-only 'HEAD^1' HEAD | grep -qvE '(\.md$|\.py$|^docs/|^\.claude/|^\.github/|^score-server/([^/]+/|[^/]*\.(php|sh)$|\.[^/]+$))' || exit 0
# hooks do not get the environment of the Bash commands, so they would start another daemon
# shellcheck source=/dev/null
[[ ! -r .claude/scripts/own-gradle-daemon.sh ]] || . .claude/scripts/own-gradle-daemon.sh

if output=$(./gradlew -q --warning-mode=fail :micropolis-distribution:test --tests PackageStructureTest \
  :micropolis-presentation-window:jacocoTestCoverageVerification 2>&1); then
  exit 0
fi

jq -n --arg reason "A gate that merges of main break fails (package size or the coverage of the window module), so CI would fail too. Fix it, commit and push again. $(tail -n 15 <<<"$output")" \
  '{hookSpecificOutput: {hookEventName: "PreToolUse", permissionDecision: "deny", permissionDecisionReason: $reason}}'
