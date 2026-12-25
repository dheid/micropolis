# shellcheck shell=bash
# cloud.sh, the courier in the cloud, against the fake API and a courier.sh that only records its calls.

export FAKE_API=$work/api
job=$work/job
# curl records its arguments, which others on a computer could see
curl=$(command -v curl)
rm "$bin/curl"
printf '#!/usr/bin/env bash\necho "$*" >>%q\nexec %q "$@"\n' "$work/curl-arguments" "$curl" >"$bin/curl"
chmod +x "$bin/curl"
mkdir "$job" "$FAKE_API"
cp "$here/common.sh" "$job/"
cp "$here/cloud.sh" "$job/" 2>/dev/null || true
cat >"$job/courier.sh" <<'STUB'
#!/usr/bin/env bash
all=
[ "$2" != --all ] || all=' --all'
echo "courier $1$all" >>"$FAKE_API/calls"
[ "$1" != publish ] || ls "${@: -2:1}" >"$FAKE_API/published"
STUB
api_port=$(php <<'PHP'
<?php $socket = stream_socket_server('tcp://127.0.0.1:0');
echo substr(strrchr(stream_socket_get_name($socket, false), ':'), 1);
PHP
)
php -d display_errors=0 -S "127.0.0.1:$api_port" "$here/tests/fake-api.php" >"$work/api.log" 2>&1 &
servers+=($!)
curl -s -o /dev/null --retry 20 --retry-connrefused --retry-delay 1 "http://127.0.0.1:$api_port/"

run=00000000-0000-4000-8000-000000000001
own=projects/my-test-project/locations/europe-west1/jobs/courier/executions/courier-own
folders=$work/folders
# one execution of the courier, this one, and no run
new_start() {
  rm -rf "${folders:?}" "${FAKE_API:?}"/*
  mkdir -p "$folders/runs/games" "$folders/verdicts" "$folders/entries"
  executions "{\"name\":\"$own\",\"createTime\":\"2026-12-25T10:00:00Z\"}"
}
executions() { printf '[%s]' "$(IFS=,; echo "$*")" >"$FAKE_API/courier.json"; } # <executions...>
a_run() {
  printf '{"game":"3.12.0"}' >"$folders/runs/$run.submission.json"
  echo game >"$folders/runs/games/micropolis-3.12.0.jar"
  sha256sum <"$folders/runs/games/micropolis-3.12.0.jar" >"$folders/runs/games/micropolis-3.12.0.jar.sha256"
}
cloud() { # <variables...>: the status is printed
  local result=0
  env -i PATH="$bin" FAKE_API="$FAKE_API" CLOUD_RUN_JOB=courier CLOUD_RUN_EXECUTION=courier-own \
    MICROPOLIS_REPLAY_JOB=replay MICROPOLIS_POLL_SECONDS=1 \
    MICROPOLIS_METADATA="http://127.0.0.1:$api_port" MICROPOLIS_RUN_API="http://127.0.0.1:$api_port" "$@" \
    bash "$job/cloud.sh" "$folders/runs" "$folders/verdicts" "$folders/entries" >"$work/cloud.log" 2>&1 ||
    result=$?
  echo "$result"
}
steps() { grep -E '^courier |:run$' "$FAKE_API/calls" | sed 's|^POST .*/jobs/replay:run|start|' | tr '\n' ' '; }

new_start
check 'a start without work succeeds' 0 "$(cloud)"
check 'and starts no replay' 'courier fetch courier publish courier alive ' "$(steps)"

new_start
a_run
printf '{"accepted":true}' >"$folders/verdicts/$run.verdict.json"
check 'a run with a verdict is no work' 'courier fetch courier publish courier alive ' "$(cloud >/dev/null; steps)"

# what BuildLists would not take for a verdict keeps no run from being checked
padding=$(printf '%5000s' '')
for wrong in '{"accepted":1}' '{"accepted":null}' "{\"accepted\":true,\"value\":5$padding}"; do
  new_start
  a_run
  printf '%s' "$wrong" >"$folders/verdicts/$run.verdict.json"
  check "a run beside ${wrong:0:20}, ${#wrong} bytes, is work" 'courier fetch start courier publish courier alive ' \
    "$(cloud >/dev/null; steps)"
done

new_start
a_run
echo "$folders/verdicts/$run.verdict.json" >"$FAKE_API/verdicts"
check 'with a waiting run the courier succeeds' 0 "$(cloud)"
check 'it starts the replay between fetch and publish' 'courier fetch start courier publish courier alive ' "$(steps)"
check 'and publishes only after it has ended' "$run.verdict.json" "$(cat "$FAKE_API/published")"
check 'the token is in no output' 0 "$(grep -c SECRET-ACCESS-TOKEN "$work/cloud.log" || true)"
check 'nor in a command line of curl' 0 "$(grep -c SECRET-ACCESS-TOKEN "$work/curl-arguments" || true)"

new_start
a_run
echo fail >"$FAKE_API/replay"
check 'after a failed replay it publishes all the same' 'courier fetch start courier publish courier alive ' \
  "$(cloud >/dev/null; steps)"

new_start
a_run
echo refuse >"$FAKE_API/replay"
check 'if the replay cannot be started the courier fails' 1 "$(cloud)"
check 'after publishing, without a sign of life' 'courier fetch start courier publish ' "$(steps)"

new_start
a_run
echo hang >"$FAKE_API/replay"
check 'a replay that takes too long is not waited for' 'courier fetch start courier publish courier alive ' \
  "$(cloud MICROPOLIS_COURIER_SECONDS=4 MICROPOLIS_PUBLISH_SECONDS=1 >/dev/null; steps)"

new_start
a_run
executions "{\"name\":\"$own\",\"createTime\":\"2026-12-25T10:00:00Z\"}" \
  '{"name":"x/courier-older","createTime":"2026-12-25T09:59:00Z"}'
check 'a second courier succeeds' 0 "$(cloud)"
check 'and does nothing' '' "$(steps)"

new_start
executions "{\"name\":\"$own\",\"createTime\":\"2026-12-25T10:00:00Z\"}" \
  '{"name":"x/courier-younger","createTime":"2026-12-25T10:00:01Z"}' \
  '{"name":"x/courier-ended","createTime":"2026-12-25T09:00:00Z","completionTime":"2026-12-25T09:01:00Z"}'
check 'the older of two couriers works' 'courier fetch courier publish courier alive ' "$(cloud >/dev/null; steps)"

new_start
check 'storing all lists again is asked for with a variable' \
  'courier fetch courier publish --all courier alive ' "$(cloud MICROPOLIS_SCORE_PUBLISH_ALL=1 >/dev/null; steps)"

new_start
executions
check 'a courier that does not see itself does nothing' 1 "$(cloud)"
check 'at all' '' "$(steps)"

new_start
check 'another address of the metadata than of this computer is refused' 1 \
  "$(cloud MICROPOLIS_METADATA=http://example.org)"
check 'and of the API too' 1 "$(cloud MICROPOLIS_RUN_API=https://example.org)"
check 'before anything is asked' 0 "$(cat "$FAKE_API/calls" 2>/dev/null | wc -l)"
