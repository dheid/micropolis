#!/usr/bin/env bash
# The part of the checker that decodes and plays the moves of strangers (../README.md, "The checker").
# It needs no network and no key, reads <runs> and writes only <verdicts> and a temporary folder.
#
#   replay.sh <runs> <verdicts>
#
# It ends by itself; what is left waits for the next start.
# MICROPOLIS_REPLAY_SECONDS  how long it may work (540)
# MICROPOLIS_RUN_SECONDS     how long one run may take (150); the game itself stops after 120
# MICROPOLIS_JAVA            the Java command (java)
set -euo pipefail
# shellcheck source=common.sh
. "$(dirname "$0")/common.sh"

readonly PROGRAMS=micropolisj.presentation.playtest.verify
# a run that ended the JVM this often is refused, so that it cannot hold up the queue for good
readonly TRIES=2

[ $# -eq 2 ] || die 'usage: replay.sh <runs> <verdicts>'
runs=$1 verdicts=$2
[ -d "$runs" ] || die "no such folder: $runs"
[ -d "$verdicts" ] || die "no such folder: $verdicts"
window=${MICROPOLIS_REPLAY_SECONDS:-540}
run_limit=${MICROPOLIS_RUN_SECONDS:-150}
java=${MICROPOLIS_JAVA:-java}

work=$(mktemp -d)
trap 'rm -rf "${work:?}"' EXIT

left() { echo $((window - SECONDS)); }

# one JVM, killed after the seconds
jvm() { # <seconds> <game> <program> <arguments...>
  local seconds=$1 jar=$2 program=$3
  shift 3
  [ "$seconds" -gt 0 ] || return 2
  timeout -s KILL "$seconds" "$java" -XX:+UseSerialGC -XX:-UsePerfData -XX:MaxRAMPercentage=70 \
    -XX:+ExitOnOutOfMemoryError "-XX:ErrorFile=$work/error.log" "-Djava.io.tmpdir=$work" \
    -cp "$jar" "$PROGRAMS.$program" "$@"
}

# how timeout ends a JVM that it killed: 137, or 124 with uutils
killed() { [ "$1" = 137 ] || [ "$1" = 124 ]; }

# The game is played from a copy in $work, checked with its sum: the folder of the runs may be a mounted
# bucket, which is slow to read in small pieces. One copy at a time, as $work is in memory there.
game=$work/game.jar
copied=
copy_game() { # <version>
  local jar
  [ "$copied" != "$1" ] || return 0
  copied=
  jar=$(game_jar "$runs" "$1")
  rm -f "$game"
  plain_file "$jar" && plain_file "$jar.sha256" && cp "$jar" "$game" &&
    [ "$(sha256sum <"$game")" = "$(cat "$jar.sha256")" ] || return 1
  copied=$1
}

# whether a game starts at all, tried once: a broken setup must not refuse any run
declare -A starts=()
game_starts() { # <version>
  if [ -z "${starts[$1]:-}" ]; then
    mkdir -p "$work/empty"
    starts[$1]=no
    if copy_game "$1" && jvm "$(left)" "$game" SplitRuns "$work/empty" &&
      jvm "$(left)" "$game" VerifyRuns "$work/empty"; then
      starts[$1]=yes
    else
      say "$1: the game cannot be started, its runs wait"
    fi
  fi
  [ "${starts[$1]}" = yes ]
}

tries_of() { # <id>
  local tries=0
  if plain_file "$verdicts/$1.started"; then
    tries=$(head -c 1 "$verdicts/$1.started")
  fi
  [[ $tries =~ ^[0-9]$ ]] || tries=0
  echo "$tries"
}
mark() { # <id> <tries>
  rm -rf "${verdicts:?}/${1:?}.started"
  echo "$2" >"$verdicts/$1.started"
}
decide() { # <id> <file with the verdict>
  rm -rf "${verdicts:?}/${1:?}.verdict.json"
  cp "$2" "$verdicts/$1.verdict.json"
  rm -f "${verdicts:?}/${1:?}.started"
}
damaged() { # <id>
  printf '{"accepted":false,"reason":"DAMAGED"}' >"$work/damaged.json"
  decide "$1" "$work/damaged.json"
  say "$1: DAMAGED"
}

check_run() { # <id> <version>
  local id=$1 folder=$work/run tries slice rest verdict status=0 started=$SECONDS
  copy_game "$2" || return 0
  tries=$(tries_of "$id")
  if [ "$tries" -ge "$TRIES" ]; then
    damaged "$id"
    return
  fi
  # written before the JVM starts, so that it counts even if all of the replay is killed with it
  mark "$id" $((tries + 1))
  slice=$(left)
  [ "$slice" -le "$run_limit" ] || slice=$run_limit
  rm -rf "${work:?}/run"
  mkdir "$folder"
  cp "$runs/$id.submission.json" "$folder/"
  jvm "$slice" "$game" SplitRuns "$folder" || status=$?
  if [ "$status" = 0 ]; then
    rest=$((slice - (SECONDS - started)))
    # the game stops by itself a little before it would be killed
    jvm "$rest" "$game" VerifyRuns "--max-seconds=$((rest > 3 ? rest - 2 : 1))" "$folder" || status=$?
  fi
  verdict=$folder/$id.verdict.json
  if plain_file "$verdict" && [ "$(wc -c <"$verdict")" -le 4096 ]; then
    decide "$id" "$verdict"
  elif [ "$status" = 0 ]; then
    # the game found no run in the submission
    damaged "$id"
  elif [ "$status" = 2 ] || { killed "$status" && [ "$slice" -lt "$run_limit" ] && [ $((SECONDS - started)) -ge "$slice" ]; }; then
    # the time of the whole replay ran out, which is not the fault of the run
    mark "$id" "$tries"
  elif [ $((tries + 1)) -ge "$TRIES" ]; then
    damaged "$id"
  else
    say "$id: no verdict, status $status"
  fi
  rm -rf "${work:?}/run"
}

# runs that were never tried first, and within each group the one that came first
queue() {
  local name id names later=()
  names=$(ls -1tr -- "$runs") || die 'the folder of the runs cannot be read'
  while read -r name; do
    { is_run_name "$name" && plain_file "$runs/$name"; } || continue
    id=${name%.submission.json}
    ! settled "$id" || continue
    if [ -e "$verdicts/$id.started" ]; then
      later+=("$id")
    else
      echo "$id"
    fi
  done <<<"$names"
  [ ${#later[@]} -eq 0 ] || printf '%s\n' "${later[@]}"
}

# no run is started with less time than this
least=$((window / 50 > 0 ? window / 50 : 1))
queue >"$work/queue"
open=0
while read -r id; do
  open=$((open + 1))
  [ "$(left)" -ge "$least" ] || continue
  version=$(game_of "$runs/$id.submission.json")
  { [ -n "$version" ] && game_starts "$version"; } || continue
  [ "$(left)" -ge "$least" ] || continue
  check_run "$id" "$version"
done <"$work/queue"
say "replay: $open runs were open, $SECONDS seconds"
