#!/usr/bin/env bash
# Run once while online, and again after pulling main: fetches what development needs, so that it works
# without network afterwards (CONTRIBUTING.md, "Working offline").
set -euo pipefail
cd "$(dirname "$0")/.."

git fetch origin

# a build resolves every dependency and tool, also when its tasks come from the build cache
./gradlew build

if command -v npm >/dev/null; then
  (cd website && npm ci)
fi

# things to read offline; skipped without a signed-in GitHub CLI
if gh auth status >/dev/null 2>&1; then
  mkdir -p build/offline
  gh issue list --state open --limit 500 --json number,title,labels,milestone,body,comments \
    >build/offline/issues.json
  run=$(gh run list -w build.yml -b main -e push -s success -L 1 --json databaseId -q '.[0].databaseId')
  rm -rf build/main-coverage
  gh run download -n module-coverage -D build/main-coverage "$run" ||
    echo "No coverage report of main available."
fi

echo "Ready to work offline."
