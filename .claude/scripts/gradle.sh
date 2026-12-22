#!/usr/bin/env bash
# Runs Gradle for an agent: writes the whole output to a log file and prints only what decides the next
# step: findings of the compiler, PMD and SpotBugs, failed tests with their reason, missed coverage gates and
# other build errors, then the number of tests and, as the last line, the result with the log file.
# The exit status is the one of Gradle, but 4 if --tests matched no test, because such a build checked
# nothing. Do not filter the output again (.claude/hooks/block-filtered-gradle.sh refuses it).
# Usage: gradle.sh <arguments of ./gradlew>
set -uo pipefail
[ $# -gt 0 ] || { echo "usage: gradle.sh <arguments of ./gradlew>" >&2; exit 2; }
# shellcheck source=.claude/scripts/record-run.sh
source "$(dirname "${BASH_SOURCE[0]}")/record-run.sh"
record_run "$@"
cd "$(dirname "${BASH_SOURCE[0]}")/../.." || exit 2

# -q would hide which tasks ran, and with them the tests to count
arguments=()
for argument in "$@"; do
  case "$argument" in
    -q | --quiet) ;;
    *) arguments+=("$argument") ;;
  esac
done

# one log per run, because a background build may run next to another one
logs=build/agent-logs
mkdir -p "$logs"
find "$logs" -name '*.log' -mtime +1 -delete
log="$logs/$(date +%H%M%S)-$$.log"
./gradlew --console=plain "${arguments[@]}" >"$log" 2>&1
status=$?

# prints the first lines of its input and says how many it left out
limit() {
  awk -v max="$1" 'NR <= max { print } END { if (NR > max) print "... " NR - max " more lines in the log" }'
}

# findings as "file:line: message"; Gradle prints compiler errors twice, the second time indented
grep -E '\.(java|kts?):[0-9]+:|^[ew]: |^ *(error|warning): ' "$log" \
  | sed -E "s#(file://)?$PWD/##g; s#^ +##; s#[[:space:]]+# #g" | awk '!seen[$0]++' | limit 60

if [ "$status" -ne 0 ]; then
  grep -oE "Execution failed for task ':[a-z-]+:spotbugs[A-Za-z]+" "$log" | cut -d: -f2 | sort -u \
    | while read -r module; do cat "$module"/build/reports/spotbugs/*.txt; done | limit 40
  # a failed test up to the first line of its stack trace in our code
  awk '/^[^ ].* > .* FAILED$/ { test = 1; print; next }
    test && /^$/ { test = 0 }
    test && /^ +at / { if (/micropolisj/) { print; test = 0 } next }
    test { print }' "$log" | cut -c1-300 | limit 80
  # the tests that ran when the time limit of the task stopped them; Gradle calls them skipped
  if grep -q 'exceeded its configured timeout' "$log"; then
    grep -E '^[^ ].* > .* SKIPPED$' "$log" | sed 's/SKIPPED$/HUNG or skipped/' | limit 20
  fi
  awk '/^\* What went wrong:/ { cause = 1; next }
    /^\* Try:/ { cause = 0 }
    cause && NF' "$log" | sed -E 's#\.? See the report at:.*##' \
    | grep -vE 'A failure occurred while executing|\.(java|kts?):[0-9]+:|^ *\^|^ *(error|warning): |^ *[0-9]+ (error|warning)s?$' \
    | awk '!seen[$0]++' | cut -c1-300 | limit 40
fi

# --tests that match nothing do not fail the build (docs/BUILD.md), so say how many tests there were
counts=$(grep -oE '^> Task :[a-z-]+:(test|jvmTest|jarTest)\b' "$log" | cut -d: -f2,3 | sort -u \
  | while IFS=: read -r module task; do
    count=$(cat "$module/build/test-results/$task"/*.xml 2>/dev/null \
      | grep -oE '<testsuite [^>]* tests="[0-9]+"' | grep -oE '[0-9]+"$' | awk '{ sum += $1 } END { print sum + 0 }')
    [ "$count" -eq 0 ] || echo "$module:$task: $count tests"
  done)
[ -z "$counts" ] || echo "$counts"
result=FAILED
if [ "$status" -eq 0 ]; then
  result=SUCCESSFUL
  [[ " ${arguments[*]} " != *" --tests"* || -n "$counts" ]] || { result="NO TEST MATCHED --tests"; status=4; }
fi
echo "RESULT: $result, exit=$status, log: $log"
exit "$status"
