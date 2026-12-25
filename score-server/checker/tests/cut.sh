# shellcheck shell=bash
# A courier that is killed after any step and run again gives the same lists. The test defines the
# function step, which the courier calls after each step.

cat >"$work/cut.sh" <<'CUT'
step() {
  echo "$1" >>"$CUT_LOG"
  [ "$1" != "${CUT_AT:-}" ] || kill -KILL $$
}
CUT
export CUT_LOG=$work/steps

save() { # <name>
  local folder
  mkdir -p "$work/saved/$1"
  for folder in runs verdicts entries app/state app/public/lists; do
    mkdir -p "$work/saved/$1/$(dirname "$folder")"
    cp -a "$work/$folder" "$work/saved/$1/$folder" 2>/dev/null || mkdir -p "$work/saved/$1/$folder"
  done
}
restore() { # <name>
  local folder
  for folder in runs verdicts entries app/state app/public/lists; do
    rm -rf "${work:?}/$folder"
    cp -a "$work/saved/$1/$folder" "$work/$folder"
  done
}
killed() { # <step> fetch|publish: the status, 137 for a courier killed there
  CUT_AT=$1 BASH_ENV=$work/cut.sh status courier "$2"
}

# one run that is listed already and asks to go, one that is new, one that is refused
submit 20 3.12.0 "$value"
cycle || true
ask_removal 20
submit 21 3.12.0 "$value"
submit 22 3.12.0 $((value + 1))
save before-fetch
{ courier fetch && replay; } || true
save before-publish
courier publish || true
reference=$(dump)
check 'the reference has the new run' "\"$(run_id 21)\"" "$(content "$list/page-1.json" '.entries[].id')"

finish_and_compare() { # <name>
  check "$1: repeated" 0 "$(status cycle)"
  check "$1: the same lists" "$reference" "$(dump)"
  check "$1: nothing left" '0 0 0' "$(count "$runs" '*') $(count "$verdicts" '*') $(waiting)"
}

for step in work-fetched removal-written run-written game-ready; do
  restore before-fetch
  check "cut in fetch after $step" 137 "$(killed "$step" fetch)"
  finish_and_compare "after $step"
done
for step in built removal-remembered state-half pending-saved stored saved verdicts-deleted deleted done-sent; do
  restore before-publish
  check "cut in publish after $step" 137 "$(killed "$step" publish)"
  finish_and_compare "after $step"
done
