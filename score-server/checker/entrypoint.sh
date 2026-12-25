#!/usr/bin/env bash
# One image for both parts of the checker:
#
#   courier fetch|publish <runs> <verdicts> <entries>
#   replay <runs> <verdicts>
set -euo pipefail
case ${1:-} in
  courier) exec /opt/checker/courier.sh "${@:2}" ;;
  replay) exec /opt/checker/replay.sh "${@:2}" ;;
  *)
    echo 'usage: courier fetch|publish <runs> <verdicts> <entries> | replay <runs> <verdicts>' >&2
    exit 1
    ;;
esac
