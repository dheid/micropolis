#!/usr/bin/env bash
# Early feedback for one module in one call: lets Error Prone fix the mechanical findings itself
# (-Pmicropolis.fix), prints all findings of the compiler, PMD and SpotBugs and then runs the tests and the
# coverage gate. With --arch, the architecture tests of the distribution module run afterwards, which see
# packages, cycles and module rules of all modules. The output is the one of gradle.sh.
# Usage: quick-check.sh <module> [--arch] [--tests <pattern>]
set -uo pipefail
module="${1:?usage: quick-check.sh <module> [--arch] [--tests <pattern>]}"
# shellcheck source=.claude/scripts/record-run.sh
source "$(dirname "${BASH_SOURCE[0]}")/record-run.sh"
record_run "$@"
shift
architecture=false
if [ "${1:-}" = "--arch" ]; then
  architecture=true
  shift
fi
cd "$(dirname "${BASH_SOURCE[0]}")/../.." || exit 2
gradle=.claude/scripts/gradle.sh
# the Kotlin module has no PMD, SpotBugs or test task: build runs all it has
if [ "$module" = micropolis-presentation-compose ]; then
  exec "$gradle" -p "$module" build
fi

analyze() {
  "$gradle" -p "$module" testClasses pmdMain pmdTest spotbugsMain --continue
}
status=0
findings=$(analyze) || status=1
mechanical='^.*\.java:\d+: \w+: \[(BooleanParameter|MethodCanBeStatic|MissingOverride|UnnecessarilyFullyQualified)\]'
if rg -q "$mechanical" <<<"$findings"; then
  echo "Error Prone fixes mechanical findings, read these files again:"
  rg -o "$mechanical" <<<"$findings" | sed -E "s#:.*\[# #; s#\]##" | sort -u
  ./gradlew -p "$module" testClasses -Pmicropolis.fix -q >/dev/null 2>&1
  status=0
  findings=$(analyze) || status=1
fi
[ "$status" -eq 0 ] || echo "$findings"
# without compiled classes, neither PMD nor the tests can run
! rg -q 'Execution failed for task .[^ ]+:compile' <<<"$findings" || exit 1

# a coverage gate only means something after all tests of the module ran
gate=(jacocoTestCoverageVerification)
[ $# -eq 0 ] || gate=()
"$gradle" -p "$module" test "$@" "${gate[@]}" --continue || status=1
if [ "$architecture" = true ]; then
  "$gradle" -p micropolis-distribution test --tests '*ArchitectureTest' --tests PackageStructureTest --continue || status=1
fi
exit "$status"
