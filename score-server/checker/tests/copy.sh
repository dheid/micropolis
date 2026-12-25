# shellcheck shell=bash
# copy-entries.sh, the weekly encrypted copy of the entries, against the fake gcloud and a real gpg with keys
# made here.

copy_home=$work/gnupg
mkdir -m 700 "$copy_home"
GNUPGHOME=$copy_home gpg --batch --quiet --passphrase '' --quick-generate-key copy@example.org default default 1d \
  >"$work/gpg.log" 2>&1
for program in gpg gpg-agent tar; do
  ln -sf "$(command -v "$program")" "$bin/$program"
done

new_project
bucket=$FAKE_STATE/objects-$project-entries
mkdir "$bucket"
echo '{"entries":["ENTRY-OF-SOMEBODY"]}' >"$bucket/state-3.json"
sha256sum <"$bucket/state-3.json" >"$bucket/state-3.sha256"
: >"$bucket/removed-2026-01-01-00000000-0000-4000-8000-000000000001"

copies=$work/copies
mkdir "$copies"
copy_entries() { # <arguments...>: the status is printed
  local result=0
  env -i PATH="$bin" HOME="$work" TMPDIR="$work" GNUPGHOME="$copy_home" FAKE_STATE="$FAKE_STATE" \
    bash "$here/copy-entries.sh" "$@" >"$work/copy.log" 2>&1 </dev/null || result=$?
  echo "$result"
}
# the decrypted copy, unpacked into a fresh folder
unpacked() { # <copy>
  rm -rf "${work:?}/unpacked"
  mkdir "$work/unpacked"
  GNUPGHOME=$copy_home gpg --batch --quiet --decrypt "$1" 2>>"$work/gpg.log" | tar -C "$work/unpacked" -x &&
    echo "$work/unpacked"
}
same_as_bucket() { diff -r "$bucket" "$(unpacked "$copies/entries.gpg")" >/dev/null 2>&1 && echo same || echo not; }

check 'one command makes the copy' 0 "$(copy_entries "$project" "$copies/entries.gpg" copy@example.org)"
check 'it holds every file of the entries' same "$(same_as_bucket)"
check 'and nothing of them in plain text' 0 "$(grep -c ENTRY-OF-SOMEBODY "$copies/entries.gpg" || true)"

rm "$bucket/state-3.json" "$bucket/state-3.sha256"
echo '{"entries":[]}' >"$bucket/state-4.json"
check 'the next copy' 0 "$(copy_entries "$project" "$copies/entries.gpg" copy@example.org)"
check 'replaces the one before' 'same entries.gpg' "$(same_as_bucket) $(ls -A "$copies")"

before=$(sha256sum <"$copies/entries.gpg")
check 'a copy for an unknown key fails' 1 \
  "$([ "$(copy_entries "$project" "$copies/entries.gpg" nobody@example.org)" = 0 ] && echo 0 || echo 1)"
mv "$bucket" "$bucket.away"
mkdir "$bucket"
check 'as does one of an empty bucket' 1 "$(copy_entries "$project" "$copies/entries.gpg" copy@example.org)"
rmdir "$bucket"
check 'and one that cannot be fetched' 1 \
  "$([ "$(copy_entries "$project" "$copies/entries.gpg" copy@example.org)" = 0 ] && echo 0 || echo 1)"
check 'the copy before stays as it is' "$before entries.gpg" "$(sha256sum <"$copies/entries.gpg") $(ls -A "$copies")"
GNUPGHOME=$copy_home gpgconf --kill all
