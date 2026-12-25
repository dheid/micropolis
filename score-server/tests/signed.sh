# shellcheck shell=bash
# Who may send the requests of the checker. Sourced by ../test.sh.

echo '# signed requests'
rm -rf "$state"
change="$work/change.json"
printf '%s' '{"files":[],"remove":[],"done":{"runs":[],"removals":[]}}' >"$change"

check 'takes a request signed by the checker' 200 "$(signed GET work.php)"
time=$(now)
check 'takes one signed with the spare key' 200 \
  "$(send GET work.php "$time" "$(signature "$work/spare.key" GET work.php "$time" /dev/null)" /dev/null)"
check 'takes a change without anything to do' 204 "$(signed POST store.php "$change")"

mkdir "$work/keys" && mv "$app"/scores-public*.pem "$work/keys/"
check 'refuses every request while there is no public key' 403 "$(signed GET work.php)"
mv "$work/keys"/*.pem "$app/"

before=$(snapshot)
refused_signed() { # <what> <method> <script> <time> <signature> <body file>
  check "refuses $1" 403 "$(send "$2" "$3" "$4" "$5" "$6")"
}
time=$(now)
signed_once=$(signature "$work/checker.key" GET work.php "$time" /dev/null)
refused_signed 'a request without a signature' GET work.php "$time" '' /dev/null
refused_signed 'a request without a time' GET work.php '' "$signed_once" /dev/null
refused_signed 'another time than the signed one' GET work.php "$((time + 1))" "$signed_once" /dev/null
refused_signed 'a signature that is none' GET work.php "$time" 'MEUCIQDAAAAAAAAAAAAA' /dev/null
refused_signed 'a signature that is no Base64' GET work.php "$time" 'no signature!' /dev/null
refused_signed 'a huge signature' GET work.php "$time" "$(printf 'A%.0s' {1..5000})" /dev/null
refused_signed 'a signature of another key' GET work.php "$time" \
  "$(signature "$work/stranger.key" GET work.php "$time" /dev/null)" /dev/null
printf '%s ' "$(cat "$change")" >"$work/changed.json"
refused_signed 'a changed body' POST store.php "$time" \
  "$(signature "$work/checker.key" POST store.php "$time" "$change")" "$work/changed.json"
refused_signed 'a signature for another script' GET 'run.php?id=8f14e45f-ceea-467f-a0e6-1b2c3d4e5f60' "$time" "$signed_once" /dev/null
refused_signed 'a signature for another query' GET 'run.php?id=8f14e45f-ceea-467f-a0e6-1b2c3d4e5f60' "$time" \
  "$(signature "$work/checker.key" GET 'run.php?id=00000000-0000-4000-8000-000000000001' "$time" /dev/null)" /dev/null
refused_signed 'an added query' GET 'work.php?all=1' "$time" "$signed_once" /dev/null
for off in -301000 301000; do
  time=$(($(now) + off))
  refused_signed "a time ${off%000} seconds off" GET work.php "$time" \
    "$(signature "$work/checker.key" GET work.php "$time" /dev/null)" /dev/null
done
for time in 0 "$(date +%s)" "$(now).5" "0$(now)"; do
  refused_signed "the time $time" GET work.php "$time" \
    "$(signature "$work/checker.key" GET work.php "$time" /dev/null)" /dev/null
done
check 'changes nothing for what it refuses' "$before" "$(snapshot)"
check 'answers a refusal without content' '' "$(cat "$work/answer")"

time=$(now)
signed_once=$(signature "$work/checker.key" GET work.php "$time" /dev/null)
check 'takes a request once' 200 "$(send GET work.php "$time" "$signed_once" /dev/null)"
before=$(snapshot)
refused_signed 'the same request twice' GET work.php "$time" "$signed_once" /dev/null
time=$((time - 1))
refused_signed 'a request older than the last one' GET work.php "$time" \
  "$(signature "$work/checker.key" GET work.php "$time" /dev/null)" /dev/null
check 'changes nothing for a repeated request' "$before" "$(snapshot)"

# several rounds, because requests that start together do not always meet in the server
: >"$work/rounds"
for _ in {1..10}; do
  time=$(now)
  signed_once=$(signature "$work/checker.key" GET work.php "$time" /dev/null)
  for i in {1..8}; do
    curl -s -o /dev/null -w '%{http_code}\n' -H "X-Scores-Time: $time" -H "X-Scores-Signature: $signed_once" \
      "$url/work.php" >"$work/race.$i" &
    racers[i]=$!
  done
  wait "${racers[@]}"
  sort "$work"/race.* | uniq -c | xargs >>"$work/rounds"
done
check 'takes only one of equal requests at the same time' '1 200 7 403' "$(sort -u "$work/rounds")"

time=$(($(now) - 299000))
rm -f "$state/last-request"
check 'takes a time 299 seconds old' 200 \
  "$(send GET work.php "$time" "$(signature "$work/checker.key" GET work.php "$time" /dev/null)" /dev/null)"
check 'lets nobody else read the time of the last request' 600 "$(stat -c %a "$state/last-request" 2>/dev/null)"

# a clock that was ahead has left a time that no right request can reach
mkdir -p "$state"
printf %s "$(($(now) + 86400000))" >"$state/last-request"
check 'refuses while the last request lies ahead' 403 "$(signed GET work.php)"
rm -f "$state/last-request"
check 'takes requests again without that file' 200 "$(signed GET work.php)"
echo damaged >"$state/last-request"
check 'refuses all when that file is damaged' 503 "$(signed GET work.php)"
rm -f "$state/last-request"

check 'refuses to store by reading' 405 "$(signed GET store.php)"
check 'refuses to fetch with another method' 405 "$(signed POST work.php "$change")"
check 'refuses a body where none belongs' 413 "$(signed GET work.php "$change")"
head -c 6000001 /dev/zero | tr '\0' ' ' >"$work/huge"
check 'refuses a change of more than 6 MB' 413 "$(signed POST store.php "$work/huge")"
