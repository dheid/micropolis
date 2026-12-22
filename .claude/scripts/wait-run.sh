#!/usr/bin/env bash
# Waits for the run of gradle.sh or quick-check.sh of this checkout, for example after the tool moved it
# to the background, and proves its state instead of guessing it. Call it again while it says RUNNING.
#   finished  prints the output of the run and exits with its status
#   RUNNING   exit status 124, with the age of the last output of Gradle and its last line
#   DIED      exit status 3: the process is gone without a result, so start the run again
# The limit is below the 180 seconds after which the tool moves a command of a subagent to the background.
# Usage: wait-run.sh [seconds to wait, 170 by default; 0 only reports]
set -uo pipefail
limit="${1:-170}"
[[ "$limit" =~ ^[0-9]+$ ]] || { echo "usage: wait-run.sh [seconds]" >&2; exit 2; }
cd "$(dirname "${BASH_SOURCE[0]}")/../.." || exit 2
logs=build/agent-logs

ended() { tail -n 1 "$1" | grep -qE '^EXIT [0-9]+$'; }
alive() {
  local process="${1##*-}"
  kill -0 "${process%.run}" 2>/dev/null
}
newest() { find "$logs" -name "$1" -exec ls -t {} + 2>/dev/null; }

# the run that still lives, otherwise the last one
run=""
while IFS= read -r candidate; do
  [ -n "$run" ] || run=$candidate
  if ! ended "$candidate" && alive "$candidate"; then
    run=$candidate
    break
  fi
done < <(newest '*.run')
[ -n "$run" ] || { echo "NO RUN of gradle.sh or quick-check.sh in this checkout"; exit 2; }

deadline=$((SECONDS + limit))
while ! ended "$run" && alive "$run" && [ "$SECONDS" -lt "$deadline" ]; do
  sleep 1
done

if ended "$run"; then
  sed '$d' "$run"
  status=$(tail -n 1 "$run" | cut -d' ' -f2)
  echo "FINISHED: exit=$status, output: $run"
  exit "$status"
fi
if ! alive "$run"; then
  echo "DIED: the process of $run is gone without a result, start the run again"
  exit 3
fi
log=$(newest '*.log' | head -n 1)
if [ -n "$log" ]; then
  changed=$(stat -c %Y "$log" 2>/dev/null || stat -f %m "$log")
  echo "RUNNING at $(date +%T): last output of Gradle $(($(date +%s) - changed)) s ago: $(grep -v '^$' "$log" | tail -n 1 | cut -c1-200)"
fi
echo "RUNNING: $run has no result yet, call wait-run.sh again"
exit 124
