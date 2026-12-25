#!/usr/bin/env bash
# Checks the submitted runs on this computer with Docker: fetch, replay without network, publish.
#
#   check-scores.sh <runs> <verdicts> <entries>
#
# The variables of courier.sh and replay.sh apply; the key file is mounted into the courier only.
# MICROPOLIS_CHECKER_IMAGE         use this image instead of building the one of this folder
# MICROPOLIS_CHECKER_JAR           player JAR for the image that is built (the newest in build/libs)
# MICROPOLIS_SCORE_DOCKER_NETWORK  network of the courier (bridge); host for a server on this computer
# MICROPOLIS_SCORE_WITHOUT_NNP     1 leaves out no-new-privileges, only for Docker installed as a snap
# MICROPOLIS_SCORE_PUBLISH_ALL     1 builds and stores every list anew
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
# shellcheck source=common.sh
. "$here/common.sh"
# shellcheck source=sandbox.sh
. "$here/sandbox.sh"
# shellcheck source=image.sh
. "$here/image.sh"

[ $# -eq 3 ] || die 'usage: check-scores.sh <runs> <verdicts> <entries>'
for folder in "$@"; do
  [ -d "$folder" ] || die "no such folder: $folder"
done
runs=$(realpath "$1") verdicts=$(realpath "$2") entries=$(realpath "$3")
: "${MICROPOLIS_SCORE_SERVER:?the address of the score server}"
key=$(realpath "${MICROPOLIS_SCORE_KEY:?the file of the private key}")

# only one checker at a time: the folders know no locks of their own
exec 9<"$entries"
flock -n 9 || die 'another check is running'

image=${MICROPOLIS_CHECKER_IMAGE:-}
if [ -z "$image" ]; then
  image=micropolis-score-checker
  jar=$(checker_jar "$here/..")
  build_image "$here/.." "$jar" -q -t "$image" >/dev/null
fi

replay_sandbox "$runs" "$verdicts"
docker run --rm "${sandbox[@]}" --entrypoint /bin/true "$image" || die \
  'Docker cannot start the sandbox; if it is installed as a snap, see README.md about MICROPOLIS_SCORE_WITHOUT_NNP'

courier() { # <command and option of courier.sh>...
  courier_sandbox "$runs" "$verdicts" "$entries" "$key" "${MICROPOLIS_SCORE_DOCKER_NETWORK:-bridge}"
  docker run --rm "${sandbox[@]}" -e MICROPOLIS_SCORE_SERVER -e MICROPOLIS_RELEASES \
    -e MICROPOLIS_SCORE_FIRST_START "$image" courier "$@" /runs /verdicts /entries
}

courier fetch
replay_sandbox "$runs" "$verdicts"
# what a killed replay did decide is published all the same
docker run --rm "${sandbox[@]}" -e MICROPOLIS_REPLAY_SECONDS -e MICROPOLIS_RUN_SECONDS "$image" \
  replay /runs /verdicts || say "the replay ended with status $?"
all=()
[ "${MICROPOLIS_SCORE_PUBLISH_ALL:-}" != 1 ] || all=(--all)
courier publish "${all[@]}"
# the daily check and the sign of life
courier alive
