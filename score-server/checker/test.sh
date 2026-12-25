#!/usr/bin/env bash
# Tests the checker (../README.md, "The checker") against the score server in PHP's own web server and a
# folder of this computer that plays the releases of the game, never a real server.
#
#   test.sh <player JAR> [<folder of the recorded run>]
#
# The run is recorded from the code by CheckerRunRecorderTest of the playtest module (README.md). Needs
# PHP with OpenSSL, curl, jq, openssl, zip, unzip, java and docker; MICROPOLIS_SKIP_CONTAINER=1 leaves out
# the checks of the container. The checks of each topic are in tests/.
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
repo=$(cd "$here/../.." && pwd)
jar=$(realpath "${1:?the player JAR}")
record=$(realpath "${2:-$repo/micropolis-presentation-playtest/build/checker-run}")
[ -f "$record/town.moves" ] || { echo "no recorded run in $record (README.md, \"The checker\")"; exit 1; }

# below the repository and not in /tmp, which a Docker installed as a snap does not see
mkdir -p "$repo/build"
work=$(mktemp -d "$repo/build/checker-test.XXXXXX")
failures=0
servers=()
cleanup() {
  local server
  for server in "${servers[@]}"; do
    kill "$server" 2>/dev/null || true
  done
  chmod -R u+rwX "${work:?}"
  rm -rf "${work:?}"
}
trap cleanup EXIT

# shellcheck source=tests/setup.sh
. "$here/tests/setup.sh"
# shellcheck source=tests/lists.sh
. "$here/tests/lists.sh"
# shellcheck source=tests/cut.sh
. "$here/tests/cut.sh"
# shellcheck source=tests/state.sh
. "$here/tests/state.sh"
# shellcheck source=tests/restore.sh
. "$here/tests/restore.sh"
# shellcheck source=tests/replay.sh
. "$here/tests/replay.sh"
# shellcheck source=tests/hostile.sh
. "$here/tests/hostile.sh"
# shellcheck source=tests/verdicts.sh
. "$here/tests/verdicts.sh"
# shellcheck source=tests/takeover.sh
. "$here/tests/takeover.sh"
# shellcheck source=tests/container.sh
. "$here/tests/container.sh"

[ "$failures" -eq 0 ] || { tail -n 30 "$work/courier.log"; echo "$failures checks failed"; exit 1; }
echo "all checks passed after $SECONDS seconds"
