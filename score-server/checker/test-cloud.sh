#!/usr/bin/env bash
# Tests what runs the checker in the cloud (../README.md, "The checker in the cloud"): setup-cloud.sh and
# copy-entries.sh against a fake gcloud, cloud.sh against a fake metadata server and Cloud Run API, and the
# watcher watch.gs under Node with fakes. Nothing but this computer is contacted and no real gcloud can be
# reached: the scripts see only the programs of one folder. Needs PHP, curl, jq and gpg, and no JAR; Node for
# the watcher. The checks of each script are in tests/.
set -euo pipefail
here=$(cd "$(dirname "$0")" && pwd)
work=$(mktemp -d)
failures=0
servers=()
cleanup() {
  local server
  for server in "${servers[@]}"; do
    kill "$server" 2>/dev/null || true
  done
  rm -rf "${work:?}"
}
trap cleanup EXIT

check() { # <name> <expected> <actual>
  if [ "$2" = "$3" ]; then
    echo "ok    $1"
  else
    echo "FAIL  $1: expected $2, got $3"
    failures=$((failures + 1))
  fi
}

# all programs the scripts under test may run
bin=$work/bin
mkdir "$bin"
for program in bash env cat cp mv rm mkdir ls sed grep sort head tail cut tr wc jq curl date sleep mktemp \
  dirname basename sha256sum chmod ln cmp realpath awk tar unzip; do
  ln -s "$(command -v "$program")" "$bin/$program"
done
ln -s "$here/tests/fake-gcloud.sh" "$bin/gcloud"
ln -s "$here/tests/fake-docker.sh" "$bin/docker"
[ "$(env -i PATH="$bin" bash -c 'command -v gcloud')" = "$bin/gcloud" ] || {
  echo 'the fake gcloud is not the only one'
  exit 1
}

# shellcheck source=tests/provision.sh
. "$here/tests/provision.sh"
# shellcheck source=tests/cloud.sh
. "$here/tests/cloud.sh"
# shellcheck source=tests/copy.sh
. "$here/tests/copy.sh"
# shellcheck source=tests/watch.sh
. "$here/tests/watch.sh"

[ "$failures" -eq 0 ] || { echo "$failures checks failed"; exit 1; }
echo "all checks passed after $SECONDS seconds"
