# shellcheck shell=bash
# The container: it checks a run, and its replay reaches nothing.

if [ "${MICROPOLIS_SKIP_CONTAINER:-}" = 1 ]; then
  echo 'skip  the container'
else
  image=micropolis-score-checker-test
  quietly() { local log=$1; shift; if "$@" >"$log" 2>&1; then echo 0; else echo 1; fi; } # <log> <command...>
  # shellcheck source=score-server/checker/image.sh
  . "$here/image.sh"
  check 'the image builds' 0 "$(quietly "$work/build.log" build_image "$here/.." "$jar" -t $image)"
  privileges='NoNewPrivs: 1'
  if ! docker run --rm --security-opt no-new-privileges --entrypoint /bin/true $image >/dev/null 2>&1; then
    echo 'note  this Docker starts nothing with no-new-privileges (a snap): the sandbox is tested without it'
    export MICROPOLIS_SCORE_WITHOUT_NNP=1
    privileges='NoNewPrivs: 0'
  fi
  submit 30 3.12.0 "$value"
  check 'check-scores.sh checks a run in the containers' 0 "$(MICROPOLIS_CHECKER_IMAGE=$image \
    MICROPOLIS_SCORE_DOCKER_NETWORK=host quietly "$work/check-scores.log" bash "$here/check-scores.sh" \
    "$runs" "$verdicts" "$entries")"
  cat "$work/check-scores.log" >>"$work/courier.log"
  check 'and lists it' LISTED "$(told 30)"
  check 'and gives the sign of life' '"good"' "$(content "$lists/alive.json" .check)"

  exec 8<"$entries"
  flock 8
  check 'a second check at the same time is refused' 'another check is running' \
    "$(bash "$here/check-scores.sh" "$runs" "$verdicts" "$entries" 2>&1 || true)"
  exec 8<&-

  # the courier as the job in the cloud starts it, against the fake of its API
  api=$work/api
  mkdir "$api"
  api_port=$(free_port)
  FAKE_API=$api serve "$api_port" "$work/api.log" "$here/tests/fake-api.php"
  printf '[{"name":"x/courier-own","createTime":"2026-12-25T10:00:00Z"}]' >"$api/courier.json"
  submit 31 3.12.0 "$value"
  # shellcheck source=score-server/checker/sandbox.sh
  . "$here/sandbox.sh"
  courier_sandbox "$runs" "$verdicts" "$entries" "$work/checker.key" host
  check 'the image runs the courier of the cloud' 0 "$(quietly "$work/cloud.log" docker run --rm \
    "${sandbox[@]}" -e MICROPOLIS_SCORE_SERVER -e MICROPOLIS_RELEASES -e CLOUD_RUN_JOB=courier \
    -e CLOUD_RUN_EXECUTION=courier-own -e MICROPOLIS_POLL_SECONDS=1 \
    -e "MICROPOLIS_METADATA=http://127.0.0.1:$api_port" -e "MICROPOLIS_RUN_API=http://127.0.0.1:$api_port" \
    $image cloud /runs /verdicts /entries)"
  cat "$work/cloud.log" >>"$work/courier.log"
  check 'which starts the replay for the waiting run' 1 "$(grep -c 'POST .*replay:run' "$api/calls" || true)"

  cat >"$work/probe.sh" <<'PROBE'
try() { if "$@" >/dev/null 2>&1; then echo yes; else echo no; fi; }
echo "interfaces $(ls /sys/class/net | tr '\n' ' ')"
echo "connects $(try curl -m 3 -s "$1")"
for folder in /runs /opt/checker /etc /home /; do echo "writes $folder $(try touch "$folder/probe")"; done
echo "writes /verdicts $(try touch /verdicts/probe)"
echo "key $(try test -e /run/score-key) ${MICROPOLIS_SCORE_KEY:-unset} $(find / -xdev -name '*.key' 2>/dev/null | wc -l)"
echo "entries $(try test -e /entries)"
echo "user $(try test "$(id -u)" -ne 0)"
echo "setuid $(find / -xdev -type f -perm /6000 2>/dev/null | wc -l)"
grep -E '^(CapEff|NoNewPrivs):' /proc/self/status | tr -s '\t' ' '
PROBE
  probe() {
    # shellcheck source=score-server/checker/sandbox.sh
    . "$here/sandbox.sh"
    sandbox=()
    replay_sandbox "$runs" "$verdicts"
    docker run --rm "${sandbox[@]}" -v "$work/probe.sh:/probe.sh:ro" --entrypoint bash "$image" \
      /probe.sh "$MICROPOLIS_SCORE_SERVER" 2>&1
  }
  check 'the replay cannot connect, write outside of verdicts or see the key' \
    'interfaces lo
connects no
writes /runs no
writes /opt/checker no
writes /etc no
writes /home no
writes / no
writes /verdicts yes
key no unset 0
entries no
user yes
setuid 0
CapEff: 0000000000000000
'"$privileges" "$(probe | sed 's/ *$//')"
  rm -f "$verdicts/probe"
  docker image inspect $image --format 'size of the container: {{.Size}} bytes'
fi
