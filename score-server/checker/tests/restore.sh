# shellcheck shell=bash
# Storing all lists again, bringing back an old version of the entries and the change to the spare key.

# the files of the server that name a run, and the states of the entries
lists_with() { grep -rl "$(run_id "$1")" "$lists" 2>/dev/null | wc -l | tr -d ' '; } # <number>
states_with() { # <number> : the states that hold the entry
  local state found=0
  for state in "$entries"/state-*.json; do
    [ -z "$(jq -r --arg id "$(run_id "$1")" '.entries[] | select(.id == $id) | .id' "$state")" ] || found=$((found + 1))
  done
  echo "$found"
}
marks() { count "$entries" "removed-*-$(run_id "$1")"; } # <number>

submit 40 3.12.0 "$value"
submit 41 3.12.0 "$value"
cycle || true
before=$(dump)
rm -rf "${app:?}/state" "${lists:?}"
check 'storing all lists again' 0 "$(status courier publish --all)"
check 'gives the same lists as before the server lost them' "$before" "$(dump)"

# the old version, which still has run 41
cp "$entries/state-$(highest).json" "$work/old-state.json"
ask_removal 40
post delete.php "id=$(run_id 41)&secret=$(secret_of wrong)"
cycle || true
ask_removal 41
cycle || true
check 'a removal is remembered' '1 1' "$(marks 40) $(marks 41)"
check 'and no kept state of the entries holds the removed entry' '0 0' "$(states_with 40) $(states_with 41)"
# one that comes after the old version
submit 42 3.12.0 "$value"
cycle || true

number=$(highest)
cp "$work/old-state.json" "$entries/state-$((number + 1)).json"
sha256sum <"$work/old-state.json" >"$entries/state-$((number + 1)).sha256"
check 'the old version has the removed entries' '1 1' "$(grep -c "$(run_id 40)" "$work/old-state.json") $(grep -c \
  "$(run_id 41)" "$work/old-state.json")"
check 'storing all from an old version' 0 "$(status courier publish --all)"
check 'leaves no removed entry in any list, only the status' '1 1' "$(lists_with 40) $(lists_with 41)"
check 'which says that it is removed' 'REMOVED REMOVED' "$(told 40) $(told 41)"
check 'nor a file that only a newer version knew' 0 "$(lists_with 42)"
check 'and no kept state holds them' '0 0' "$(states_with 40) $(states_with 41)"
check 'while the older entries are listed' yes "$([ -s "$list/page-1.json" ] && echo yes || echo no)"

# a wrong key removes nothing and is not remembered
submit 43 3.12.0 "$value"
cycle || true
post delete.php "id=$(run_id 43)&secret=$(secret_of wrong)"
cycle || true
check 'a request with a wrong key is not remembered' '0 1' \
  "$(marks 43) $(content "$list/page-1.json" '.entries[].id' | grep -c "$(run_id 43)")"

# 14 days are over, as are the last backups
old_mark=$entries/removed-$(date -u -d '16 days ago' +%F)-$(run_id 90)
young_mark=$entries/removed-$(date -u -d '14 days ago' +%F)-$(run_id 91)
touch "$old_mark" "$young_mark"
courier publish || true
check 'a removal is forgotten after the backups are gone' 'gone kept' \
  "$([ -e "$old_mark" ] && echo kept || echo gone) $([ -e "$young_mark" ] && echo kept || echo gone)"

# the change to the spare key
openssl genpkey -algorithm EC -pkeyopt ec_paramgen_curve:P-256 -out "$work/spare.key"
openssl ec -in "$work/spare.key" -pubout -out "$app/scores-public-spare.pem" 2>/dev/null
signed_by() { # <public key> : how many of the lists and how many of all it signed
  local file right=0 all=0
  while read -r file; do
    all=$((all + 1))
    jq -r .signature "$file" | openssl base64 -d -A >"$work/signature"
    { printf 'micropolis-scores-list\n'; jq -j .content "$file"; } |
      openssl dgst -sha256 -verify "$1" -signature "$work/signature" >/dev/null 2>&1 && right=$((right + 1))
  done < <(find "$lists" -name '*.json')
  echo "$right of $all"
}
files=$(find "$lists" -name '*.json' | wc -l | tr -d ' ')
check 'the lists are signed again with the spare key' '0 0' \
  "$(MICROPOLIS_SCORE_KEY=$work/spare.key status courier publish --all) $(MICROPOLIS_SCORE_KEY=$work/spare.key \
    status courier alive)"
check 'stored and taken, the sign of life too' "$((files + 1)) of $((files + 1))" \
  "$(signed_by "$app/scores-public-spare.pem")"
check 'and none is left with the old key' "0 of $((files + 1))" "$(signed_by "$app/scores-public.pem")"
courier publish --all || true
