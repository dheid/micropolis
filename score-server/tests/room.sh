# shellcheck shell=bash
# The room on the disk, the switch and the locks. Sourced by ../test.sh.

echo '# room'
rm -rf "${state:?}"
limits "'waitingRuns' => 2"
runs 1 2 >/dev/null
check 'refuses a run when enough wait' 503 "$(run 3)"
check 'takes a waiting run again' 204 "$(run 2)"
rm -f "${pending:?}/00000000-0000-4000-8000-000000000001.json"
check 'takes runs again when one is removed' 204 "$(run 3)"

rm -rf "${state:?}"
# a request for removal counts as a block of 4,096 bytes, a run as its size
limits "'stateBytes' => 10000"
good['moves']=$(head -c 5000 /dev/zero | tr '\0' A)
check 'takes a run that fits' 204 "$(run 1)"
check 'refuses a run when the folder is full' 503 "$(run 2)"
check 'keeps nothing of it' 1 "$(find "$pending" -type f | wc -l | tr -d ' ')"
check 'still takes a request for removal then' 204 "$(ask b)"
rm -f "${pending:?}"/*.json
check 'opens again when the waiting runs are removed' 204 "$(run 2)"
good['moves']=AAECAwQ

echo '# requests for removal'
rm -rf "${state:?}"
limits "'removalRequests' => 8"
run 1 >/dev/null
for n in 1 2 3 4 5 6; do ask "$n" 198.51.100.1; done >/dev/null
check 'keeps the last quarter for senders that ask little' 503 "$(ask 7 198.51.100.1)"
check 'takes the first request of another sender there' 204 "$(ask 7 198.51.100.2)"
check 'takes a second one' 204 "$(ask 8 198.51.100.2)"
check 'refuses when there are enough' 503 "$(ask 9 198.51.100.3)"
check 'takes a repeated request then' 204 "$(ask 1 198.51.100.1)"
check 'keeps no more than that' 8 "$(find "$state/deletions" -type f | wc -l | tr -d ' ')"
check 'takes the right key of a waiting run even then' 204 \
  "$(post delete.php -H 'X-Test-Address: 192.0.2.1' -d "id=$(numbered 1)&secret=$secret")"
check 'and deletes the run' no "$([ -f "$pending/$(numbered 1).json" ] && echo yes || echo no)"
limits

echo '# the switch'
rm -rf "${state:?}"
run 1 >/dev/null
touch "$state/closed"
before=$(files)
check 'takes no run while closed' 503 "$(run 2)"
check 'takes no request for removal while closed' 503 "$(ask b)"
check 'says so to every method' 503 "$(post submit.php -G)"
check 'writes nothing while closed' "$before" "$(files)"
check 'answers the checker while closed' 200 "$(signed GET work.php)"
printf '%s' '{"files":[],"remove":[],"done":{"runs":[],"removals":[]}}' >"$work/change.json"
check 'takes a change of the checker while closed' 204 "$(signed POST store.php "$work/change.json")"
rm -f "${state:?}/closed"
check 'opens without the file' 204 "$(run 2)"

echo '# locks'
waited() { # <lock> <command...>: the status while the test holds the lock, and whether it took 2 to 4 seconds
  local lock=$1 status from millis
  shift
  exec 9>>"$state/$lock"
  flock 9
  from=$(now)
  status=$("$@")
  millis=$(($(now) - from))
  exec 9>&-
  if [ "$millis" -ge 1900 ] && [ "$millis" -le 4000 ]; then
    echo "$status after 2 s"
  else
    echo "$status after $millis ms"
  fi
}
check 'gives up the lock of the senders after 2 seconds' '503 after 2 s' "$(waited limits.lock run 3)"
check 'gives up the lock of the state after 2 seconds' '503 after 2 s' "$(waited state.lock run 3)"
check 'gives up the lock of the checker after 2 seconds' '503 after 2 s' "$(waited request.lock signed GET work.php)"
limits "'submissionsPerHour' => 1"
exec 9>>"$state/limits.lock"
flock 9
from=$(now)
check 'refuses a sender beyond its limit while the lock is held' 429 "$(run 3)"
check 'and does so at once' yes "$([ $(($(now) - from)) -lt 1000 ] && echo yes || echo no)"
exec 9>&-
limits

echo '# a disk that cannot take more'
rm -rf "${state:?}"
run 1 >/dev/null
chmod 500 "$pending" "$state"
check 'says that a state it cannot write takes nothing' 503 "$(run 2)"
chmod 700 "$pending" "$state"
rm -rf "${state:?}"
# no file of more than 1,024 bytes can be written, as on a disk that is nearly full
good['moves']=$(head -c 3000 /dev/zero | tr '\0' A)
stop
start bash -c 'trap "" XFSZ; ulimit -f 1; exec "$@"' limited
check 'refuses when a file cannot be written to its end' 503 "$(run 1)"
check 'leaves no half file' '' "$(find "$state" -type f \( -path '*/pending/*' -o -name '.new-*' \))"
stop
start
good['moves']=AAECAwQ

echo '# the configuration'
rm -rf "${state:?}"
for wrong in "'waitingRun' => 1" "'waitingRuns' => '1'" "'removalRequests' => -1"; do
  limits "$wrong"
  check "refuses all with a wrong configuration: $wrong" 503 "$(run 1)"
done
limits
