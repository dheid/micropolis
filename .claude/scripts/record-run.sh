# Sourced by gradle.sh and quick-check.sh: runs the calling script again with its output recorded in
# build/agent-logs/<time>-<process>.run, so that wait-run.sh can tell whether the run still lives, how
# it ended and what it printed, even after the tool moved it to the background.
# The scripts a recorded run calls are part of it and get no record of their own.
# shellcheck shell=bash
record_run() {
  [ -z "${MICROPOLIS_AGENT_RUN:-}" ] || return 0
  local script record status
  script="$(cd "$(dirname "$0")" && pwd)/$(basename "$0")"
  cd "$(dirname "$script")/../.." || exit 2
  mkdir -p build/agent-logs
  find build/agent-logs -name '*.run' -mtime +1 -delete
  record="build/agent-logs/$(date +%H%M%S)-$$.run"
  : >"$record"
  MICROPOLIS_AGENT_RUN=$record "$script" "$@" 2>&1 | tee -a "$record"
  status=${PIPESTATUS[0]}
  echo "EXIT $status" >>"$record"
  exit "$status"
}
