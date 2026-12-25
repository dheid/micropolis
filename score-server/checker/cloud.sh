#!/usr/bin/env bash
# The courier in the cloud (../README.md, "The checker in the cloud"): fetch, start the replay job if a run
# waits, wait for it, publish and give the sign of life. It asks the Cloud Run API with curl and the token of
# its account from the metadata server, because the Cloud SDK would make the image several times larger.
#
#   cloud.sh <runs> <verdicts> <entries>
#
# CLOUD_RUN_JOB, CLOUD_RUN_EXECUTION  set by Cloud Run
# MICROPOLIS_REPLAY_JOB               name of the replay job (replay)
# MICROPOLIS_COURIER_SECONDS          time limit of the courier job (900)
# MICROPOLIS_PUBLISH_SECONDS          what of it is left for publishing (180)
# MICROPOLIS_POLL_SECONDS             pause between two questions about the replay (10)
# MICROPOLIS_METADATA, MICROPOLIS_RUN_API  only for the test, and only addresses of this computer
# MICROPOLIS_SCORE_PUBLISH_ALL        1 builds and stores every list anew
# And the variables of courier.sh.
set -euo pipefail
# shellcheck source=common.sh
. "$(dirname "$0")/common.sh"

[ $# -eq 3 ] || die 'usage: cloud.sh <runs> <verdicts> <entries>'
runs=$1 verdicts=$2 entries=$3
job=${CLOUD_RUN_JOB:?the name of this job} execution=${CLOUD_RUN_EXECUTION:?the name of this execution}
replay_job=${MICROPOLIS_REPLAY_JOB:-replay}
total=${MICROPOLIS_COURIER_SECONDS:-900}
publishing=${MICROPOLIS_PUBLISH_SECONDS:-180}
poll=${MICROPOLIS_POLL_SECONDS:-10}

# the token goes to no other address than these, or one of this computer
checked_address() { # <address> <the real one> <name of the variable>
  [ "$1" = "$2" ] || [[ $1 =~ ^http://127\.0\.0\.1:[0-9]+$ ]] || die "$3 may only name this computer"
}
metadata=${MICROPOLIS_METADATA:-http://metadata.google.internal}
api=${MICROPOLIS_RUN_API:-https://run.googleapis.com}
checked_address "$metadata" http://metadata.google.internal MICROPOLIS_METADATA
checked_address "$api" https://run.googleapis.com MICROPOLIS_RUN_API

tmp=$(mktemp -d)
trap 'rm -rf "${tmp:?}"' EXIT

metadata_value() { # <path>
  curl -q -sS -f --noproxy '*' --max-time 10 -H 'Metadata-Flavor: Google' "$metadata/computeMetadata/v1/$1"
}

# the token is only ever in files of $tmp: a command line is visible to other programs
call() { # <method> <path below /v2/> <file for the answer> [<body>]
  local data=()
  [ -z "${4:-}" ] || data=(-H 'Content-Type: application/json' --data-raw "$4")
  metadata_value instance/service-accounts/default/token >"$tmp/token" || return 1
  jq -er '"Authorization: Bearer " + .access_token' "$tmp/token" >"$tmp/authorization" || return 1
  curl -q -sS -f --max-time 30 --proto "=${api%%:*}" -X "$1" -H "@$tmp/authorization" "${data[@]}" \
    -o "$3" "$api/v2/$2"
}

project=$(metadata_value project/project-id) || die 'the metadata server does not answer'
region=$(metadata_value instance/region) || die 'the metadata server does not answer'
jobs=projects/$project/locations/${region##*/}/jobs

list_executions() { call GET "$jobs/$1/executions?pageSize=100" "$tmp/executions"; } # <job>
listed() { # <short or full name>: in the last list
  jq -e --arg name "${1##*/}" 'any(.executions[]?; .name | split("/") | last == $name)' \
    "$tmp/executions" >/dev/null
}
# the oldest execution of the last list that has not ended, or nothing
first_running() {
  jq -r '[.executions[]? | select(.completionTime == null)] | min_by([.createTime, .name]) // empty |
    .name | split("/") | last' "$tmp/executions"
}

# There is no lock on a mounted bucket. Two couriers that run at once both see both, and the younger one
# ends.
only_courier() {
  local try first
  for try in 1 2 3; do
    list_executions "$job" || die 'the executions of this job cannot be listed'
    ! listed "$execution" || break
    [ "$try" -lt 3 ] || die 'this execution is not in the list of its job'
    sleep "$poll"
  done
  first=$(first_running)
  [ "$first" = "$execution" ]
}

# whether the replay has something to do
a_run_waits() {
  local file name version
  for file in "$runs"/*.submission.json; do
    name=${file##*/}
    { is_run_name "$name" && plain_file "$file"; } || continue
    ! settled "${name%.submission.json}" || continue
    version=$(game_of "$file")
    if [ -n "$version" ] && game_complete "$runs" "$version"; then
      return 0
    fi
  done
  return 1
}

# Starts the replay, or takes the one that runs already, and waits until it has ended or the time for
# publishing begins. Fails only if the replay cannot be started.
replay() {
  local wanted=''
  list_executions "$replay_job" || return 1
  if [ -z "$(first_running)" ]; then
    call POST "$jobs/$replay_job:run" "$tmp/started" '{}' || return 1
    wanted=$(jq -r '.metadata.name // empty' "$tmp/started") || return 1
  fi
  while [ "$SECONDS" -lt $((total - publishing)) ]; do
    sleep "$poll"
    # one question without an answer does not end the waiting
    list_executions "$replay_job" || continue
    if [ -z "$(first_running)" ] && { [ -z "$wanted" ] || listed "$wanted"; }; then
      return 0
    fi
  done
  say 'the replay is not waited for any longer'
}

if ! only_courier; then
  say 'another courier is running'
  exit 0
fi
courier=$(dirname "$0")/courier.sh
bash "$courier" fetch "$runs" "$verdicts" "$entries"
replayed=0
if a_run_waits; then
  replay || replayed=$?
fi
# whatever has become of the replay, what it decided is published
all=()
[ "${MICROPOLIS_SCORE_PUBLISH_ALL:-}" != 1 ] || all=(--all)
bash "$courier" publish "${all[@]}" "$runs" "$verdicts" "$entries"
# no sign of life without a replay, so that the watcher tells of it
[ "$replayed" = 0 ] || die 'the replay job could not be started'
bash "$courier" alive "$runs" "$verdicts" "$entries"
