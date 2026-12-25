# shellcheck shell=bash
# What a server, a release or a variable says is checked before it is used.

cat >"$work/router.php" <<'PHP'
<?php
readfile(__DIR__ . '/hostile/' . basename(parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH), '.php'));
PHP
mkdir "$work/hostile"
hostile_port=$(free_port)
serve "$hostile_port" "$work/hostile.log" "$work/router.php"

strange=$work/strange
fetch_hostile() { # <answer of work.php>: fetch into an empty folder
  rm -rf "${strange:?}"
  mkdir -p "$strange/runs" "$strange/verdicts" "$strange/entries"
  printf '%s' "$1" >"$work/hostile/work"
  MICROPOLIS_SCORE_SERVER=http://127.0.0.1:$hostile_port bash "$here/courier.sh" fetch "$strange/runs" \
    "$strange/verdicts" "$strange/entries" >>"$work/courier.log" 2>&1
}
written() { find "$strange" -type f | wc -l | tr -d ' '; }

check 'an id that is a path' 1 "$(status fetch_hostile '{"runs":["../../evil"],"removals":[]}')"
check 'writes nothing' 0 "$(written)"
check 'an id with a line break' 1 "$(status fetch_hostile "{\"runs\":[\"$(run_id 1)\\n\"],\"removals\":[]}")"
check 'a secret that is a path' 1 \
  "$(status fetch_hostile "{\"runs\":[],\"removals\":[{\"id\":\"$(run_id 1)\",\"secret\":\"../x\"}]}")"
check 'writes nothing either' 0 "$(written)"
many=$(for number in $(seq 1 101); do printf '"%s",' "$(run_id "$number")"; done)
check 'more than 100 runs' 1 "$(status fetch_hostile "{\"runs\":[${many%,}],\"removals\":[]}")"
check 'an answer that is too large' 1 \
  "$(status fetch_hostile "{\"runs\":[],\"removals\":[],\"more\":\"$(head -c 1100000 /dev/zero | tr '\0' a)\"}")"

head -c 1600000 /dev/zero | tr '\0' a >"$work/hostile/run"
fetch_hostile "{\"runs\":[\"$(run_id 1)\"],\"removals\":[]}" || true
check 'a run that is too large is not kept' 0 "$(written)"

printf '{"id":"%s","game":"3.12.0"}' "$(run_id 1)" >"$work/hostile/run"
sums=$releases/releases/download/v3.12.0/SHA256SUMS
cp "$sums" "$work/sums"
printf '%064d  micropolis-3.12.0.jar\n' 0 >"$sums"
fetch_hostile "{\"runs\":[\"$(run_id 1)\"],\"removals\":[]}" || true
check 'a JAR with a wrong sum is not used' 0 "$(count "$strange/runs/games" '*')"
check 'and its run waits' 0 "$(count "$strange/verdicts" '*')"
cp "$work/sums" "$sums"
MICROPOLIS_RELEASES=http://127.0.0.1:1/micropolis fetch_hostile "{\"runs\":[\"$(run_id 1)\"],\"removals\":[]}" || true
check 'without the list of releases a run waits' 0 "$(count "$strange/verdicts" '*')"

# a verdict that was there before the run was fetched does not count for it
printf '{"id":"%s","game":"3.12.0"}' "$(run_id 1)" >"$work/hostile/run"
mkdir -p "$strange/verdicts"
echo '{"accepted":true}' >"$strange/verdicts/$(run_id 1).verdict.json"
rm -rf "${strange:?}/runs/$(run_id 1).submission.json"
printf '{"runs":["%s"],"removals":[]}' "$(run_id 1)" >"$work/hostile/work"
MICROPOLIS_SCORE_SERVER=http://127.0.0.1:$hostile_port bash "$here/courier.sh" fetch "$strange/runs" \
  "$strange/verdicts" "$strange/entries" >>"$work/courier.log" 2>&1 || true
check 'a verdict of another run of the id is dropped' 0 "$(count "$strange/verdicts" '*')"

check 'no http to another computer' 1 \
  "$(MICROPOLIS_SCORE_SERVER=http://192.0.2.1 status courier fetch)"
check 'nor behind a name that only looks local' 1 \
  "$(MICROPOLIS_SCORE_SERVER=http://localhost@192.0.2.1 status courier fetch)"
check 'no releases over http either' 1 "$(MICROPOLIS_RELEASES=http://192.0.2.1 status courier fetch)"
