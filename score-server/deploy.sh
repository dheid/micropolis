#!/usr/bin/env bash
# Puts the ZIP of package.sh on the web space, over FTP with TLS (README.md, "Update by GitHub Actions").
#
#   deploy.sh <zip>
#
# MICROPOLIS_DEPLOY_HOST      host name of the FTP server, as in its certificate
# MICROPOLIS_DEPLOY_USER      an account that opens the folder of the score server and nothing else
# MICROPOLIS_DEPLOY_PASSWORD  its password
#
# It replaces public/, src/, the public keys and config.example.php, and removes the files of the last
# upload that the server no longer has. state/, config.php and public/lists/ stay as they are. All files are
# uploaded beside the old ones first, so a broken connection changes nothing, and then renamed in one go.
# Its output is public in the log of a workflow, so it names neither the account nor what else it sees.
#
# Exit status: 0 the server has the files, 1 it was refused or failed, 2 the call is wrong.
set -euo pipefail

fail() { # <status> <sentence>
  echo "deploy.sh: $2" >&2
  exit "$1"
}

[ $# -eq 1 ] || fail 2 'usage: deploy.sh <zip>'
[ -r "$1" ] || fail 2 'the ZIP cannot be read'
host=${MICROPOLIS_DEPLOY_HOST:-}
user=${MICROPOLIS_DEPLOY_USER:-}
password=${MICROPOLIS_DEPLOY_PASSWORD:-}
[[ $host =~ ^[A-Za-z0-9]([A-Za-z0-9.-]*[A-Za-z0-9])?$ ]] || fail 2 'MICROPOLIS_DEPLOY_HOST must be a host name'
[ -n "$user" ] && [ -n "$password" ] || fail 2 'MICROPOLIS_DEPLOY_USER or MICROPOLIS_DEPLOY_PASSWORD is missing'
[[ $user$password != *[[:cntrl:]]* ]] || fail 2 'the account or password holds a control character'

# the files of the server, and what may lie beside them in its folder
readonly SERVER_FILE='^(config\.example\.php|scores-public(-spare)?\.pem|(public|src)/[A-Za-z0-9._-]*[A-Za-z0-9])$'
readonly KNOWN='^(\.|\.\.|public|src|state|config\.php|config\.example\.php|scores-public(-spare)?\.pem|deployed|incoming)$'

work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
umask 077

quoted() { # <text>: as a value in a configuration file of curl
  local text=${1//\\/\\\\}
  printf '"%s"' "${text//\"/\\\"}"
}

# the password goes into a file and not into an argument, which other programs could see
{
  echo "user = $(quoted "$user:$password")"
  printf '%s\n' silent ssl-reqd tlsv1.2 globoff fail-early 'proto = "=ftp"' 'connect-timeout = 20' 'max-time = 120'
} >"$work/account"
ftp() { curl -q -K "$work/account" "$@" 2>/dev/null; }

files() { (cd "$work/new" && find . -type f -printf '%P\n' | LC_ALL=C sort); }

mkdir "$work/new"
unzip -q "$1" -d "$work/new" || fail 1 'the ZIP is damaged'
[ -z "$(cd "$work/new" && find . ! -type f ! -type d)" ] || fail 1 'the ZIP holds a link'
mapfile -t new < <(files)
for file in "${new[@]}"; do
  [[ $file =~ $SERVER_FILE ]] || fail 1 "the ZIP holds a file that is not of the server: $file"
done
[ -s "$work/new/public/submit.php" ] && [ -s "$work/new/src/Submission.php" ] || fail 1 'the ZIP holds no server'

# an account for more than this folder would open every site of the web space to whoever has it
status=0
ftp --list-only "ftp://$host/" >"$work/root" || status=$?
[ "$status" -eq 0 ] || fail 1 "no connection, no right certificate or no sign-in (curl: $status)"
tr -d '\r' <"$work/root" >"$work/names"
if ! grep -qx public "$work/names" || ! grep -qx src "$work/names"; then
  fail 1 'the account does not open the folder of the server, or the server was never installed by hand'
fi
if grep -qvE "$KNOWN" "$work/names"; then
  fail 1 'the folder of the account holds something that is not of the score server: use an account for this folder alone, and remove what was left there'
fi

# what the last upload left here; only files of the server are ever removed
old=()
if grep -qx deployed "$work/names"; then
  ftp "ftp://$host/deployed" -o "$work/deployed" || fail 1 'the note of the last upload cannot be read'
  while read -r _ file; do
    [[ $file =~ $SERVER_FILE ]] && [ ! -e "$work/new/$file" ] && old+=("$file")
  done < <(tr -d '\r' <"$work/deployed" | grep -v '^#')
fi

echo "# $(unzip -z "$1" | grep -xE '[0-9a-f]{40}|[0-9a-f]{64}' || echo 'unknown commit')" >"$work/note"
(cd "$work/new" && sha256sum "${new[@]}") >>"$work/note"

uploads=()
for file in "${new[@]}"; do uploads+=(-T "$work/new/$file" "ftp://$host/incoming/$file"); done
uploads+=(-T "$work/note" "ftp://$host/incoming/deployed")
ftp --ftp-create-dirs "${uploads[@]}" >/dev/null ||
  fail 1 'the upload failed; the server still has its old files'

# one session: the classes before the scripts that use them, the note last. An asterisk lets a command fail.
commands=()
move() { commands+=(-Q "RNFR incoming/$1" -Q "RNTO $1"); }
for file in "${new[@]}"; do [[ $file == public/* ]] || move "$file"; done
for file in "${new[@]}"; do [[ $file != public/* ]] || move "$file"; done
for file in "${old[@]}"; do commands+=(-Q "*DELE $file"); done
move deployed
for folder in incoming/public incoming/src incoming; do commands+=(-Q "*RMD $folder"); done
ftp --list-only "${commands[@]}" "ftp://$host/" >/dev/null ||
  fail 1 'the files are uploaded, but not all are in place: run it again'

echo "The server has the ${#new[@]} files of $(head -n 1 "$work/note" | cut -c 3-); ${#old[@]} old ones are removed."
