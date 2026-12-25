#!/usr/bin/env bash
# Tests the score server from outside: copies it into a temporary folder, starts it in PHP's own web
# server on a free port of this computer, sends requests with curl and checks the status and the files.
# Needs PHP with OpenSSL, curl, git, jq, openssl and unzip; the checks against Apache and an FTP server need docker too. The checks of
# each topic are in tests/.
set -euo pipefail
cd "$(dirname "$0")"
source_folder=$PWD

work=$(mktemp -d)
app=$work/app
state=$app/state
failures=0
server=

stop() {
  if [ -n "$server" ]; then
    kill "$server" 2>/dev/null || true
    wait "$server" 2>/dev/null || true
    server=
  fi
}
trap 'stop; stop_apache; stop_ftp; chmod -R u+w "$work"; rm -rf "$work"' EXIT

# shellcheck source=tests/apache.sh
. "$source_folder/tests/apache.sh"
# shellcheck source=tests/installation.sh
. "$source_folder/tests/installation.sh"
# shellcheck source=tests/daily.sh
. "$source_folder/tests/daily.sh"
# shellcheck source=tests/deploy.sh
. "$source_folder/tests/deploy.sh"

free_port() {
  php <<'PHP'
<?php $socket = stream_socket_server('tcp://127.0.0.1:0');
echo substr(strrchr(stream_socket_get_name($socket, false), ':'), 1);
PHP
}

mkdir "$app"
for folder in public src; do
  if [ -d "$folder" ]; then cp -r "$folder" "$app/"; else mkdir "$app/$folder"; fi
done
# Before each request: a test may name the address of its sender. At the end of it: whether the script
# could still read this file outside its folder, and its time limit.
cat >"$work/probe.php" <<PHP
<?php
\$_SERVER['REMOTE_ADDR'] = \$_SERVER['HTTP_X_TEST_ADDRESS'] ?? \$_SERVER['REMOTE_ADDR'];
register_shutdown_function(static function () {
    file_put_contents('php://stderr', @is_readable('$work/probe.php') ? "outside open\n" : "outside closed\n");
    file_put_contents('php://stderr', 'time limit ' . ini_get('max_execution_time') . "\n");
});
PHP
# key pairs of the test alone: the checker's, the spare one and a stranger's
for name in checker spare stranger; do
  openssl ecparam -name prime256v1 -genkey -noout -out "$work/$name.key"
done
openssl ec -in "$work/checker.key" -pubout -out "$app/scores-public.pem" 2>/dev/null
openssl ec -in "$work/spare.key" -pubout -out "$app/scores-public-spare.pem" 2>/dev/null
# limits that no test reaches unless it lowers one
open_limits="'submissionsPerHour' => 100000, 'requestsPerHour' => 100000, 'submissionsPerDay' => 100000,
  'waitingRuns' => 100000, 'stateBytes' => 1000000000, 'removalRequests' => 100000, 'senders' => 100000"
limits() { # [<PHP array entries>]: writes config.php with these limits, all others out of reach
  printf '<?php\n\nreturn [%s, %s];\n' "$open_limits" "${1:-}" >"$app/config.php"
}
limits

port=$(free_port)
url="http://127.0.0.1:$port"

start() { # [<command to run the server in>...]
  PHP_CLI_SERVER_WORKERS=4 "$@" php -d display_errors=0 -d post_max_size=8M -d opcache.enable=0 \
    -d "error_log=$work/errors.log" -d "auto_prepend_file=$work/probe.php" -S "127.0.0.1:$port" \
    -t "$app/public" >>"$work/log" 2>&1 &
  server=$!
  curl -s -o /dev/null --retry 20 --retry-connrefused --retry-delay 1 "$url/"
}
start

check() { # <name> <expected> <actual>
  if [ "$2" = "$3" ]; then
    echo "ok    $1"
  else
    echo "FAIL  $1: expected $2, got $3"
    failures=$((failures + 1))
  fi
}

post() { # <script> <curl arguments...>: prints the status
  local script=$1
  shift
  curl -s -m 10 -o /dev/null -w '%{http_code}' -H 'X-Micropolis-Score: 1' "$@" "$url/$script"
}

# the number of files the server has written
files() { find "$app" -type f ! -name '*.php' | wc -l | tr -d ' '; }

id=8f14e45f-ceea-467f-a0e6-1b2c3d4e5f60
secret=$(printf 'a%.0s' {1..64})
key=$(printf '%s' "$secret" | sha256sum | cut -d ' ' -f 1)
# the SHA-256 of a group code as the game sends it, in capitals without hyphens (GroupCodeTest)
group=$(printf '0123456789ABCDEFP' | sha256sum | cut -d ' ' -f 1)

# the fields of a right submission, in the order of the README
names=(protocol id key game board value name platform country group moves)
declare -A good=(
  [protocol]=1 [id]=$id [key]=$key [game]=3.11.0 [board]=after-10-years/none/modern/medium
  [value]=1554 [name]=12-63-4821 [platform]=desktop [country]=DE [group]=$group [moves]=AAECAwQ
)

body() { # [<field> <value as sent>]: the fields of a right submission, one of them replaced
  local name sent=
  for name in "${names[@]}"; do
    if [ "$name" = "${1:-}" ]; then
      sent+="&$name=$2"
    else
      sent+="&$name=${good[$name]}"
    fi
  done
  printf '%s' "${sent#&}"
}

without() { # <field>: the fields without this one
  body | tr '&' '\n' | grep -v "^$1=" | paste -sd '&'
}

submit() { # <body>: prints the status
  printf '%s' "$1" >"$work/body"
  post submit.php --data-binary "@$work/body"
}

# shellcheck source=tests/submit.sh
. "$source_folder/tests/submit.sh"
# shellcheck source=tests/remove.sh
. "$source_folder/tests/remove.sh"
# shellcheck source=tests/signing.sh
. "$source_folder/tests/signing.sh"
# against Apache in a container, meanwhile, as it takes a while and shares nothing with the other parts
test_apache >"$work/apache.out" 2>&1 &
apache=$!

# shellcheck source=tests/signed.sh
. "$source_folder/tests/signed.sh"
# shellcheck source=tests/fetch.sh
. "$source_folder/tests/fetch.sh"
# shellcheck source=tests/store.sh
. "$source_folder/tests/store.sh"
# shellcheck source=tests/limits.sh
. "$source_folder/tests/limits.sh"
# shellcheck source=tests/room.sh
. "$source_folder/tests/room.sh"
# shellcheck source=tests/checker.sh
. "$source_folder/tests/checker.sh"
# shellcheck source=tests/cleaning.sh
. "$source_folder/tests/cleaning.sh"
# shellcheck source=tests/package.sh
. "$source_folder/tests/package.sh"
test_deploy "$work/one.zip" >"$work/deploy.out" 2>&1 &
deploy=$!
# shellcheck source=tests/code.sh
. "$source_folder/tests/code.sh"

apache_status=0
wait "$apache" || apache_status=$?
cat "$work/apache.out"
failures=$((failures + apache_status))
deploy_status=0
wait "$deploy" || deploy_status=$?
cat "$work/deploy.out"
failures=$((failures + deploy_status))

[ "$failures" -eq 0 ] || { tail -n 20 "$work/log"; echo "$failures checks failed"; exit 1; }
