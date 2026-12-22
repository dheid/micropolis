#!/usr/bin/env bash
# Early feedback for one module in one call: lets Error Prone fix the mechanical findings itself
# (-Pmicropolis.fix), prints all findings of the compiler, PMD and SpotBugs as "file:line: rule message"
# and then runs the tests and the coverage gate. With --arch, the architecture tests of the distribution
# module run afterwards, which see packages, cycles and module rules of all modules.
# Usage: quick-check.sh <module> [--arch] [--tests <pattern>]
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

analyze() {
  ./gradlew -p "$module" testClasses pmdMain pmdTest spotbugsMain --continue -q 2>&1
}
log=$(analyze)
mechanical='^.*\.java:\d+: \w+: \[(BooleanParameter|MethodCanBeStatic|MissingOverride|UnnecessarilyFullyQualified)\]'
if rg -q "$mechanical" <<<"$log"; then
  echo "Error Prone fixes mechanical findings, read these files again:"
  rg -o "$mechanical" <<<"$log" | sed -E "s#^ *$PWD/##; s#:.*\[# #; s#\]##" | sort -u
  ./gradlew -p "$module" testClasses -Pmicropolis.fix -q >/dev/null 2>&1
  log=$(analyze)
fi
# Gradle prints compiler errors twice, with absolute paths
findings=$(rg '\.java:\d+:' <<<"$log" | sed -E "s#^ *$PWD/##; s#[[:space:]]+# #g" | sort -u)
if rg -q 'SpotBugs' <<<"$log"; then
  findings+=$'\n'$(cat "$module"/build/reports/spotbugs/*.txt)
fi
[ -z "$findings" ] || head -80 <<<"$findings"
rg -o 'Execution failed for task .[^ ]+' <<<"$log" | sort -u
# without compiled classes, neither PMD nor the tests can run
! rg -q 'Execution failed for task .[^ ]+:compile' <<<"$log" || exit 1

# a coverage gate only means something after all tests of the module ran
gate=jacocoTestCoverageVerification
[ $# -gt 0 ] && gate=
./gradlew -p "$module" test "$@" $gate --continue 2>&1 \
  | grep -E 'FAILED|Rule violated|BUILD' | head -20
if [ "$architecture" = true ]; then
  ./gradlew -p micropolis-distribution test --tests '*ArchitectureTest' --tests PackageStructureTest \
    --continue 2>&1 | grep -E 'FAILED|BUILD' | head -20
fi
