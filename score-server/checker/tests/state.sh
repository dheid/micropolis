# shellcheck shell=bash
# The state of the entries: a new numbered file each time, never a silent start from zero.

lists_before=$(dump)
highest() { find "$entries" -name 'state-*.json' | sed 's/.*state-//; s/\.json//' | sort -n | tail -n 1; }
complete() { count "$entries" 'state-*.sha256'; }

number=$(highest)
echo '{"entries":[' >"$entries/state-$((number + 1)).json"
check 'a half state is left aside' 0 "$(status courier publish)"
check 'and never written over' '{"entries":[' "$(cat "$entries/state-$((number + 1)).json")"
check 'the lists stay' "$lists_before" "$(dump)"

for _ in $(seq 1 15); do courier publish || true; done
check 'old states are dropped' 10 "$(complete)"

# after a new key every list is signed again, with the command of README.md
signature() { jq -r .signature "$list/page-1.json"; }
signed=$(signature)
courier publish || true
check 'a list that did not change is not stored again' "$signed" "$(signature)"
resign=$(sed -n '/# sign every list again/,/^```/p' "$here/../README.md" | sed '/^```/d')
(cd "$entries" && eval "$resign")
courier publish || true
check 'every list is signed again' yes "$([ "$(signature)" != "$signed" ] && echo yes || echo no)"
check 'with the same content' "$lists_before" "$(dump)"

mv "$entries" "$work/good-entries"
mkdir "$entries"
check 'no state: the courier ends' 1 "$(status courier publish)"
echo '{}' >"$entries/state-1.json"
check 'only a half state: the courier ends' 1 "$(status courier publish)"
check 'also when a first start is asked for' 1 "$(MICROPOLIS_SCORE_FIRST_START=1 status courier publish)"
chmod 000 "$entries"
check 'an unreadable folder: the courier ends' 1 "$(MICROPOLIS_SCORE_FIRST_START=1 status courier publish)"
chmod 755 "$entries"
rm -rf "${entries:?}"
check 'a missing folder: the courier ends' 1 "$(MICROPOLIS_SCORE_FIRST_START=1 status courier publish)"
check 'no list was touched' "$lists_before" "$(dump)"
mv "$work/good-entries" "$entries"
