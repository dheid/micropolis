# shellcheck shell=bash
# What the requests of the checker remove. Sourced by ../test.sh.

echo '# cleaning'
rm -rf "${state:?}"
limits
run 1 >/dev/null
run 2 >/dev/null
ask b >/dev/null
# inside the folder of the server, where open_basedir would not stand in the way
mkdir -p "$app/public/lists/old/deep" "$app/outside"
left=.new-0123456789abcdef0123456789abcdef
fresh=.new-fedcba9876543210fedcba9876543210
for folder in "$state" "$pending" "$state/deletions" "$app/public/lists" "$app/public/lists/old/deep" "$app/outside"; do
  touch "$folder/$left" "$folder/$fresh"
  touch -d '2 hours ago' "$folder/$left"
done
ln -s "$app/outside" "$app/public/lists/old/link"
touch -d '31 days ago' "$pending/$(numbered 1).json"
touch -d '29 days ago' "$pending/$(numbered 2).json"
age_limits 3601
signed GET work.php >/dev/null

there() { if [ -e "$1" ]; then echo yes; else echo no; fi; }
for folder in "$state" "$pending" "$state/deletions" "$app/public/lists" "$app/public/lists/old/deep"; do
  check "removes an old left file in ${folder#"$work/"}" no "$(there "$folder/$left")"
  check 'keeps a new one there, which may be being written' yes "$(there "$folder/$fresh")"
done
check 'removes nothing through a link' yes "$(there "$app/outside/$left")"
check 'removes a run that waited 30 days' no "$(there "$pending/$(numbered 1).json")"
check 'keeps a younger one' yes "$(there "$pending/$(numbered 2).json")"
check 'keeps requests for removal' 1 "$(find "$state/deletions" -name '*.json' | wc -l | tr -d ' ')"
check 'forgets the senders of an hour ago and keeps the checker' 1 "$(jq '.senders | length' "$state/limits.json")"
rm -rf "${app:?}/public/lists/old" "${app:?}/outside"
rm -f "${app:?}/public/lists/.new-fedcba9876543210fedcba9876543210"
