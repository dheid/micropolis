#!/usr/bin/env bash
# PreToolUse hook for Claude Code: refuses to pipe the output of gradle.sh, quick-check.sh or wait-run.sh into
# another command. They print only what decides the next step, so a filter hides the reason of a failure, and the
# status of the pipe is the one of the filter, so a red build looks green (AGENTS.md, section 3). The rule alone
# did not help: about half of the runs of the first day were filtered.
# Text in quotes and here-documents is no command, and reading the scripts themselves is let through.
set -uo pipefail

jq '
  (.tool_input.command // "")
  | gsub("\\\\\n"; " ")
  | gsub("<<-?[ \t]*[\"'"'"']?(?<end>\\w+)[\"'"'"']?[^\n]*\n(?:[^\n]*\n)*?[ \t]*\\k<end>(?=\n|$)"; "")
  | gsub("'"'"'[^'"'"']*'"'"'|\"(?:\\\\.|[^\"\\\\])*\""; "Q")
  | gsub("[0-9]?>&[0-9]"; "")
  | if test("(?:^|[;&|(!{\n])\\s*(?:(?:if|then|do|else|time|env|bash|sh|timeout\\s+\\S+|\\w+=\\S*)\\s+)*\\S*(?:gradle|quick-check|wait-run)\\.sh(?:\\s[^;&|\n]*)?\\|(?!\\|)")
    then {hookSpecificOutput: {hookEventName: "PreToolUse", permissionDecision: "deny", permissionDecisionReason:
      "Run gradle.sh, quick-check.sh and wait-run.sh without a pipe: they already print only the findings, the failed tests and the result, a filter hides the reason of a failure, and the exit status would be the one of the filter. For more, read the log file named in the RESULT line (AGENTS.md, section 3)."}}
    else empty end' 2>/dev/null || true
