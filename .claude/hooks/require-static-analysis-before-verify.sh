#!/usr/bin/env bash
# PreToolUse hook for Claude Code: refuses a `verify` that does not run the static analysis first,
# because Maven runs PMD and SpotBugs after all tests, so a finding costs a whole second run
# (AGENTS.md, section 3).
set -uo pipefail

command=$(jq -r '.tool_input.command // empty')
# only an invocation of Maven, not a mention of one in a text
start='(^|[;&|(]|timeout[[:space:]]+[0-9]+[smh]?)[[:space:]]*'
maven='(\./)?mvn[dw]?[[:space:]]+([^;&|]*[[:space:]])?'
verify="${start}${maven}verify([[:space:]]|$)"
grep -Eq "$verify" <<<"$command" || exit 0
grep -Eq 'pmd:check|-Dpmd\.skip|-DskipTests|-Dmaven\.test\.skip' <<<"$command" && exit 0

jq -n --arg reason "Maven runs PMD and SpotBugs only after the tests. Run the analysis first, with the same -pl and -am: mvnd -B test-compile pmd:check spotbugs:check && mvnd -B verify (AGENTS.md, section 3)." \
  '{hookSpecificOutput: {hookEventName: "PreToolUse", permissionDecision: "deny", permissionDecisionReason: $reason}}'
