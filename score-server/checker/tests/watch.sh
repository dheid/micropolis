# shellcheck shell=bash
# watch.gs, the watcher that runs in Apps Script, under Node with fakes. Without Node it is left out, but
# never in CI.

if command -v node >/dev/null; then
  result=0
  node "$here/tests/watch.js" "$here/watch.gs" || result=$?
  check 'the watcher writes exactly when something is wrong' 0 "$result"
elif [ -n "${CI:-}" ]; then
  check 'Node tries the watcher' node missing
else
  echo 'SKIPPED  the watcher (watch.gs): Node is not installed'
fi
