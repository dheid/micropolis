# shellcheck shell=bash
# package.sh in a git repository made for the test, from the files of the server. Sourced by ../test.sh.

echo '# the package'
repository=$work/repository
in_repository() { git -C "$repository" -c user.name=Test -c user.email=test@example.org -c commit.gpgsign=false \
  -c core.hooksPath=/dev/null "$@"; }
committed() { in_repository add -A && in_repository commit -q --allow-empty -m test; }
package() { # <output> [<options>]: prints what package.sh says and returns its status
  bash "$repository/score-server/package.sh" "$@" 2>&1
}
status_of() { local status=0; package "$@" >"$work/package.out" || status=$?; echo "$status"; }
listed() { unzip -Z1 "$1" | grep -v '/$' | sort | xargs; }

mkdir -p "$repository/score-server/tests" "$repository/score-server/checker" "$repository/score-server/state"
git -C "$repository" init -q
cp -r "$source_folder/public" "$source_folder/src" "$source_folder/config.example.php" "$source_folder/README.md" \
  "$repository/score-server/"
cp "$source_folder/package.sh" "$repository/score-server/" 2>/dev/null || true
echo /score-server/config.php >"$repository/.gitignore"
echo 'a test' >"$repository/score-server/tests/a.sh"
echo 'a checker' >"$repository/score-server/checker/a.sh"
echo 'the limits of this place' >"$repository/score-server/config.php"
committed

check 'package.sh refuses to leave out the key' 1 "$(status_of "$work/none.zip")"
check 'and says which' 1 "$(grep -c 'scores-public.pem is not committed' "$work/package.out")"
check 'and writes nothing' no "$([ -e "$work/none.zip" ] && echo yes || echo no)"
check 'unless it is told to' 0 "$(status_of --without-key "$work/keyless.zip")"

cp "$app/scores-public.pem" "$app/scores-public-spare.pem" "$repository/score-server/"
committed
echo '{}' >"$repository/score-server/state/limits.json"
echo /score-server/state/ >>"$repository/.gitignore"
committed
check 'package.sh builds the ZIP' 0 "$(cd "$work" && status_of one.zip)"
check 'and prints its SHA-256' "$(sha256sum "$work/one.zip" | cut -d ' ' -f 1)" \
  "$(grep -oE '[0-9a-f]{64}' "$work/package.out")"
expected_files="config.example.php $(cd "$source_folder" && find public src -type f | sort | xargs)"
expected_files+=" scores-public-spare.pem scores-public.pem"
check 'which holds the server and its keys alone' "$(tr ' ' '\n' <<<"$expected_files" | sort | xargs)" \
  "$(listed "$work/one.zip")"

# another time, time zone, locale, umask and place of the call
find "$repository" -name '*.php' -exec touch -d '2001-02-03 04:05:06' {} +
(
  umask 077
  cd "$repository/score-server" && TZ=Pacific/Kiritimati LC_ALL=C.UTF-8 bash package.sh "$work/two.zip" >/dev/null
)
TZ=America/Anchorage package "$work/three.zip" >/dev/null
check 'two builds of one commit are equal, byte by byte' 'equal equal' \
  "$(for other in two three; do cmp -s "$work/one.zip" "$work/$other.zip" && echo equal || echo different; done | xargs)"

echo '// changed' >>"$repository/score-server/src/Lock.php"
check 'package.sh refuses a change that is not committed' 1 "$(status_of "$work/changed.zip")"
check 'and writes nothing then' no "$([ -e "$work/changed.zip" ] && echo yes || echo no)"
in_repository checkout -q -- score-server/src/Lock.php
echo new >"$repository/score-server/public/new.php"
check 'package.sh refuses a file that is not committed' 1 "$(status_of "$work/new.zip")"
rm "$repository/score-server/public/new.php"

openssl ecparam -name prime256v1 -genkey -noout -out "$repository/score-server/scores-public.pem"
committed
check 'package.sh refuses a private key in the place of a public one' 1 "$(status_of "$work/private.zip")"
check 'package.sh refuses a wrong call' '2 2' "$(status_of) $(status_of a.zip b.zip)"
