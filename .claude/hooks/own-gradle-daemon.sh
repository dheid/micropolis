#!/usr/bin/env bash
# SessionStart hook for Claude Code: every Bash command of the session first sources
# .claude/scripts/own-gradle-daemon.sh, so that each checkout keeps its warm Gradle daemon. It is sourced by
# each command instead of once, because subagents share the environment but work in worktrees of their own.
set -uo pipefail

script="${CLAUDE_PROJECT_DIR:-}/.claude/scripts/own-gradle-daemon.sh"
[[ -n "${CLAUDE_ENV_FILE:-}" && -r "$script" ]] || exit 0
printf '[ ! -r %q ] || . %q\n' "$script" "$script" >>"$CLAUDE_ENV_FILE"
