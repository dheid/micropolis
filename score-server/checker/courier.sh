#!/usr/bin/env bash
# The part of the checker that talks to the score server and holds the key (../README.md, "The checker").
# It never decodes the moves of a run: that is the work of replay.sh, which has no key and no network.
#
#   courier.sh fetch|publish|alive <runs> <verdicts> <entries>
#   courier.sh publish --all <runs> <verdicts> <entries>
#
# publish --all builds and stores every list anew from the entries. alive checks the server and sends it the
# encrypted backup of the entries, once a day while all is right, looks for runs that have waited too long and
# stores the signed lists/alive.json with the time and the result, good or bad.
#
# MICROPOLIS_SCORE_SERVER      address of the score server (https, or http on this computer)
# MICROPOLIS_SCORE_KEY         file of the private key
# MICROPOLIS_RELEASES          address of the repository with the releases of the game
# MICROPOLIS_SCORE_FIRST_START 1 allows the very first publish, without any entries
# MICROPOLIS_SCORE_CHECK_ARGS  only for the test, with a server on this computer: the arguments of
#                              check-installation.sh
set -euo pipefail
# shellcheck source=common.sh
. "$(dirname "$0")/common.sh"

# the first release whose games can publish a run; change it only here
readonly OLDEST_GAME=3.12.0
readonly DOWNLOADS_A_FETCH=3
# complete states of the entries that are kept
readonly STATES_KEPT=10
# Removed entries are remembered this long, a day longer than the backups of the entries hold them: an old
# state that is brought back does not bring them back.
readonly REMOVAL_DAYS=15
# A run that still has no verdict this long after it was fetched is a finding. The courier starts four times a
# day, so eight starts have gone by: a busy day or a release that could not be had for a while is over by
# then, and most of the 30 days that the server keeps a run are left to repair the replay.
readonly WAITING_HOURS=48
# lists whose signature the daily check looks at
readonly LISTS_CHECKED=10
# the whole check of the server, so that it cannot take up the time of the job
readonly CHECK_SECONDS=100
# the server takes 6,000,000 bytes a request; what is left is for the frame around the files
readonly BATCH_BYTES=5800000

# called after each step; the test replaces it to kill the courier there
declare -F step >/dev/null || step() { :; }

usage='usage: courier.sh fetch|publish [--all]|alive <runs> <verdicts> <entries>'
all=
if [ "${1:-}" = publish ] && [ "${2:-}" = --all ]; then
  all=1
  set -- publish "${@:3}"
fi
[ $# -eq 4 ] || die "$usage"
command=$1 runs=$2 verdicts=$3 entries=$4
[ -d "$runs" ] || die "no such folder: $runs"
[ -d "$verdicts" ] || die "no such folder: $verdicts"
[ -d "$entries" ] || die "no such folder: $entries"

# https, or http to this computer only
checked_address() { # <address> <name of the variable>
  [[ $1 =~ ^https://[^@[:space:]]+$ ]] ||
    [[ $1 =~ ^http://(127\.0\.0\.1|localhost|\[::1\])(:[0-9]+)?(/[^@[:space:]]*)?$ ]] ||
    die "$2 must be an https address"
}
protocol_of() { printf '=%s\n' "${1%%://*}"; }

releases=${MICROPOLIS_RELEASES:-https://github.com/dheid/micropolis}
server=${MICROPOLIS_SCORE_SERVER:?the address of the score server}
checked_address "$server" MICROPOLIS_SCORE_SERVER
checked_address "$releases" MICROPOLIS_RELEASES
[ -r "${MICROPOLIS_SCORE_KEY:?the file of the private key}" ] || die 'the key file cannot be read'

tmp=$(mktemp -d)
trap 'rm -rf "${tmp:?}"' EXIT

# get <url> <protocols> <file> <largest size> <curl arguments...>: sets STATUS, fails without an answer
get() {
  local url=$1 protocols=$2 file=$3 limit=$4
  shift 4
  # an answer without content must not leave the one before
  : >"$file"
  STATUS=$(curl -q -sS --connect-timeout 20 --proto "$protocols" --max-filesize "$limit" -o "$file" \
    -w '%{http_code}' "$@" "$url") || return 1
  [ "$(wc -c <"$file")" -le "$limit" ]
}

last_time=0
# a signed request of the score server (README.md, "The requests of the checker")
request() { # <method> <script with query> <answer> <largest size> [<file with the body> [<its type>]]
  local method=$1 script=$2 answer=$3 limit=$4 body=${5:-/dev/null} time signature data=()
  [ -z "${5:-}" ] || data=(-H "Content-Type: ${6:-application/json}" --data-binary "@$5")
  # not date +%s%3N, which some versions print without its leading zeros
  time=$(date +%s%N | cut -c 1-13)
  [ "$time" -gt "$last_time" ] || time=$((last_time + 1))
  last_time=$time
  signature=$(printf 'micropolis-scores-request\n%s\n%s\n%s\n%s\n' "$method" "$script" "$time" \
    "$(sha256sum "$body" | cut -d ' ' -f 1)" |
    openssl dgst -sha256 -sign "$MICROPOLIS_SCORE_KEY" 2>/dev/null | openssl base64 -A) ||
    die 'the key cannot sign'
  get "$server/$script" "$(protocol_of "$server")" "$answer" "$limit" --max-time 120 -X "$method" \
    -H "X-Scores-Time: $time" -H "X-Scores-Signature: $signature" "${data[@]}"
}

# a download of the releases; GitHub redirects to another host, which only https may do
download() { # <path> <file> <largest size>
  local protocols
  protocols=$(protocol_of "$releases")
  get "$releases$1" "$protocols" "$2" "$3" --max-time 600 -L --max-redirs 3 --proto-redir "$protocols"
}

remove_verdict() { # <id>: whatever the sandbox left under the names
  rm -rf "${verdicts:?}/${1:?}.verdict.json" "${verdicts:?}/${1:?}.started"
}
refuse_version() { # <id>
  remove_verdict "$1"
  printf '{"accepted":false,"reason":"OTHER_VERSION"}' >"$verdicts/$1.verdict.json"
  say "$1: OTHER_VERSION"
}

fetch_work() {
  request GET work.php "$tmp/work.json" 1000000 || die 'work.php gave no usable answer'
  [ "$STATUS" = 200 ] || die "work.php answered $STATUS"
  # \A and \z: $ would also match before a line break at the end
  jq -e -s --arg id "\\A$ID\\z" 'length == 1 and (.[0] |
    (.runs | type == "array" and length <= 100 and all(.[]; type == "string" and test($id))) and
    (.removals | type == "array" and length <= 1000 and all(.[]; type == "object" and
      (.id | type == "string" and test($id)) and
      (.secret | type == "string" and test("\\A[0-9a-f]{64}\\z")))))' \
    "$tmp/work.json" >/dev/null 2>&1 || die 'work.php answered something else than work'
  step work-fetched
}

write_removals() {
  local id secret hash
  jq -r '.removals[] | "\(.id) \(.secret)"' "$tmp/work.json" >"$tmp/removals"
  while read -r id secret; do
    hash=$(printf '%s' "$secret" | sha256sum | cut -d ' ' -f 1)
    rm -rf "${runs:?}/${id:?}.${hash:?}.removal.json"
    printf '{"id":"%s","secret":"%s"}' "$id" "$secret" >"$runs/$id.$hash.removal.json"
    step removal-written
  done <"$tmp/removals"
}

write_runs() {
  local id file
  for id in $(jq -r '.runs[]' "$tmp/work.json"); do
    # a run that is gone or cannot be given now does not keep the others waiting
    STATUS=
    if ! request GET "run.php?id=$id" "$tmp/run" 1500000 || [ "$STATUS" != 200 ]; then
      say "$id: not fetched (${STATUS:-no answer})"
      continue
    fi
    file=$runs/$id.submission.json
    if ! plain_file "$file" || ! cmp -s "$tmp/run" "$file"; then
      # a verdict of another content must not count for this one
      remove_verdict "$id"
      rm -rf "${runs:?}/${id:?}.submission.json"
      cp "$tmp/run" "$file"
    fi
    # when this run was fetched first, by the clock of the courier: the time of a file does not survive every
    # copy, and what the player sends says nothing about it
    plain_file "$runs/$id.fetched" || {
      rm -rf "${runs:?}/${id:?}.fetched"
      date -u +%s >"$runs/$id.fetched"
    }
    step run-written
  done
}

# the versions of all tags of the game, asked once; fails if they cannot be had
list_tags() {
  [ ! -f "$tmp/tags" ] || return 0
  if ! download '.git/info/refs?service=git-upload-pack' "$tmp/refs" 5000000 || [ "$STATUS" != 200 ]; then
    say 'the list of the releases cannot be had'
    return 1
  fi
  grep -aoE "refs/tags/v$VERSION\$" "$tmp/refs" | sed 's|refs/tags/v||' >"$tmp/tags.new" || true
  # an empty list means that something is wrong, not that there are no releases
  [ -s "$tmp/tags.new" ] || {
    say 'the list of the releases is empty'
    return 1
  }
  mv "$tmp/tags.new" "$tmp/tags"
}

older() { # <version> <than>
  local -a a b
  IFS=. read -r -a a <<<"$1"
  IFS=. read -r -a b <<<"$2"
  local i
  for i in 0 1 2; do
    [ "${a[i]}" -eq "${b[i]}" ] || {
      [ "${a[i]}" -lt "${b[i]}" ]
      return
    }
  done
  return 1
}

downloads=0
# keeps the game of a release: 0 kept, 2 there is none for good, 1 not now
keep_game() { # <version>
  local version=$1 name=micropolis-$1.jar target expected class
  [ "$downloads" -lt "$DOWNLOADS_A_FETCH" ] || return 1
  downloads=$((downloads + 1))
  download "/releases/download/v$version/SHA256SUMS" "$tmp/sums" 65536 || return 1
  [ "$STATUS" != 404 ] || return 2
  [ "$STATUS" = 200 ] || return 1
  expected=$(awk -v name="$name" '$2 == name || $2 == "*" name { print $1 }' "$tmp/sums")
  [[ $expected =~ ^[0-9a-f]{64}$ ]] || {
    say "$version: the JAR has no sum"
    return 1
  }
  download "/releases/download/v$version/$name" "$tmp/$name" 1000000000 || return 1
  [ "$STATUS" != 404 ] || return 2
  [ "$STATUS" = 200 ] || return 1
  [ "$(sha256sum <"$tmp/$name" | cut -d ' ' -f 1)" = "$expected" ] || {
    say "$version: the JAR has another sum"
    return 1
  }
  # a release without the programs of the checker is older than the checker takes
  unzip -l "$tmp/$name" >"$tmp/classes" || return 1
  for class in SplitRuns VerifyRuns BuildLists; do
    names_program "$tmp/classes" "$class" || return 2
  done
  strip_game "$tmp/$name" || return 1
  mkdir -p "$runs/games" || return 1
  target=$(game_jar "$runs" "$version")
  rm -rf "${target:?}" "${target:?}.sha256"
  cp "$tmp/$name" "$target" || return 1
  sha256sum <"$tmp/$name" >"$target.sha256" || return 1
  # $tmp may be in memory, and the next download needs the room
  rm -f "${tmp:?}/${name:?}"
  say "$version: the game is kept"
}

# the games of the runs that have no verdict yet; a run of a version that has none gets its verdict
fetch_games() {
  local file name id version status
  local -A waiting=() complete=()
  for file in "$runs"/*.submission.json; do
    name=${file##*/}
    { is_run_name "$name" && plain_file "$file"; } || continue
    id=${name%.submission.json}
    ! settled "$id" || continue
    version=$(game_of "$file")
    # a submission without a usable version is damaged, which the lists say themselves
    [ -n "$version" ] || continue
    if older "$version" "$OLDEST_GAME"; then
      refuse_version "$id"
      continue
    fi
    # each game once: its sum reads all of it, and there may be hundreds of runs
    if [ -z "${complete[$version]:-}" ]; then
      complete[$version]=no
      ! game_complete "$runs" "$version" || complete[$version]=yes
    fi
    [ "${complete[$version]}" = yes ] || waiting[$version]+=" $id"
  done
  [ ${#waiting[@]} -gt 0 ] || return 0
  list_tags || return 0
  for version in "${!waiting[@]}"; do
    status=2
    if grep -qxF "$version" "$tmp/tags"; then
      status=0
      keep_game "$version" || status=$?
    fi
    if [ "$status" = 2 ]; then
      for id in ${waiting[$version]}; do
        refuse_version "$id"
      done
    fi
  done
}

state_numbers() { # the numbers of all files of the state, the highest first
  local listing
  listing=$(ls -1 -- "$entries") || return 1
  sed -nE 's/^state-([1-9][0-9]{0,15})\.(json|sha256)$/\1/p' <<<"$listing" | sort -run
}
state_complete() { # <number>
  local state=$entries/state-$1
  plain_file "$state.json" && plain_file "$state.sha256" &&
    [ "$(sha256sum <"$state.json")" = "$(cat "$state.sha256")" ]
}

# sets STATE to the newest complete state, or to nothing
newest_state() {
  local numbers number
  STATE=
  numbers=$(state_numbers) || die 'the folder of the entries cannot be read'
  for number in $numbers; do
    if state_complete "$number"; then
      STATE=$entries/state-$number.json
      return
    fi
  done
}

# sets STATE to the newest complete state, or to nothing at the very first start. It never starts from
# nothing otherwise, because that would empty all lists.
load_state() {
  newest_state
  [ -z "$STATE" ] || return 0
  [ -z "$(state_numbers)" ] || die 'no state of the entries is complete (README.md, "After a failure")'
  [ "${MICROPOLIS_SCORE_FIRST_START:-}" = 1 ] ||
    die 'there are no entries; only for the very first publish set MICROPOLIS_SCORE_FIRST_START=1'
}

# a new file for each state, as the folder may know no rename and no lock
save_state() { # <file>
  local numbers number next state kept=0
  numbers=$(state_numbers) || die 'the folder of the entries cannot be read'
  number=${numbers%%$'\n'*}
  next=$((${number:-0} + 1))
  state=$entries/state-$next
  cp "$1" "$state.json"
  step state-half
  sha256sum <"$1" >"$state.sha256"
  state_complete "$next" || die 'the state was not saved as it is'
  for number in $(state_numbers); do
    if [ "$kept" -ge "$STATES_KEPT" ]; then
      rm -f "${entries:?}/state-${number:?}.json" "${entries:?}/state-${number:?}.sha256"
    elif state_complete "$number"; then
      kept=$((kept + 1))
    fi
  done
}

# The removed entries are remembered as an empty file each, removed-<day>-<id>, in the folder of the
# entries: there is nothing to half write, and bringing back an old state leaves them alone. The ids of
# those that are not forgotten yet go into $tmp/removed.
load_removals() {
  local file oldest
  oldest=$(date -u -d "$REMOVAL_DAYS days ago" +%F)
  : >"$tmp/removed"
  for file in "$entries"/removed-*; do
    [[ ${file##*/} =~ ^removed-([0-9]{4}-[0-9]{2}-[0-9]{2})-($ID)$ ]] || continue
    if [[ ${BASH_REMATCH[1]} < $oldest ]]; then
      rm -f "${file:?}"
    else
      echo "${BASH_REMATCH[2]}" >>"$tmp/removed"
    fi
  done
}

# Remembers each id that a request removes now: its secret fits the key of the entry or, without an entry,
# of the run that came in, as BuildLists decides it.
remember_removals() {
  local file id secret key today
  local -A keys=()
  today=$(date -u +%F)
  if [ -n "$STATE" ]; then
    jq -r '.entries[] | "\(.id) \(.key)"' "$STATE" >"$tmp/keys" || die 'the state of the entries is damaged'
    while read -r id key; do
      keys[$id]=$key
    done <"$tmp/keys"
  fi
  for file in "$runs"/*.removal.json; do
    { [[ ${file##*/} =~ ^($ID)\.[0-9a-f]{64}\.removal\.json$ ]] && plain_file "$file"; } || continue
    id=${BASH_REMATCH[1]}
    secret=$(jq -r '.secret | strings' "$file" 2>/dev/null) || continue
    key=${keys[$id]:-}
    if [ -z "$key" ] && plain_file "$runs/$id.submission.json"; then
      key=$(jq -r '.key | strings' "$runs/$id.submission.json" 2>/dev/null) || continue
    fi
    [ "$(printf '%s' "$secret" | sha256sum | cut -d ' ' -f 1)" = "$key" ] || continue
    : >"$entries/removed-$today-$id"
    echo "$id" >>"$tmp/removed"
    step removal-remembered
  done
}

# Sets INPUT to the state to build from: without the removed entries, whose status says so. For --all it also
# counts every file that any kept state knows as unknown, so that each is stored or removed.
prepare_input() {
  local number
  INPUT=$STATE
  [ -n "$STATE" ] && { [ -n "$all" ] || [ -s "$tmp/removed" ]; } || return 0
  : >"$tmp/published"
  if [ -n "$all" ]; then
    for number in $(state_numbers); do
      ! state_complete "$number" || jq -c '.published | keys[]' "$entries/state-$number.json" >>"$tmp/published"
    done
  fi
  jq -c --rawfile removed "$tmp/removed" --slurpfile published "$tmp/published" --arg all "$all" '
    (reduce ($removed | split("\n")[]) as $id ({}; .[$id] = true)) as $gone |
    .entries |= map(select($gone[.id] | not)) |
    .statuses |= map(if $gone[.id] then .state = "REMOVED" | del(.reason) else . end) |
    if $all == "" then . else .published = (reduce $published[] as $path ({}; .[$path] = "")) end' \
    "$STATE" >"$tmp/entries.input.json" || die 'the state of the entries is damaged'
  INPUT=$tmp/entries.input.json
}

# the older states that still hold a removed entry go at once, not only when newer ones have replaced them
drop_removed() {
  local number state
  [ -s "$tmp/removed" ] || return 0
  for number in $(state_numbers | tail -n +2); do
    state=$entries/state-$number.json
    grep -qsFf "$tmp/removed" "$state" || continue
    # the id stays in the status that says it is removed; a state that cannot be read goes too
    [ "$(jq -r --rawfile removed "$tmp/removed" \
      '($removed | split("\n")) as $gone | any(.entries[].id; IN($gone[]))' "$state" 2>/dev/null)" = false ] ||
      rm -f "${entries:?}/state-${number:?}.json" "${entries:?}/state-${number:?}.sha256"
  done
}

store() { # <file with the body>
  request POST store.php "$tmp/stored" 10000 "$1" || die 'store.php gave no answer'
  [ "$STATUS" = 204 ] || die "store.php answered $STATUS"
}

store_files() { # <file with one {path, text} a line>
  jq -s '{files: ., remove: [], done: {runs: [], removals: []}}' "$1" >"$tmp/change.json"
  store "$tmp/change.json"
}

store_lists() { # <output of BuildLists>
  local out=$1 path size batch=0
  : >"$tmp/batch"
  (cd "$out" && if [ -d lists ]; then find lists -type f | sort; fi) >"$tmp/paths"
  while read -r path; do
    jq -nc --arg path "${path#lists/}" --rawfile text "$out/$path" '{path: $path, text: $text}' >"$tmp/one"
    size=$(wc -c <"$tmp/one")
    if [ $((batch + size)) -gt "$BATCH_BYTES" ] && [ "$batch" -gt 0 ]; then
      store_files "$tmp/batch"
      : >"$tmp/batch"
      batch=0
    fi
    cat "$tmp/one" >>"$tmp/batch"
    batch=$((batch + size))
  done <"$tmp/paths"
  [ "$batch" -eq 0 ] || store_files "$tmp/batch"
  # paths are below 400 bytes, so this many fit into a request
  jq -c 'range(0; length; 10000) as $from | {files: [], remove: .[$from:$from + 10000],
    done: {runs: [], removals: []}}' "$out/remove.json" >"$tmp/removing"
  while read -r path; do
    printf '%s' "$path" >"$tmp/change.json"
    store "$tmp/change.json"
  done <"$tmp/removing"
}

# takes the sums of what is finished, deletes it here and only then tells the server: an id must not be
# free there while its old verdict is still here
finish() { # <done.json>
  local id file name
  : >"$tmp/done-runs"
  : >"$tmp/done-removals"
  jq -r --arg id "\\A$ID\\z" '.[] | select(test($id))' "$1" >"$tmp/done"
  while read -r id; do
    file=$runs/$id.submission.json
    if plain_file "$file"; then
      printf '{"id":"%s","hash":"%s"}\n' "$id" "$(sha256sum <"$file" | cut -d ' ' -f 1)" >>"$tmp/done-runs"
    fi
    for file in "$runs/$id".*.removal.json; do
      name=${file##*/"$id".}
      name=${name%.removal.json}
      if [[ $name =~ ^[0-9a-f]{64}$ ]] && plain_file "$file"; then
        printf '{"id":"%s","hash":"%s"}\n' "$id" "$name" >>"$tmp/done-removals"
      fi
    done
  done <"$tmp/done"
  while read -r id; do
    remove_verdict "$id"
  done <"$tmp/done"
  step verdicts-deleted
  while read -r id; do
    rm -rf "${runs:?}/${id:?}.submission.json" "${runs:?}/${id:?}.json" "${runs:?}/${id:?}.moves" \
      "${runs:?}/${id:?}.fetched" "${runs:?}/${id:?}".*.removal.json
  done <"$tmp/done"
  step deleted
  [ -s "$tmp/done-runs" ] || [ -s "$tmp/done-removals" ] || return 0
  jq -n --slurpfile runs "$tmp/done-runs" --slurpfile removals "$tmp/done-removals" \
    '{files: [], remove: [], done: {runs: $runs, removals: $removals}}' >"$tmp/change.json"
  store "$tmp/change.json"
  step done-sent
}

# the ids that have something in the place of a verdict
list_verdicts() { # <file>
  local file name
  for file in "$verdicts"/*.verdict.json; do
    name=${file##*/}
    if [[ $name =~ ^($ID)\.verdict\.json$ ]]; then echo "${BASH_REMATCH[1]}"; fi
  done >"$1"
}

# A run that is still here after publishing has no verdict that the lists take. What was there when they
# were built goes, so that the run is checked again; the count of the tries stays.
drop_unused_verdicts() { # <ids that had a verdict>
  local id
  while read -r id; do
    plain_file "$runs/$id.submission.json" || continue
    rm -rf "${verdicts:?}/${id:?}.verdict.json"
    say "$id: no usable verdict, the run is checked again"
  done <"$1"
}

publish() {
  local game options
  # the game of the image, never one that was downloaded: this part has the key
  game=${MICROPOLIS_CHECKER_GAME:-$(dirname "$0")/micropolis.jar}
  # before anything was ever fetched, the very first publish is still ahead
  if [ -z "$all" ] && [ -z "$(state_numbers)" ] && ! compgen -G "$runs/games/*.jar" >/dev/null &&
    ! compgen -G "$runs/*.json" >/dev/null; then
    say 'nothing to publish'
    return
  fi
  [ -f "$game" ] || die 'there is no game to build the lists with'
  load_state
  load_removals
  remember_removals
  prepare_input
  options=("--submissions=$runs" "--verdicts=$verdicts" "--out=$tmp/out")
  [ -z "$INPUT" ] || options+=("--entries=$INPUT")
  list_verdicts "$tmp/judged"
  java -XX:+UseSerialGC -XX:-UsePerfData -cp "$game" \
    micropolisj.presentation.playtest.verify.BuildLists "${options[@]}" || die 'the lists cannot be built'
  step built
  # first the state that knows that storing may end halfway, so that everything is sent again then
  save_state "$tmp/out/entries.pending.json"
  step pending-saved
  store_lists "$tmp/out"
  step stored
  save_state "$tmp/out/entries.json"
  step saved
  drop_removed
  finish "$tmp/out/done.json"
  drop_unused_verdicts "$tmp/judged"
}

# whether the file of $tmp/listed is a list of this path that the key of the checker signed
signed_as() { # <path>
  jq -j '.content | strings' "$tmp/listed" >"$tmp/content" 2>/dev/null &&
    jq -j '.signature | strings' "$tmp/listed" 2>/dev/null | openssl base64 -d -A >"$tmp/signature" 2>/dev/null &&
    { printf 'micropolis-scores-list\n'; cat "$tmp/content"; } |
    openssl dgst -sha256 -verify "$tmp/public.pem" -signature "$tmp/signature" >/dev/null 2>&1 &&
    [ "$(jq -r .path "$tmp/content" 2>/dev/null)" = "$1" ]
}

# some lists, picked by chance, as anybody gets them
check_lists() {
  local path status=0 looked=0
  newest_state
  [ -n "$STATE" ] || return 0
  openssl pkey -in "$MICROPOLIS_SCORE_KEY" -pubout -out "$tmp/public.pem" 2>/dev/null || die 'the key cannot sign'
  jq -r '.published | to_entries[] | select(.value != "") | .key' "$STATE" | shuf -n "$LISTS_CHECKED" \
    >"$tmp/checked" || return 1
  while read -r path; do
    looked=$((looked + 1))
    STATUS=
    if ! get "$server/lists/$path" "$(protocol_of "$server")" "$tmp/listed" 1000000 --max-time 20 ||
      [ "$STATUS" != 200 ]; then
      say "FINDING  lists/$path is answered with ${STATUS:-nothing}"
      status=1
    elif ! signed_as "$path"; then
      say "FINDING  lists/$path has no right signature or is another list"
      status=1
    fi
  done <"$tmp/checked"
  say "daily check: $looked lists looked at"
  return "$status"
}

# the check of the server from outside (check-installation.sh), which lies beside this script in the image
check_installation() {
  local script name arguments=()
  script=$(dirname "$0")/check-installation.sh
  [ -f "$script" ] || script=$(dirname "$0")/../check-installation.sh
  if [[ $server == https://* ]]; then
    name=${server#https://}
    arguments=("${name%%/*}")
  elif [ -n "${MICROPOLIS_SCORE_CHECK_ARGS:-}" ]; then
    read -r -a arguments <<<"$MICROPOLIS_SCORE_CHECK_ARGS"
  else
    say 'daily check: a server without https is one of a test, its installation is not checked'
    return 0
  fi
  timeout "$CHECK_SECONDS" bash "$script" "${arguments[@]}" >&2
}

# The backup of the entries for the case that this folder is lost: the newest complete state, the removals and
# the key, encrypted for the owner of the key entries/backup-key.asc. The server keeps one, in place of the one
# before, and can read none.
backup() {
  local key=$entries/backup-key.asc file
  plain_file "$key" || {
    say 'daily check: no backup-key.asc in the entries, no backup is made'
    return 0
  }
  newest_state
  [ -n "$STATE" ] || return 0
  STATUS=
  mkdir -m 700 "$tmp/gnupg"
  {
    printf '%s\n' backup-key.asc "${STATE##*/}" "$(basename "$STATE" .json).sha256"
    for file in "$entries"/removed-*; do
      if [[ ${file##*/} =~ ^removed-[0-9]{4}(-[0-9]{2}){2}-$ID$ ]]; then echo "${file##*/}"; fi
    done
  } >"$tmp/backup.names"
  if ! tar -C "$entries" -cf - -T "$tmp/backup.names" |
    gpg --homedir "$tmp/gnupg" --batch --quiet --yes --trust-model always --recipient-file "$key" \
      --output "$tmp/backup.gpg" --encrypt; then
    say 'FINDING  the backup of the entries cannot be encrypted for backup-key.asc'
    return 1
  fi
  if ! request POST backup.php "$tmp/stored" 10000 "$tmp/backup.gpg" application/octet-stream ||
    [ "$STATUS" != 204 ]; then
    say "FINDING  the backup of the entries is not kept: backup.php answered ${STATUS:-nothing}"
    return 1
  fi
  say "daily check: backup of $(wc -c <"$tmp/backup.gpg") bytes"
}

# The replay may start and fail every time, or give what the lists do not take: then runs pile up. A run
# that is still here after publishing is not decided, whatever lies beside it. Costs no request, so every
# start looks.
check_waiting() {
  local file name id fetched now oldest count=0
  now=$(date -u +%s)
  oldest=$now
  for file in "$runs"/*.submission.json; do
    name=${file##*/}
    { is_run_name "$name" && plain_file "$file"; } || continue
    id=${name%.submission.json}
    fetched=
    ! plain_file "$runs/$id.fetched" || read -r fetched <"$runs/$id.fetched" || true
    { [[ $fetched =~ ^[1-9][0-9]{0,11}$ ]] && [ $((now - fetched)) -gt $((WAITING_HOURS * 3600)) ]; } || continue
    count=$((count + 1))
    [ "$fetched" -ge "$oldest" ] || oldest=$fetched
  done
  [ "$count" -gt 0 ] || return 0
  say "FINDING  $count runs wait, the oldest for $(((now - oldest) / 86400)) days: the replay fails or cannot keep up"
  return 1
}

# The sign of life that the watcher reads (watch.gs): the time and the word good or bad. The server is checked
# at the first start of a day; a check that said bad is made again at the next start, so that a short failure
# does not stay for the day. What was found is in the log only.
alive() {
  local today day='' result='' content signature
  today=$(date -u +%F)
  if plain_file "$entries/daily-check"; then
    read -r day result <"$entries/daily-check" || true
  fi
  if [ "$day" != "$today" ] || [ "$result" != good ]; then
    result=good
    check_installation || result=bad
    check_lists || result=bad
    backup || result=bad
    say "daily check: $result"
    echo "$today $result" >"$entries/daily-check"
  fi
  check_waiting || result=bad
  content=$(jq -nc --arg updated "$(date -u +%Y-%m-%dT%H:%M:%SZ)" --arg check "$result" \
    '{path: "alive.json", updated: $updated, check: $check}')
  signature=$(printf 'micropolis-scores-list\n%s' "$content" |
    openssl dgst -sha256 -sign "$MICROPOLIS_SCORE_KEY" 2>/dev/null | openssl base64 -A) || die 'the key cannot sign'
  jq -nc --arg content "$content" --arg signature "$signature" '{content: $content, signature: $signature}' \
    >"$tmp/alive"
  jq -nc --rawfile text "$tmp/alive" '{path: "alive.json", text: $text}' >"$tmp/one"
  store_files "$tmp/one"
}

case $command in
  fetch)
    fetch_work
    write_removals
    write_runs
    fetch_games
    step game-ready
    ;;
  publish) publish ;;
  alive) alive ;;
  *) die "$usage" ;;
esac
