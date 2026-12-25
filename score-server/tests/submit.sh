# shellcheck shell=bash
# The fields of submit.php. Sourced by ../test.sh.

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
