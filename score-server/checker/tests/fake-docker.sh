#!/usr/bin/env bash
# Stands for docker in the test of setup-cloud.sh: records its calls, and a push puts an image with a new
# digest into the fake project.
set -euo pipefail
state=${FAKE_STATE:?}
echo "docker $*" >>"$state/calls"
while [ "${1:-}" = --config ]; do shift 2; done
case ${1:-} in
  login) cat >"$state/docker-password" ;;
  build) tar -tf - >"$state/context" ;;
  push)
    pushes=$(cat "$state/pushes" 2>/dev/null || echo 0)
    echo $((pushes + 1)) >"$state/pushes"
    printf 'sha256:%064d\n' $((pushes + 1)) >"$state/image"
    ;;
  *) exit 99 ;;
esac
