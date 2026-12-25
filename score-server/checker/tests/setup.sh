# shellcheck shell=bash
# The score server, the releases and the helpers of the test of the checker.

free_port() {
  php <<'PHP'
<?php $socket = stream_socket_server('tcp://127.0.0.1:0');
echo substr(strrchr(stream_socket_get_name($socket, false), ':'), 1);
PHP
}

serve() { # <port> <log> <php -S arguments...>
  local port=$1 log=$2
  shift 2
  PHP_CLI_SERVER_WORKERS=4 php -d display_errors=0 -d post_max_size=8M -S "127.0.0.1:$port" "$@" >>"$log" 2>&1 &
  servers+=($!)
  curl -s -o /dev/null --retry 20 --retry-connrefused --retry-delay 1 "http://127.0.0.1:$port/"
}

check() { # <name> <expected> <actual>
  if [ "$2" = "$3" ]; then
    echo "ok    $1"
  else
    echo "FAIL  $1: expected $2, got $3"
    failures=$((failures + 1))
  fi
}

# the score server
app=$work/app
mkdir "$app"
cp -r "$repo/score-server/public" "$repo/score-server/src" "$app/"
mkdir -p "$app/public/lists"
# PKCS#8, which the game reads
openssl genpkey -algorithm EC -pkeyopt ec_paramgen_curve:P-256 -out "$work/checker.key"
openssl ec -in "$work/checker.key" -pubout -out "$app/scores-public.pem" 2>/dev/null
printf "<?php\n\nreturn ['submissionsPerHour' => 100000, 'requestsPerHour' => 100000];\n" >"$app/config.php"
port=$(free_port)
serve "$port" "$work/server.log" -t "$app/public"

# the releases: 3.12.0 has its files, 3.13.0 only its tag, 3.11.0 is older than the checker accepts
releases=$work/releases/micropolis
mkdir -p "$releases.git/info" "$releases/releases/download/v3.12.0"
printf '%s refs/tags/%s\n' 0001 v3.11.0 0002 v3.12.0 0003 'v3.12.0^{}' 0004 v3.13.0 >"$releases.git/info/refs"
ln -s "$jar" "$releases/releases/download/v3.12.0/micropolis-3.12.0.jar"
printf '%s  micropolis-3.12.0.jar\n' "$(sha256sum <"$jar" | cut -d ' ' -f 1)" \
  >"$releases/releases/download/v3.12.0/SHA256SUMS"
releases_port=$(free_port)
serve "$releases_port" "$work/releases.log" -t "$work/releases"

export MICROPOLIS_SCORE_SERVER=http://127.0.0.1:$port
export MICROPOLIS_SCORE_KEY=$work/checker.key
export MICROPOLIS_RELEASES=http://127.0.0.1:$releases_port/micropolis
# outside of the image, which holds it, the courier is given the game that builds the lists
export MICROPOLIS_CHECKER_GAME=$jar

runs=$work/runs verdicts=$work/verdicts entries=$work/entries lists=$app/public/lists
mkdir "$runs" "$verdicts" "$entries"

courier() { # <command and option>...
  bash "$here/courier.sh" "$@" "$runs" "$verdicts" "$entries" >>"$work/courier.log" 2>&1
}
replay() { bash "$here/replay.sh" "$runs" "$verdicts" >>"$work/courier.log" 2>&1; }
cycle() { courier fetch && replay && courier publish; }
status() { local result=0; "$@" || result=$?; echo "$result"; } # <command...>

value=$(cat "$record/town.value")
encoded() { basenc --base64url -w 0 "$record/$1.moves" | tr -d '='; } # <name>
moves=$(encoded town)
# a record of its own for each run that the tests send, as a list takes one only once
moves_of() { # <number>
  local longer=$(($1 % 16))
  if [ "$longer" = 0 ]; then
    echo "$moves"
  else
    encoded "town-$longer"
  fi
}
board=after-10-years/none/modern/easy
list=$lists/$board/all/everyone

run_id() { printf '00000000-0000-4000-8000-%012d' "$1"; }
secret_of() { printf '%s' "$1" | sha256sum | cut -d ' ' -f 1; }
post() { # <script> <body>: fails unless the server takes it
  printf '%s' "$2" | curl -s -f -o /dev/null -H 'X-Micropolis-Score: 1' --data-binary @- "http://127.0.0.1:$port/$1"
}
submit() { # <number> <game> <value> [<moves>]
  local run key
  run=$(run_id "$1")
  key=$(secret_of "$(secret_of "$run")")
  printf 'protocol=1&id=%s&key=%s&game=%s&board=%s&value=%s&name=12-63-4821&platform=desktop&moves=%s' \
    "$run" "$key" "$2" "$board" "$3" "${4:-$(moves_of "$1")}" >"$work/body"
  post submit.php "$(cat "$work/body")"
}
ask_removal() { # <number>
  local run
  run=$(run_id "$1")
  post delete.php "id=$run&secret=$(secret_of "$run")"
}

content() { jq -c ".content | fromjson | $2" "$1" 2>/dev/null || echo missing; } # <file> <filter>
told() { content "$lists/status/$(run_id "$1").json" '.reason // .state' | tr -d '"'; } # <number>
# all lists and statuses without their times and signatures
dump() {
  local file
  (cd "$lists" && find . -name '*.json' | sort) | while read -r file; do
    printf '%s %s\n' "$file" "$(content "$lists/$file" 'del(.updated)')"
  done
}
count() { find "$1" -maxdepth 1 -type f -name "$2" 2>/dev/null | wc -l | tr -d ' '; } # <folder> <name>
waiting() { find "$app/state" -type f -name '*-4000-8000-*' | wc -l | tr -d ' '; }
