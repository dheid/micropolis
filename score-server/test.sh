#!/usr/bin/env bash
# Tests the score server from outside: copies it into a temporary folder, starts it in PHP's own web
# server on a free port of this computer, sends requests with curl and checks the status and the files.
# Needs PHP and curl.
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
trap 'stop; chmod -R u+w "$work"; rm -rf "$work"' EXIT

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
# at the end of each request: whether the script could still read this file outside its folder
cat >"$work/probe.php" <<PHP
<?php
register_shutdown_function(static function () {
    file_put_contents('php://stderr', @is_readable('$work/probe.php') ? "outside open\n" : "outside closed\n");
});
PHP
port=$(free_port)
url="http://127.0.0.1:$port"
php -d display_errors=0 -d post_max_size=8M -d "error_log=$work/errors.log" \
  -d "auto_prepend_file=$work/probe.php" -S "127.0.0.1:$port" -t "$app/public" >"$work/log" 2>&1 &
server=$!
curl -s -o /dev/null --retry 20 --retry-connrefused --retry-delay 1 "$url/"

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
  curl -s -o /dev/null -w '%{http_code}' -H 'X-Micropolis-Score: 1' "$@" "$url/$script"
}

# the number of files the server has written
files() { find "$app" -type f ! -name '*.php' | wc -l | tr -d ' '; }

id=8f14e45f-ceea-467f-a0e6-1b2c3d4e5f60
secret=$(printf 'a%.0s' {1..64})
key=$(printf '%s' "$secret" | sha256sum | cut -d ' ' -f 1)
group=$(printf 'group' | sha256sum | cut -d ' ' -f 1)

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

echo '# checking the fields'
check 'takes a right submission' 204 "$(submit "$(body)")"
check 'takes one without a country' 204 "$(submit "$(without country | sed "s/$id/00000000-0000-4000-8000-000000000001/")")"
check 'takes one without a group' 204 "$(submit "$(without group | sed "s/$id/00000000-0000-4000-8000-000000000002/")")"
number=10
for board in race-to-100-000/none/classic/hard scenario/san-francisco/modern/easy weekly/2026-w52/modern/medium \
  after-25-years/none/classic/easy after-50-years/none/modern/hard race-to-10-000/none/modern/easy \
  race-to-50-000/none/modern/easy; do
  number=$((number + 1))
  check "takes the board $board" 204 \
    "$(submit "$(body board "$board" | sed "s/$id/00000000-0000-4000-8000-0000000000$number/")")"
done
for value in 0 2147483647; do
  number=$((number + 1))
  check "takes the value $value" 204 \
    "$(submit "$(body value "$value" | sed "s/$id/00000000-0000-4000-8000-0000000000$number/")")"
done

before=$(files)
refused() { # <what> <body>
  check "refuses $1" 400 "$(submit "$2")"
}
for name in "${names[@]}"; do
  value=${good[$name]}
  refused "$name with a line break at its end" "$(body "$name" "$value%0A")"
  refused "$name with a zero byte" "$(body "$name" "$value%00")"
  refused "$name as a list" "$(without "$name")&$name%5B%5D=$value"
  refused "$name with a way up" "$(body "$name" "..%2F..%2Fx")"
  refused "$name with an absolute path" "$(body "$name" "%2Fetc%2Fpasswd")"
  refused "$name with a stream" "$(body "$name" "php%3A%2F%2Finput")"
  refused "$name twice" "$(body)&$name=$value"
  refused "an empty $name" "$(body "$name" "")"
done
for name in protocol id key game board value name platform moves; do
  refused "a submission without $name" "$(without "$name")"
done
refused 'an unknown field' "$(body)&city=x"
refused 'a field without a value' "$(body)&country"
# within the number of fields, which alone would refuse the two above
refused 'a second id in the place of another field' "$(without country)&id=$id"
refused 'an unknown field in the place of another one' "$(without group)&city="
refused 'an empty body' ''
refused 'protocol 2' "$(body protocol 2)"
refused 'an id that is no UUID' "$(body id 8f14e45fceea467fa0e61b2c3d4e5f60)"
refused 'an id in capitals' "$(body id "${id^^}")"
refused 'a short key' "$(body key "${key:1}")"
refused 'a version of two numbers' "$(body game 3.11)"
for board in after-10-years/x/modern/medium after-11-years/none/modern/medium scenario/none/modern/easy \
  scenario/San-Francisco/modern/easy "scenario/$(printf 'a%.0s' {1..49})/modern/easy" \
  weekly/none/modern/medium weekly/2026-52/modern/medium after-10-years/none/both/medium \
  after-10-years/none/modern/expert after-10-years/none/modern after_10_years/none/modern/medium \
  after-10-years/none/modern/medium/x; do
  refused "the board $board" "$(body board "$board")"
done
for value in -1 %2B1 01 1.5 1e3 2147483648 99999999999999999999; do
  refused "the value $value" "$(body value "$value")"
done
for name in 1-2 1-2-999 1-2-10000 01-2-1000 1000-2-1000 a-2-1000; do
  refused "the name $name" "$(body name "$name")"
done
refused 'another platform' "$(body platform ios)"
refused 'a country in small letters' "$(body country de)"
refused 'a group that is no hash' "$(body group friends)"
refused 'moves with padding' "$(body moves AAE%3D)"
refused 'moves of the other alphabet' "$(body moves AA%2FA)"
refused 'moves that are no Base64' "$(body moves AAECA)"
check 'refuses a file for a field' 400 "$(post submit.php -F "moves=@$source_folder/test.sh")"
check 'refuses a form in parts' 400 "$(post submit.php -F protocol=1)"
check 'refuses another content type' 400 "$(post submit.php -H 'Content-Type: application/json' -d "$(body)")"

# 1 MiB of moves is 1,398,102 characters
head -c 1398102 /dev/zero | tr '\0' 'A' >"$work/mebibyte"
check 'takes moves of 1 MiB' 204 \
  "$(submit "$(without moves | sed "s/$id/00000000-0000-4000-8000-000000000099/")&moves=$(cat "$work/mebibyte")")"
before=$(files)
check 'refuses moves of more than 1 MiB' 413 "$(submit "$(without moves)&moves=$(cat "$work/mebibyte")A")"
check 'refuses a request that is too large' 413 "$(submit "$(body)&x=$(cat "$work/mebibyte")$(head -c 200000 "$work/mebibyte")")"
check 'refuses a too large request without a length' 413 "$(cat "$work/mebibyte" "$work/mebibyte" |
  post submit.php -H 'Transfer-Encoding: chunked' --data-binary @-)"

check 'refuses to be read' 405 "$(post submit.php -G)"
check 'refuses another method' 405 "$(post submit.php -X PUT -d "$(body)")"
check 'names the allowed method' 'Allow: POST' "$(curl -s -D - -o /dev/null "$url/submit.php" | grep -i '^allow' | tr -d '\r')"
check 'refuses requests of web pages' 403 "$(curl -s -o /dev/null -w '%{http_code}' -d "$(body)" "$url/submit.php")"
check 'refuses another value of the header' 403 \
  "$(curl -s -o /dev/null -w '%{http_code}' -H 'X-Micropolis-Score: 2' -d "$(body)" "$url/submit.php")"
check 'answers without content' '' "$(curl -s -H 'X-Micropolis-Score: 1' -d "$(body board x)" "$url/submit.php")"
check 'writes nothing for what it refuses' "$before" "$(files)"
check 'locks itself into its folder' 'outside closed' "$(grep -o 'outside .*' "$work/log" | sort -u)"


echo '# storing'
pending=$state/pending
rm -rf "$state"

stored() { # <member>: the value of the waiting run of $id as JSON, nothing if there is none
  php -- "$pending/$id.json" "$1" <<'PHP'
<?php $run = json_decode((string) @file_get_contents($argv[1]), true);
if (isset($run[$argv[2]])) {
    echo json_encode($run[$argv[2]], JSON_UNESCAPED_SLASHES);
}
PHP
}

members() {
  php -- "$pending/$id.json" <<'PHP'
<?php echo implode(' ', array_keys(json_decode((string) @file_get_contents($argv[1]), true) ?? []));
PHP
}

day=$(date -u +%F)
submit "$(body)" >/dev/null
check 'keeps a right submission' yes "$([ -f "$pending/$id.json" ] && echo yes || echo no)"
check 'keeps the fields, the day and no protocol' \
  'id key game board value name platform country group day moves' "$(members)"
check 'keeps the board' '"after-10-years/none/modern/medium"' "$(stored board)"
check 'keeps the value as a number' 1554 "$(stored value)"
check 'keeps the key' "\"$key\"" "$(stored key)"
check 'keeps the moves' '"AAECAwQ"' "$(stored moves)"
check 'notes the day, not the time' "\"$day\"" "$(stored day)"
check 'lets nobody else read a run' 600 "$(stat -c %a "$pending/$id.json" 2>/dev/null)"
check 'lets nobody else into the folders' '700 700' "$(stat -c %a "$state" "$pending" 2>/dev/null | paste -sd ' ')"
check 'answers the same id again' 204 "$(submit "$(body value 9999)")"
check 'changes nothing for the same id' 1554 "$(stored value)"
check 'gives one submission for one id' "$id.json" "$(ls -A "$pending" 2>/dev/null)"

: >"$work/errors.log"
chmod 500 "$pending" 2>/dev/null || true
check 'says that it cannot keep a run' 503 "$(submit "$(body id 00000000-0000-4000-8000-000000000003)")"
chmod 700 "$pending" 2>/dev/null || true
check 'logs the failure' yes "$(grep -q 'Score server:' "$work/errors.log" && echo yes || echo no)"
check 'logs no address and nothing of the request' no \
  "$(grep -qE "127\.0\.0|00000000-0000-4000|after-10-years|AAECAwQ|$key" "$work/errors.log" && echo yes || echo no)"
check 'stores no address of a sender' no \
  "$(grep -rqF 127.0.0 "$state" 2>/dev/null && echo yes || echo no)"


echo '# removing'
rm -rf "$state"
deletions=$state/deletions
wrong=$(printf 'b%.0s' {1..64})
other=$(printf 'c%.0s' {1..64})
unknown=99999999-9999-4999-8999-999999999999

remove() { # <body>: prints the status
  post delete.php -d "$1"
}

answer() { # <body>: status, headers without the date and body of the answer
  curl -s -i -H 'X-Micropolis-Score: 1' -d "$1" "$url/delete.php" | grep -vi '^date:' | tr -d '\r'
}

request() { # <id> <secret>: the file of a request for removal
  printf '%s/%s.%s.json' "$deletions" "$1" "$(printf '%s' "$2" | sha256sum | cut -d ' ' -f 1)"
}

exists() { if [ -f "$1" ]; then echo yes; else echo no; fi; }

submit "$(body)" >/dev/null
cp "$pending/$id.json" "$work/waiting.json"
for_wrong_key=$(answer "id=$id&secret=$wrong")
check 'leaves a waiting run for a wrong key' yes \
  "$(if cmp -s "$pending/$id.json" "$work/waiting.json"; then echo yes; else echo no; fi)"
check 'keeps the request for the checker' "{\"id\":\"$id\",\"secret\":\"$wrong\"}" "$(cat "$(request $id "$wrong")" 2>/dev/null)"
for_unknown_id=$(answer "id=$unknown&secret=$secret")
check 'keeps a request for an unknown id' yes "$(exists "$(request $unknown "$secret")")"
for_right_key=$(answer "id=$id&secret=$secret")
check 'deletes a waiting run at once for the right key' no "$(exists "$pending/$id.json")"
check 'keeps the request for the checker, which may have fetched the run before' yes "$(exists "$(request $id "$secret")")"
check 'answers without content' 'HTTP/1.1 204 No Content' "$(head -n 1 <<<"$for_right_key")"
check 'answers a wrong key like the right one' "$for_right_key" "$for_wrong_key"
check 'answers an unknown id like the right key' "$for_right_key" "$for_unknown_id"

remove "id=$id&secret=$other" >/dev/null
check 'lets no request replace another one' yes "$(exists "$(request $id "$wrong")")"
check 'keeps each request' 4 "$(find "$deletions" -type f 2>/dev/null | wc -l | tr -d ' ')"
remove "id=$id&secret=$other" >/dev/null
check 'keeps a repeated request once' 4 "$(find "$deletions" -type f 2>/dev/null | wc -l | tr -d ' ')"
check 'lets nobody else read a request' 600 "$(stat -c %a "$(request $id "$other")" 2>/dev/null)"
check 'lets nobody else into the folder' 700 "$(stat -c %a "$deletions" 2>/dev/null)"

before=$(files)
refused_removal() { # <what> <body>
  check "refuses $1" 400 "$(remove "$2")"
}
for bad in '%0A' '%00'; do
  refused_removal "a removal with $bad after the id" "id=$id$bad&secret=$secret"
  refused_removal "a removal with $bad after the secret" "id=$id&secret=$secret$bad"
done
for bad in '' '..%2F..%2Fx' '%2Fetc%2Fpasswd' 'php%3A%2F%2Finput' "..%2Fpending%2F$id"; do
  refused_removal "the id '$bad'" "id=$bad&secret=$secret"
  refused_removal "the secret '$bad'" "id=$id&secret=$bad"
done
refused_removal 'the id as a list' "id%5B%5D=$id&secret=$secret"
refused_removal 'the secret as a list' "id=$id&secret%5B%5D=$secret"
refused_removal 'a removal without an id' "secret=$secret"
refused_removal 'a removal without a secret' "id=$id"
refused_removal 'the id twice' "id=$id&secret=$secret&id=$id"
refused_removal 'an unknown field in a removal' "id=$id&secret=$secret&key=$key"
echo secret >"$work/upload"
check 'refuses a file for a removal' 400 "$(post delete.php -F "secret=@$work/upload")"
check 'refuses another content type for a removal' 400 \
  "$(post delete.php -H 'Content-Type: text/plain' -d "id=$id&secret=$secret")"
check 'refuses a removal that is too large' 413 "$(remove "id=$id&secret=$(head -c 3000 "$work/mebibyte")")"
check 'refuses to remove by reading' 405 "$(post delete.php -G)"
check 'refuses removals of web pages' 403 \
  "$(curl -s -o /dev/null -w '%{http_code}' -d "id=$id&secret=$secret" "$url/delete.php")"
check 'writes nothing for a removal it refuses' "$before" "$(files)"

: >"$work/errors.log"
chmod 500 "$deletions" 2>/dev/null || true
check 'says that it cannot keep a request' 503 "$(remove "id=$unknown&secret=$wrong")"
chmod 700 "$deletions" 2>/dev/null || true
check 'logs no address and nothing of a removal' no \
  "$(grep -qE "127\.0\.0|$unknown|$wrong" "$work/errors.log" && echo yes || echo no)"
check 'stores no address of a sender of a removal' no \
  "$(grep -rqF 127.0.0 "$state" 2>/dev/null && echo yes || echo no)"

echo '# the code'
cd "$source_folder"
check 'turns no data into commands and asks no other server' '' \
  "$(grep -rnE 'unserialize|eval|exec|system|passthru|popen|proc_open|assert|curl_|fsockopen' \
    --include='*.php' . || true)"
check 'includes no file named by a variable' '' \
  "$(grep -rnE '^[^/*]*\b(include|require)(_once)?\b[^;]*\$' --include='*.php' . || true)"
check 'reads no address of a sender' '' \
  "$(grep -rnE 'REMOTE_ADDR|FORWARDED|CLIENT_IP' --include='*.php' . || true)"
check 'narrows open_basedir before anything else' '' \
  "$(for script in public/*.php; do
    first=$(grep -vE '^(<\?php|//|declare\(|use |$)' "$script" | head -n 1)
    [ "$first" = "ini_set('open_basedir', dirname(__DIR__));" ] || echo "$script"
  done)"

[ "$failures" -eq 0 ] || { tail -n 20 "$work/log"; echo "$failures checks failed"; exit 1; }
