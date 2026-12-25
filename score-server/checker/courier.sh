#!/usr/bin/env bash
# The part of the checker that talks to the score server and holds the key (../README.md, "The checker").
# It never decodes the moves of a run: that is the work of replay.sh, which has no key and no network.
#
#   courier.sh fetch|publish <runs> <verdicts> <entries>
#
# MICROPOLIS_SCORE_SERVER      address of the score server (https, or http on this computer)
# MICROPOLIS_SCORE_KEY         file of the private key
# MICROPOLIS_RELEASES          address of the repository with the releases of the game
# MICROPOLIS_SCORE_FIRST_START 1 allows the very first publish, without any entries
set -euo pipefail
# shellcheck source=common.sh
. "$(dirname "$0")/common.sh"

# the first release whose games can publish a run; change it only here
readonly OLDEST_GAME=3.12.0
readonly CHECKER_PACKAGE=micropolisj/presentation/playtest/verify
readonly DOWNLOADS_A_FETCH=3
# complete states of the entries that are kept
readonly STATES_KEPT=10
# the server takes 6,000,000 bytes a request; what is left is for the frame around the files
readonly BATCH_BYTES=5800000

# called after each step; the test replaces it to kill the courier there
declare -F step >/dev/null || step() { :; }

[ $# -eq 4 ] || die 'usage: courier.sh fetch|publish <runs> <verdicts> <entries>'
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
request() { # <method> <script with query> <answer> <largest size> [<file with the body>]
  local method=$1 script=$2 answer=$3 limit=$4 body=${5:-/dev/null} time signature data=()
  [ -z "${5:-}" ] || data=(-H 'Content-Type: application/json' --data-binary "@$5")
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
  local version=$1 name=micropolis-$1.jar target expected class status=0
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
    grep -qF "$CHECKER_PACKAGE/$class.class" "$tmp/classes" || return 2
  done
  # music, pictures and native libraries are most of the game, and no replay needs them; 12: none there
  zip -q -d "$tmp/$name" '*.mp3' '*.ogg' '*.wav' '*.png' '*.jpg' '*.gif' '*.ttf' '*.otf' '*.so' '*.dll' \
    '*.dylib' '*.jnilib' || status=$?
  [ "$status" = 0 ] || [ "$status" = 12 ] || return 1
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
    ! plain_file "$verdicts/$id.verdict.json" || continue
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

# the newest complete game in runs/games, or nothing
newest_game() {
  local file version newest=
  for file in "$runs"/games/micropolis-*.jar; do
    version=${file##*/micropolis-}
    version=${version%.jar}
    { [[ $version =~ ^$VERSION$ ]] && game_complete "$runs" "$version"; } || continue
    if [ -z "$newest" ] || older "$newest" "$version"; then
      newest=$version
    fi
  done
  printf '%s\n' "$newest"
}

# the lists are built by a game, also when only a removal waits and no run brought one
ensure_a_game() {
  local version status
  [ -z "$(newest_game)" ] || return 0
  compgen -G "$runs/*.json" >/dev/null || return 0
  list_tags || return 0
  sort -t . -k 1,1nr -k 2,2nr -k 3,3nr "$tmp/tags" >"$tmp/newest-first"
  while read -r version; do
    ! older "$version" "$OLDEST_GAME" || break
    status=0
    keep_game "$version" || status=$?
    [ "$status" = 2 ] || break
  done <"$tmp/newest-first"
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

# sets STATE to the newest complete state, or to nothing at the very first start. It never starts from
# nothing otherwise, because that would empty all lists.
load_state() {
  local numbers number
  STATE=
  numbers=$(state_numbers) || die 'the folder of the entries cannot be read'
  for number in $numbers; do
    if state_complete "$number"; then
      STATE=$entries/state-$number.json
      return
    fi
  done
  [ -z "$numbers" ] || die 'no state of the entries is complete (README.md, "After a failure")'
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
      "${runs:?}/${id:?}".*.removal.json
  done <"$tmp/done"
  step deleted
  [ -s "$tmp/done-runs" ] || [ -s "$tmp/done-removals" ] || return 0
  jq -n --slurpfile runs "$tmp/done-runs" --slurpfile removals "$tmp/done-removals" \
    '{files: [], remove: [], done: {runs: $runs, removals: $removals}}' >"$tmp/change.json"
  store "$tmp/change.json"
  step done-sent
}

publish() {
  local game options
  game=$(newest_game)
  if [ -z "$game" ]; then
    ! compgen -G "$runs/*.json" >/dev/null || die 'no game in runs/games to build the lists with'
    say 'nothing to publish'
    return
  fi
  load_state
  options=("--submissions=$runs" "--verdicts=$verdicts" "--out=$tmp/out")
  [ -z "$STATE" ] || options+=("--entries=$STATE")
  # read at once: a mounted bucket is slow to read in small pieces
  cp "$(game_jar "$runs" "$game")" "$tmp/game.jar" || die 'the game cannot be read'
  java -XX:+UseSerialGC -XX:-UsePerfData -cp "$tmp/game.jar" \
    micropolisj.presentation.playtest.verify.BuildLists "${options[@]}" || die 'the lists cannot be built'
  step built
  # first the state that knows that storing may end halfway, so that everything is sent again then
  save_state "$tmp/out/entries.pending.json"
  step pending-saved
  store_lists "$tmp/out"
  step stored
  save_state "$tmp/out/entries.json"
  step saved
  finish "$tmp/out/done.json"
}

case $command in
  fetch)
    fetch_work
    write_removals
    write_runs
    fetch_games
    ensure_a_game
    step game-ready
    ;;
  publish) publish ;;
  *) die 'usage: courier.sh fetch|publish <runs> <verdicts> <entries>' ;;
esac
