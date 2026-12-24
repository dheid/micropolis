#!/usr/bin/env bash
# The four checks of the Python scripts (docs/PYTHON.md), as the CI job "Python" runs them, side by
# side. Prints only the output of the failed ones and exits with 1 if there is one.
set -uo pipefail

cd "$(git rev-parse --show-toplevel)" || exit 1
uv sync --locked --quiet || exit 1

logs=$(mktemp -d)
trap 'rm -rf "$logs"' EXIT

# Several processes, each with one thread for numpy: without that limit every process starts a thread
# per core, and a few agents at once drove the machine to a load of 40.
export OPENBLAS_NUM_THREADS=1
checks=("ruff check" "ruff format --check" "mypy" "pytest -q -n auto --maxprocesses 6 --dist worksteal")
pids=()
for number in "${!checks[@]}"; do
  # shellcheck disable=SC2086 # the words of a check are its arguments
  uv run --no-sync ${checks[number]} >"$logs/$number" 2>&1 &
  pids+=($!)
done

failed=0
for number in "${!checks[@]}"; do
  if ! wait "${pids[number]}"; then
    echo "FAILED: uv run ${checks[number]}"
    cat "$logs/$number"
    failed=1
  fi
done
((failed)) || echo "Python checks passed"
exit "$failed"
