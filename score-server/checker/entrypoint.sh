#!/usr/bin/env bash
# One image for both parts of the checker:
#
#   courier fetch|publish [--all]|alive <runs> <verdicts> <entries>
#   replay <runs> <verdicts>
#   cloud <runs> <verdicts> <entries>   the courier in the cloud
set -euo pipefail
case ${1:-} in
  courier) exec /opt/checker/courier.sh "${@:2}" ;;
  replay) exec /opt/checker/replay.sh "${@:2}" ;;
  cloud) exec /opt/checker/cloud.sh "${@:2}" ;;
  *)
    echo 'usage: courier fetch|publish [--all]|alive <runs> <verdicts> <entries> | replay <runs> <verdicts> | cloud <runs> <verdicts> <entries>' >&2
    exit 1
    ;;
esac
