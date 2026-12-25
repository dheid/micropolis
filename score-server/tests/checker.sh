# shellcheck shell=bash
# The limit and the checker. Sourced by ../test.sh.

echo '# the limit and the checker'
rm -rf "${state:?}"
limits "'requestsPerHour' => 3"
change="$work/change.json"
printf '%s' '{"files":[],"remove":[],"done":{"runs":[],"removals":[]}}' >"$change"

signed_from() { # <address> <key> <method> <script> <time> <body file>
  local data=()
  if [ -s "$6" ]; then data=(-H 'Content-Type: application/json' --data-binary "@$6"); fi
  curl -s -o /dev/null -w '%{http_code}' -X "$3" -H "X-Test-Address: $1" -H "X-Scores-Time: $5" \
    -H "X-Scores-Signature: $(signature "$2" "$3" "$4" "$5" "$6")" "${data[@]}" "$url/$4"
}

stranger() { # <address> <method> <script> [<body file>]: a right time and a wrong signature
  signed_from "$1" "$work/stranger.key" "$2" "$3" "$(now)" "${4:-/dev/null}"
}

checker() { # <address> <method> <script> [<body file>]
  signed_from "$1" "$work/checker.key" "$2" "$3" "$(now)" "${4:-/dev/null}"
}

wrong_store() { # <address>: a store.php with a body without length that is too large and not signed
  too_large_without_length store.php 6100000 -H "X-Test-Address: $1" -H "X-Scores-Time: $(now)" \
    -H 'X-Scores-Signature: AAAA' -H 'Content-Type: application/json'
}

check 'counts requests that nobody signed' '3 403 1 429' \
  "$(for _ in {1..4}; do stranger 198.51.100.1 GET work.php; echo; done | uniq -c | xargs)"
check 'counts one with a time that is off' 429 \
  "$(signed_from 198.51.100.1 "$work/checker.key" GET work.php 1000000000000 /dev/null)"
check 'refuses such a sender a change before reading it' 429 "$(wrong_store 198.51.100.1)"
check 'reads it from a sender within the limit' 413 "$(wrong_store 198.51.100.2)"
check 'never refuses what the checker signed' 200 "$(checker 198.51.100.1 GET work.php)"
check 'and takes its change from that address then' 204 "$(checker 198.51.100.1 POST store.php "$change")"
for _ in {1..5}; do stranger 198.51.100.1 GET work.php >/dev/null; done
check 'even after more from that address' 204 "$(checker 198.51.100.1 POST store.php "$change")"

time=$(now)
checker_once=$(signature "$work/checker.key" GET work.php "$time" /dev/null)
replay() { # <address>
  curl -s -o /dev/null -w '%{http_code}' -H "X-Test-Address: $1" -H "X-Scores-Time: $time" \
    -H "X-Scores-Signature: $checker_once" "$url/work.php"
}
replay 192.0.2.1 >/dev/null
check 'counts a repeated request for who sends it' '3 403 1 429' \
  "$(for _ in {1..4}; do replay 198.51.100.3; echo; done | uniq -c | xargs)"
check 'does not let it pass as the checker' 429 "$(wrong_store 198.51.100.3)"
check 'leaves the checker alone' 200 "$(checker 192.0.2.1 GET work.php)"

rm -rf "${state:?}"
limits "'senders' => 2"
run 1 192.0.2.11 >/dev/null
run 2 192.0.2.12 >/dev/null
check 'answers a stranger it cannot remember with a refusal' 429 "$(stranger 198.51.100.4 GET work.php)"
check 'reads no change of one' 429 "$(wrong_store 198.51.100.4)"
check 'takes the checker although it remembers enough' 200 "$(checker 192.0.2.1 GET work.php)"
check 'and its change' 204 "$(checker 192.0.2.1 POST store.php "$change")"
limits

exec 9>>"$state/limits.lock"
flock 9
check 'takes the checker while the lock of the senders is held' 200 "$(checker 192.0.2.1 GET work.php)"
exec 9>&-

# 6 MB in 2,000 lists, which must be done within the time of a request
rm -rf "${state:?}" "${app:?}/public/lists/large"
jq -nc '{files: [range(2000) | {path: "large/\(.)/summary.json", text: ("{\"content\":\"" + ("x" * 2850) + "\"}")}],
  remove: [], done: {runs: [], removals: []}}' >"$work/large.json"
large=$(stat -c %s "$work/large.json")
check 'the large change is near the largest' yes \
  "$([ "$large" -gt 5700000 ] && [ "$large" -le 6000000 ] && echo yes || echo "$large")"
check 'takes a change of 6 MB with many files' 204 "$(signed POST store.php "$work/large.json")"
check 'and stores all of them' 2000 "$(find "$app/public/lists/large" -name summary.json | wc -l | tr -d ' ')"
rm -rf "${app:?}/public/lists/large"
