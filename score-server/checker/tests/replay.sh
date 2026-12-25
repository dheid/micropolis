# shellcheck shell=bash
# The limits of the replay, with a stand-in for the JVM.

# knows the folder by its last argument: empty when the replay tries whether the game starts
cat >"$work/jvm" <<'JVM'
#!/usr/bin/env bash
folder=${!#}
previous=
for argument; do
  [ "$previous" != -cp ] || echo "$argument" >>"${FAKE_JARS:-/dev/null}"
  previous=$argument
done
[ "${FAKE_JVM:-}" != broken ] || exit 1
[ -n "$(ls -A "$folder")" ] || exit 0
case "$*" in *SplitRuns*) exit 0 ;; esac
case "${FAKE_JVM:-hang}" in
  hang) exec sleep 60 ;;
  crash) exit 134 ;;
esac
JVM
chmod +x "$work/jvm"

slow=$work/slow
made=$work/slow-verdicts
mkdir -p "$slow/games" "$made" "$work/tmp"
echo game >"$slow/games/micropolis-3.12.0.jar"
sha256sum <"$slow/games/micropolis-3.12.0.jar" >"$slow/games/micropolis-3.12.0.jar.sha256"
for number in $(seq 100 299); do
  printf '{"id":"%s","game":"3.12.0"}' "$(run_id "$number")" >"$slow/$(run_id "$number").submission.json"
done

fake_replay() { # <jvm> <seconds in all> <seconds a run>
  FAKE_JVM=$1 MICROPOLIS_REPLAY_SECONDS=$2 MICROPOLIS_RUN_SECONDS=$3 MICROPOLIS_JAVA=$work/jvm \
    TMPDIR=$work/tmp bash "$here/replay.sh" "$slow" "$made" >>"$work/courier.log" 2>&1
}
marked() { find "$made" -name '*.started' | sed 's/.*\///' | sort; }

start=$SECONDS
check '200 runs that need too long: the replay ends' 0 "$(status fake_replay hang 6 2)"
check 'and in time' yes "$([ $((SECONDS - start)) -le 9 ] && echo yes || echo "after $((SECONDS - start)) s")"
first=$(marked)
check 'some runs were tried' yes "$([ "$(count "$made" '*.started')" -ge 2 ] && echo yes || echo no)"
check 'nothing of an unfinished run remains' 0 "$(find "$made" "$work/tmp" -type f ! -name '*.started' | wc -l)"
fake_replay hang 6 2 || true
check 'the next start goes on with other runs' "$(wc -l <<<"$first")" \
  "$(comm -12 <(echo "$first") <(marked) | wc -l)"
check 'and takes more of them' yes "$([ "$(marked | wc -l)" -gt "$(wc -l <<<"$first")" ] && echo yes || echo no)"

# a mounted bucket is slow to read many times: the game is copied into the folder of the replay
rm -rf "${made:?}"/*
FAKE_JARS=$work/jars fake_replay crash 30 150 || true
check 'the replay plays a copy of the game in its own folder' "$work/tmp" \
  "$(sed -E 's|/tmp\.[^/]+/game\.jar$||' "$work/jars" | sort -u)"

rm -rf "${made:?}"/*
find "$slow" -name '*.submission.json' ! -name "*$(run_id 100)*" -delete
started() { cat "$made/$(run_id 100).started" 2>/dev/null || echo none; }
verdict() { jq -c . "$made/$(run_id 100).verdict.json" 2>/dev/null || echo none; }

fake_replay hang 3 150 || true
check 'the end of the whole replay is not the fault of the run' '0 none' "$(started) $(verdict)"
fake_replay broken 30 150 || true
check 'a game that does not start refuses no run' '0 none' "$(started) $(verdict)"
fake_replay crash 30 150 || true
check 'a run that ends the JVM once is tried again' '1 none' "$(started) $(verdict)"
fake_replay crash 30 150 || true
check 'a run that ends the JVM twice is refused' '{"accepted":false,"reason":"DAMAGED"}' "$(verdict)"
