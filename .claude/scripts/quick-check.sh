#!/usr/bin/env bash
# Early feedback for one module: static analysis first, then the coverage gate, and the findings
# of PMD as "file:line rule" instead of a failed-task message. With --arch, the architecture tests
# of the distribution module run afterwards, which see packages, cycles and module rules of all
# modules. Usage: quick-check.sh <module> [--arch] [--tests <pattern>]
set -uo pipefail
module="${1:?usage: quick-check.sh <module> [--arch] [--tests <pattern>]}"
shift
architecture=false
if [ "${1:-}" = "--arch" ]; then
  architecture=true
  shift
fi
# the Kotlin module has no PMD, SpotBugs or test task: build runs all it has
if [ "$module" = micropolis-presentation-compose ]; then
  ./gradlew -p "$module" build 2>&1 | grep -E '^e:|^w:|FAILED|Rule violated|BUILD' | head -20
  exit "${PIPESTATUS[0]}"
fi
./gradlew -p "$module" pmdMain pmdTest spotbugsMain --continue -q 2>&1 \
  | grep -E 'error:|warning:|SpotBugs rule violations|FAILED' | head -20
# the SpotBugs findings themselves: $module/build/reports/spotbugs/main.html (HTML only)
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
if [ "$architecture" = true ]; then
  ./gradlew -p micropolis-distribution test --tests '*ArchitectureTest' --tests PackageStructureTest \
    --continue 2>&1 | grep -E 'FAILED|BUILD' | head -20
fi
