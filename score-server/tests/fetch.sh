# shellcheck shell=bash
# work.php and run.php. Sourced by ../test.sh.

echo '# fetching'
rm -rf "$state"
pending=$state/pending
second=00000000-0000-4000-8000-000000000001

answered() { jq -c "$1" "$work/answer" 2>/dev/null; }

check 'answers that nothing waits' 200 "$(signed GET work.php)"
check 'lists no run and no request' '{"runs":[],"removals":[]}' "$(answered .)"

submit "$(body)" >/dev/null
submit "$(body id "$second")" >/dev/null
post delete.php -d "id=$unknown&secret=$wrong" >/dev/null
post delete.php -d "id=$unknown&secret=$other" >/dev/null
# the second run and the second request are the older ones
touch -d '2 hours ago' "$pending/$second.json" "$(request "$unknown" "$other")"
touch "$pending/.new-0123456789abcdef"
signed GET work.php >/dev/null
check 'lists the runs, the oldest first' "[\"$second\",\"$id\"]" "$(answered .runs)"
check 'lists the requests with their secret, the oldest first' \
  "[{\"id\":\"$unknown\",\"secret\":\"$other\"},{\"id\":\"$unknown\",\"secret\":\"$wrong\"}]" "$(answered .removals)"
post delete.php -d "id=$unknown&secret=$other" >/dev/null
signed GET work.php >/dev/null
check 'leaves a repeated request its place' "\"$other\"" "$(answered '.removals[0].secret')"

check 'gives one run' 200 "$(signed GET "run.php?id=$id")"
check 'gives the run as it is kept' yes "$(if cmp -s "$work/answer" "$pending/$id.json"; then echo yes; else echo no; fi)"
check 'says that it is JSON nobody may keep' 'Cache-Control: no-store
Content-Type: application/json' "$(
  time=$(now)
  curl -s -D - -o /dev/null -H "X-Scores-Time: $time" \
    -H "X-Scores-Signature: $(signature "$work/checker.key" GET work.php "$time" /dev/null)" "$url/work.php" |
    grep -iE '^(content-type|cache-control):' | tr -d '\r' | sort
)"
check 'knows nothing of another id' 404 "$(signed GET "run.php?id=$unknown")"
for query in '' '?id=' "?id=${id^^}" '?id=..%2Flast-request' "?id=$id&x=1" "?x=$id" "?id=$id%0A" "?id[]=$id"; do
  check "refuses run.php$query" 400 "$(signed GET "run.php$query")"
done
check 'refuses a query of work.php' 400 "$(signed GET 'work.php?all=1')"

# more than one answer holds
for i in $(seq 1001 1105); do
  cp "$pending/$id.json" "$pending/00000000-0000-4000-8000-00000000$i.json"
done
for i in $(seq 1001 2005); do
  : >"$state/deletions/00000000-0000-4000-8000-00000000$i.$key.json"
  printf '{"id":"00000000-0000-4000-8000-00000000%s","secret":"%s"}' "$i" "$secret" \
    >"$state/deletions/00000000-0000-4000-8000-00000000$i.$key.json"
done
signed GET work.php >/dev/null
check 'lists at most 100 runs' 100 "$(answered '.runs|length')"
check 'lists at most 1000 requests' 1000 "$(answered '.removals|length')"
