# shellcheck shell=bash
# The limits for the senders. Sourced by ../test.sh.

echo '# limits for senders'

numbered() { # <number>: the id of a run of its own
  printf '00000000-0000-4000-8000-%012d' "$1"
}

run() { # <number> [<address>]: submits a right run of its own, prints the status
  body | sed "s/$id/$(numbered "$1")/" >"$work/body.$1"
  post submit.php -H "X-Test-Address: ${2:-192.0.2.1}" --data-binary "@$work/body.$1"
}

ask() { # <secret letter> [<address>]: asks to remove an unknown run, prints the status
  post delete.php -H "X-Test-Address: ${2:-192.0.2.1}" -d "id=$unknown&secret=$(printf "$1%.0s" {1..64})"
}

runs() { # <from> <to> [<address>]: submits these runs, prints each status once with its count
  local n
  for n in $(seq "$1" "$2"); do
    run "$n" "${3:-}"
    echo
  done | uniq -c | xargs
}

too_large_without_length() { # <script> <bytes> <curl arguments...>: the status of a body without Content-Length
  local script=$1 bytes=$2
  shift 2
  head -c "$bytes" /dev/zero | tr '\0' x |
    curl -s -o /dev/null -w '%{http_code}' -H 'Transfer-Encoding: chunked' -X POST "$@" --data-binary @- "$url/$script"
}

# moves the times of all that is remembered into the past
age_limits() { # <seconds>
  jq -c --argjson by "$1" '.day |= map(. - $by) | .senders |= with_entries(.value[0] -= $by)' \
    "$state/limits.json" >"$work/limits.json" && cp "$work/limits.json" "$state/limits.json" || true
}

defaults() { # prints the limits of a server without a config.php
  mkdir -p "$work/plain"
  cp -r "$app/src" "$work/plain/"
  php -- "$work/plain" 2>&1 <<'PHP'
<?php require $argv[1] . '/src/Settings.php';
echo json_encode(Micropolis\Score\Settings::load());
PHP
}
check 'has the limits of the issue without a configuration' \
  '{"submissionsPerHour":20,"requestsPerHour":60,"submissionsPerDay":1000,"waitingRuns":500,"stateBytes":200000000,"removalRequests":2000,"senders":10000}' \
  "$(defaults)"
check 'has an example with these values' "$(defaults)" \
  "$(php -- "$source_folder/config.example.php" 2>&1 <<'PHP'
<?php echo json_encode(require $argv[1]);
PHP
)"

rm -rf "${state:?}" "${app:?}/config.php"
check 'takes 20 submissions of a sender in an hour' '20 204 1 429' "$(runs 1 21)"
check 'takes 60 other requests of a sender in an hour' '60 204 1 429' \
  "$(for _ in {1..61}; do ask b; echo; done | uniq -c | xargs)"

rm -rf "${state:?}"
limits "'submissionsPerHour' => 3, 'requestsPerHour' => 2"
runs 1 3 >/dev/null
check 'refuses a sender beyond its limit' 429 "$(run 4)"
check 'counts another sender on its own' 204 "$(run 5 192.0.2.2)"
check 'counts requests for removal apart from submissions' '204 204 429' "$(ask b) $(ask c) $(ask d)"
check 'keeps nothing of a refused request' no "$([ -f "$pending/$(numbered 4).json" ] && echo yes || echo no)"
cp "$state/limits.json" "$work/limits.before" || true
run 4 >/dev/null
check 'writes nothing for a sender beyond its limit' yes \
  "$(cmp -s "$state/limits.json" "$work/limits.before" && echo yes || echo no)"
for header in X-Forwarded-For X-Real-IP Client-IP Forwarded; do
  body >"$work/body"
  check "takes no address from $header" 429 \
    "$(post submit.php -H 'X-Test-Address: 192.0.2.1' -H "$header: 198.51.100.7" --data-binary "@$work/body")"
done
check 'refuses by the limit before the fields' 429 \
  "$(post submit.php -H 'X-Test-Address: 192.0.2.1' -d 'nothing=right')"
check 'refuses by the limit before the body is read' 429 \
  "$(too_large_without_length submit.php 1600000 -H 'X-Micropolis-Score: 1' -H 'X-Test-Address: 192.0.2.1' \
    -H 'Content-Type: application/x-www-form-urlencoded')"
check 'stores no address, not even of a sender beyond its limit' no \
  "$(grep -rqE '192\.0\.2|198\.51' "$state" && echo yes || echo no)"
check 'hashes the addresses with a random key' yes \
  "$(jq -r .key "$state/limits.json" | grep -qE '^[0-9a-f]{64}$' && echo yes || echo no)"
check 'lets nobody else read the senders' 600 "$(stat -c %a "$state/limits.json" 2>/dev/null)"

key_before=$(jq -r .key "$state/limits.json" || true)
age_limits 3601
check 'takes a sender again after an hour' 204 "$(run 6)"
check 'forgets the senders of an hour ago' 1 "$(jq '.senders | length' "$state/limits.json")"
check 'takes a new key once nobody is remembered' no \
  "$([ "$(jq -r .key "$state/limits.json")" = "$key_before" ] && echo yes || echo no)"

rm -rf "${state:?}"
limits "'submissionsPerHour' => 2"
run 1 2001:db8:1:2::1 >/dev/null
run 2 2001:db8:1:2:ffff:ffff:ffff:ffff >/dev/null
check 'counts two addresses of the same /64 as one' 429 "$(run 3 2001:db8:1:2:aaaa::7)"
check 'counts another /64 on its own' 204 "$(run 4 2001:db8:1:3::1)"
run 5 192.0.2.7 >/dev/null
run 6 ::ffff:192.0.2.7 >/dev/null
check 'counts an IPv4 address that came as IPv6 as itself' 429 "$(run 7 192.0.2.7)"
check 'does not count all such addresses as one /64' 204 "$(run 8 ::ffff:192.0.2.8)"

rm -rf "${state:?}"
limits "'submissionsPerDay' => 2"
for _ in {1..3}; do post submit.php -H 'X-Test-Address: 192.0.2.9' -d 'nothing=right' >/dev/null; done
check 'counts only kept runs for the day' '204 204' "$(run 1 192.0.2.1) $(run 2 192.0.2.2)"
check 'refuses all beyond the limit of a day' 503 "$(run 3 192.0.2.3)"
check 'refuses by the day before the body is read' 503 \
  "$(too_large_without_length submit.php 1600000 -H 'X-Micropolis-Score: 1' -H 'X-Test-Address: 192.0.2.4' \
    -H 'Content-Type: application/x-www-form-urlencoded')"
age_limits 86401
check 'takes runs again after a day' 204 "$(run 3 192.0.2.3)"

rm -rf "${state:?}"
limits "'senders' => 2"
run 1 192.0.2.1 >/dev/null
run 2 192.0.2.2 >/dev/null
check 'refuses a new sender when it remembers enough' 503 "$(run 3 192.0.2.3)"
check 'still takes the senders it knows' 204 "$(run 4 192.0.2.2)"
check 'remembers no more than that' 2 "$(jq '.senders | length' "$state/limits.json")"
age_limits 3601
check 'takes new senders when old ones are forgotten' 204 "$(run 3 192.0.2.3)"

racers=()
at_once() { # <count> <command with the number of the request>: each status once with its count
  local n
  rm -f "${work:?}"/race.*
  for n in $(seq "$1"); do
    "$2" "$n" >"$work/race.$n" &
    racers[n]=$!
  done
  wait "${racers[@]}"
  for n in $(seq "$1"); do
    cat "$work/race.$n"
    echo
  done | sort | uniq -c | xargs
}
one_sender() { run "$1" 192.0.2.1; }
many_senders() { run "$1" "192.0.2.$1"; }

rm -rf "${state:?}"
limits "'submissionsPerHour' => 5"
check 'counts requests of one sender that come at the same time' '5 204 25 429' "$(at_once 30 one_sender)"
rm -rf "${state:?}"
limits "'submissionsPerDay' => 5"
check 'keeps the limit of a day for requests at the same time' '5 204 25 503' "$(at_once 30 many_senders)"
rm -rf "${state:?}"
limits "'waitingRuns' => 5"
check 'keeps the limit of waiting runs for requests at the same time' '5 204 25 503' "$(at_once 30 many_senders)"

# requests that have all passed the checks without the lock meet at the lock, which the test holds until then
queued() { # <lock> <command with the number of the request>: each status once with its count
  local n
  rm -f "${work:?}"/race.*
  exec 9>>"$state/$1"
  flock 9
  for n in 1 2 3; do
    "$2" "$n" >"$work/race.$n" 9>&- &
    racers[n]=$!
  done
  sleep 0.5
  exec 9>&-
  wait "${racers[@]}"
  for n in 1 2 3; do
    cat "$work/race.$n"
    echo
  done | sort | uniq -c | xargs
}
rm -rf "${state:?}"
limits "'submissionsPerHour' => 2"
run 4 192.0.2.1 >/dev/null
check 'counts a sender again under the lock' '1 204 2 429' "$(queued limits.lock one_sender)"
rm -rf "${state:?}"
limits "'submissionsPerDay' => 2"
run 4 192.0.2.4 >/dev/null
check 'counts the day again under the lock' '1 204 2 503' "$(queued state.lock many_senders)"
limits
