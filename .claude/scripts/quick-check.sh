#!/usr/bin/env bash
# Early feedback for one module: static analysis first, then the coverage gate, and the findings
# of PMD as "file:line rule" instead of a failed-task message. Usage: quick-check.sh <module> [--tests <pattern>]
set -uo pipefail
module="${1:?usage: quick-check.sh <module> [--tests <pattern>]}"
shift
./gradlew -p "$module" pmdMain pmdTest spotbugsMain --continue -q 2>&1 | grep -E 'error:|warning:' | head -20
for report in "$module"/build/reports/pmd/main.xml "$module"/build/reports/pmd/test.xml; do
  [ -f "$report" ] || continue
  rg -o '<file name="[^"]*"|<violation[^>]*rule="[^"]*"' "$report" \
    | sed -E 's#<file name=".*/##; s#<violation beginline="([0-9]+)".*rule="([^"]+)"#  line \1 \2#' \
    | awk '/^[A-Za-z].*"$/ {file=$0; next} {print file ":" $0}'
done
# a coverage gate only means something after all tests of the module ran
gate=jacocoTestCoverageVerification
[ $# -gt 0 ] && gate=
./gradlew -p "$module" test "$@" $gate --continue 2>&1 \
  | grep -E 'FAILED|Rule violated|BUILD' | head -20
