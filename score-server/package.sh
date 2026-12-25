#!/usr/bin/env bash
# Makes the ZIP to upload to the web space (README.md) from the committed files of HEAD, and prints its
# SHA-256. Two builds of one commit are equal byte by byte.
#
#   package.sh [--without-key] <out.zip>
#
# Without a committed scores-public.pem it stops, because such a server refuses the checker; with
# --without-key it makes the ZIP all the same.
set -euo pipefail

usage() {
  echo 'usage: package.sh [--without-key] <out.zip>' >&2
  exit 2
}

fail() {
  echo "package.sh: $1" >&2
  exit 1
}

without_key=
if [ "${1:-}" = --without-key ]; then
  without_key=1
  shift
fi
[ $# -eq 1 ] && [[ $1 != -* ]] || usage
out=$(realpath -m -- "$1")
cd "$(dirname "$0")"

changes=$(git status --porcelain --untracked-files=all -- .)
[ -z "$changes" ] || fail "commit or remove these changes first:
$changes"

files=(public src config.example.php)
for key in scores-public.pem scores-public-spare.pem; do
  if git cat-file -e "HEAD:./$key" 2>/dev/null; then
    pem=$(git show "HEAD:./$key")
    [[ $pem == '-----BEGIN PUBLIC KEY-----'* && $pem != *'PRIVATE KEY'* ]] || fail "$key is not a public key"
    files+=("$key")
  elif [ -n "$without_key" ]; then
    echo "note: $key is not committed and not in the ZIP" >&2
  elif [ "$key" = scores-public.pem ]; then
    fail "$key is not committed (README.md, Keys): the server would refuse the checker. --without-key makes the ZIP all the same"
  else
    echo "note: there is no spare key ($key)" >&2
  fi
done

part=$(mktemp "$out.XXXXXX")
trap 'rm -f "$part"' EXIT
# the times in a ZIP are local ones, and settings of this computer must not change line ends
TZ=UTC0 git -c core.autocrlf=false -c core.eol=lf archive --format=zip HEAD -- "${files[@]}" >"$part"
chmod 644 "$part"
mv "$part" "$out"
sha256sum <"$out" | cut -d ' ' -f 1
