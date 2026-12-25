# shellcheck shell=bash
# backup.php, which keeps the encrypted backup of the entries. Sourced by ../test.sh.

echo '# the backup of the entries'
kept=$state/entries.gpg
same_as_kept() { if cmp -s "$1" "$kept"; then echo same; else echo other; fi; } # <file>

# bytes that are no text, as an encrypted file has them
head -c 5000 /dev/urandom >"$work/first.gpg"
head -c 300 /dev/urandom >"$work/second.gpg"
check 'keeps a backup' 204 "$(signed POST backup.php "$work/first.gpg")"
check 'as it is' same "$(same_as_kept "$work/first.gpg")"
check 'which nobody else on the computer can read' 600 "$(stat -c %a "$kept" 2>/dev/null)"
check 'the next one' 204 "$(signed POST backup.php "$work/second.gpg")"
check 'replaces it' 'same entries.gpg' "$(same_as_kept "$work/second.gpg") $(cd "$state" && echo entries*)"
check 'leaves no temporary file' '' "$(find "$state" -maxdepth 1 -name '.new-*')"

head -c 6000000 /dev/urandom >"$work/largest.gpg"
printf x | cat "$work/largest.gpg" - >"$work/too-large.gpg"
check 'keeps one of 6 MB' '204 same' "$(signed POST backup.php "$work/largest.gpg") $(same_as_kept "$work/largest.gpg")"
check 'refuses a larger one' 413 "$(signed POST backup.php "$work/too-large.gpg")"
check 'refuses an empty one' 400 "$(signed POST backup.php /dev/null)"
check 'refuses to give it out' 405 "$(signed GET backup.php)"
time=$(now)
check 'refuses one that a stranger signed' 403 "$(send POST backup.php "$time" \
  "$(signature "$work/stranger.key" POST backup.php "$time" "$work/first.gpg")" "$work/first.gpg")"
time=$(now)
check 'refuses one that was signed for another script' 403 "$(send POST backup.php "$time" \
  "$(signature "$work/checker.key" POST store.php "$time" "$work/first.gpg")" "$work/first.gpg")"
check 'and keeps the one it has' same "$(same_as_kept "$work/largest.gpg")"
: >"$state/closed"
check 'takes a backup while the server is closed' '204 same' \
  "$(signed POST backup.php "$work/first.gpg") $(same_as_kept "$work/first.gpg")"
rm -f "$state/closed" "$kept"
