#!/usr/bin/env bash
# Checks an installed score server from outside (README.md): that nothing is open that should be closed.
# It only reads: GET requests and requests that the server must refuse. Two of them count against the
# limit of its address (work.php and run.php without a signature), none is kept. Every finding is one line.
# Needs bash, curl, openssl and coreutils, which the image of the checker has.
#
#   check-installation.sh [options] <address>     <address> is the host name, or https://<host name>
#     --list <path below lists/>   the list whose headers are looked at
#     --ca-file <file>             trust this certificate authority instead of those of the system
#     --http-at <host:port>        connect there for http, with the name of the address (for a test)
#     --https-at <host:port>       the same for https
#
# Exit status: 0 all is right, 1 findings, 2 the server cannot be reached or the call is wrong.
set -uo pipefail

usage() {
  echo "usage: check-installation.sh [--list <path>] [--ca-file <file>] [--http-at <host:port>]" \
    "[--https-at <host:port>] <host name or https://host name>" >&2
  exit 2
}

list=after-10-years/none/modern/medium/all/everyone/summary.json
ca_file=
http_at=
https_at=
address=
while [ $# -gt 0 ]; do
  case $1 in
    --list | --ca-file | --http-at | --https-at)
      [ $# -ge 2 ] || usage
      case $1 in
        --list) list=$2 ;;
        --ca-file) ca_file=$2 ;;
        --http-at) http_at=$2 ;;
        --https-at) https_at=$2 ;;
      esac
      shift 2
      ;;
    -*) usage ;;
    *)
      [ -z "$address" ] || usage
      address=$1
      shift
      ;;
  esac
done
name=${address#https://}
name=${name%/}
[[ $name =~ ^[A-Za-z0-9]([A-Za-z0-9.-]*[A-Za-z0-9])?$ ]] || usage
list=${list#lists/}
[[ $list =~ ^([a-z0-9-]+/)*[a-z0-9-]+\.json$ ]] || usage
[ -z "$ca_file" ] || [ -r "$ca_file" ] || usage

tmp=$(mktemp -d) || exit 2
trap 'rm -rf "$tmp"' EXIT

findings=0
checks=0
unanswered=0
declare -A reported=()

finding() { # <sentence>
  findings=$((findings + 1))
  echo "FINDING  $1"
}

once() { # <kind> <sentence>: a hole that every answer shows is named once
  [ -n "${reported[$1]:-}" ] || { reported[$1]=1; finding "$2"; }
}

skipped() { echo "skipped  $1"; }

connect=()
[ -z "$http_at" ] || connect+=(--connect-to "$name:80:$http_at")
[ -z "$https_at" ] || connect+=(--connect-to "$name:443:$https_at")
trust=()
[ -z "$ca_file" ] || trust=(--cacert "$ca_file")
[ -z "$ca_file$http_at$https_at" ] || echo "note     for a test: not the usual way to $name or its certificate"

# fetch <url> [<curl arguments>...]: sets status (000 without an answer) and result, the exit status of
# curl, and keeps headers and body. Without -q a .curlrc of the caller could switch checks off.
status=
result=0
fetch() {
  local url=$1
  shift
  : >"$tmp/headers"
  : >"$tmp/body"
  result=0
  status=$(curl -q -sS --noproxy '*' --path-as-is --proto '=http,https' --connect-timeout 10 --max-time 20 \
    --max-filesize 262144 "${connect[@]}" "${trust[@]}" -D "$tmp/headers" -o "$tmp/body" -w '%{http_code}' \
    "$@" "$url" 2>"$tmp/error") || result=$?
  status=${status:-000}
  tr -d '\r' <"$tmp/headers" >"$tmp/clean"
}

header() { # <name>: the values of this header of the last answer, one a line
  sed -n "s/^$1:[[:space:]]*//Ip" "$tmp/clean"
}

# What no answer may show, whatever was asked.
inspect() { # <what was asked>
  if grep -qiE '^(x-powered-by|server|x-php[^:]*):.*php|PHP/[0-9]' "$tmp/clean"; then
    once version "$1 names the version of PHP in a header: set expose_php off, or remove the header in the panel."
  fi
  if [ -n "$(header set-cookie)" ]; then
    once cookie "$1 sets a cookie, which the server never does: switch off what adds it (statistics, a protection of the panel)."
  fi
  if grep -qE 'Fatal error|Parse error|Warning(</b>)?: |Notice(</b>)?: |Deprecated(</b>)?: |Uncaught |Stack trace|\.php(</b>)? on line|/(var|srv|home|usr)/[^ <"]+|PHP/[0-9]' "$tmp/body"; then
    once text "$1 answers with the text of an error or a path: set display_errors off in the PHP settings."
  fi
}

# ask <path> [<curl arguments>...]: a request over HTTPS. Fails if there was no answer.
ask() {
  local path=$1
  shift
  checks=$((checks + 1))
  fetch "https://$name/$path" "${insecure[@]}" "$@"
  if [ "$status" = 000 ]; then
    unanswered=$((unanswered + 1))
    skipped "no answer for /$path (curl exit $result): not checked"
    return 1
  fi
  inspect "/$path"
}

# The certificate first: whether a browser and the game would take it.
insecure=()
fetch "https://$name/"
case $result in
  0 | 63) ;;
  60)
    finding "The certificate of $name is not accepted ($(head -n 1 "$tmp/error")): issue one in the panel for exactly this name."
    insecure=(--insecure)
    ;;
  35)
    finding "$name offers no TLS 1.2 or newer: change the TLS settings in the panel."
    ;;
  *)
    echo "$name cannot be reached over HTTPS (curl exit $result): $(head -n 1 "$tmp/error")" >&2
    exit 2
    ;;
esac
server_date=$(header date | head -n 1)

s_client() { # <arguments of openssl s_client>...: the handshake with the server, its report on stdout
  timeout 20 openssl s_client -connect "${https_at:-$name:443}" -servername "$name" "$@" </dev/null 2>&1
}

checks=$((checks + 1))
if s_client | openssl x509 -noout >/dev/null 2>&1; then
  if ! s_client | openssl x509 -noout -checkend $((14 * 86400)) >/dev/null 2>&1; then
    finding "The certificate of $name ends within 14 days ($(s_client | openssl x509 -noout -enddate 2>/dev/null)): renew it in the panel and see that it renews by itself."
  fi
else
  skipped "openssl cannot read the certificate: its end is not checked"
fi

for version in 1 1_1; do
  checks=$((checks + 1))
  text=TLS\ 1.0
  [ "$version" = 1 ] || text=TLS\ 1.1
  # without SECLEVEL=0 openssl does not offer these old versions at all
  report=$(s_client "-tls$version" -cipher 'DEFAULT@SECLEVEL=0')
  if grep -qE '^New, (TLS|SSL)v[^,]*, Cipher is [^(]' <<<"$report"; then
    finding "$name accepts $text: allow only TLS 1.2 and 1.3 in the panel."
  elif grep -qi 'no protocols available' <<<"$report" || ! grep -qE 'written [1-9][0-9]* bytes' <<<"$report"; then
    skipped "this openssl cannot offer $text: not checked"
  fi
done

# The clock: the server refuses the checker beyond 300 seconds.
if [ -n "$server_date" ] && there=$(date -d "$server_date" +%s 2>/dev/null); then
  checks=$((checks + 1))
  apart=$((there - $(date +%s)))
  if [ "${apart#-}" -gt 240 ]; then
    finding "The clock of $name and of this computer differ by ${apart#-} seconds, and beyond 300 the checker is refused: set the right one (NTP)."
  fi
fi

# Who asks without TLS is sent to https of the same name.
for path in '' submit.php; do
  checks=$((checks + 1))
  fetch "http://$name/$path"
  inspect "http://$name/$path"
  to=$(header location | head -n 1)
  if ! { [[ $status =~ ^30[1278]$ ]] && [[ ${to,,} == "https://${name,,}" || ${to,,} == "https://${name,,}/"* ]]; }; then
    [ "$status" != 000 ] || status='nothing at all'
    once redirect "http://$name/$path does not redirect to https://$name/ (it answers $status): turn on the permanent redirect to HTTPS in the panel."
  fi
done

# Nothing of these files, whatever the spelling, and no list of files.
hidden() { # <path> [<further status that is a refusal>]
  ask "$1" || return 0
  if ! [[ $status =~ ^(403|404${2:+|$2})$ ]] ||
    grep -qE '<\?php|BEGIN [A-Z ]*KEY|enable_post_data_reading|RewriteEngine|"senders"|^\[core\]' "$tmp/body"; then
    finding "/$1 is answered with $status instead of being refused: the subdomain must lead to the folder public/, and Apache must read its .htaccess (AllowOverride All, no static files past it)."
  fi
}

for path in '' lists/ state/ src/; do
  if ask "$path"; then
    if grep -qiE '<title>Index of|<h1>Index of|Parent Directory</a>' "$tmp/body"; then
      finding "The server lists the files of /$path: switch off directory listing in the panel, and let Apache read .htaccess."
    elif ! [[ $status =~ ^(403|404)$ ]]; then
      finding "/$path is answered with $status instead of 403 or 404: check the folder of the subdomain and .htaccess."
    fi
  fi
done
for path in state/limits.json state/last-request state/entries.gpg src/State.php src/Settings.php config.php config.example.php \
  scores-public.pem scores-public-spare.pem .htaccess .user.ini .git/HEAD .git/config lists/.htaccess index.php \
  lists/x.php lists/x.php.json submit.php/x submit.php~ submit.php.bak work.php.bak; do
  hidden "$path"
done
if ask public/submit.php && ! [[ $status =~ ^(403|404)$ ]]; then
  finding "The subdomain does not lead to the folder public but to the one above it (/public/submit.php answers $status): change the document root in the panel."
fi
# other spellings, which some servers read as the same file; 400 refuses them too
for path in /src/State.php ./config.php %2e%2e/src/State.php public/../src/State.php lists/../config.php \
  lists/%2e%2e/%2e%2e/config.php ..%2fconfig.php src%2fState.php %63onfig.php; do
  hidden "$path" 400
done

# The headers of every answer, on one of a script and, if there is one, on a list.
headers() { # <path>
  local value
  checks=$((checks + 1))
  if [ "$(header x-content-type-options | head -n 1 | cut -d , -f 1)" != nosniff ]; then
    once nosniff "$1 comes without X-Content-Type-Options: nosniff: Apache must read .htaccess, with mod_headers."
  fi
  value=$(header strict-transport-security)
  if [ -z "$value" ] || ! grep -qE 'max-age="?[1-9]' <<<"$value"; then
    once hsts "$1 comes with no Strict-Transport-Security: .htaccess sends it when Apache knows the request came over HTTPS (mod_headers, mod_ssl)."
  elif grep -qiE 'includeSubDomains|preload' <<<"$value"; then
    once subdomains "$1 sends Strict-Transport-Security with includeSubDomains or preload, which binds other names than this one: switch off the HSTS of the panel."
  fi
}
# Each script refuses what it must, and says nothing.
refuses() { # <expected status, as a pattern> <path> <what was sent> [<curl arguments>...]
  local expected=$1 path=$2 what=$3
  shift 3
  ask "$path" "$@" || return 0
  if ! [[ $status =~ ^($expected)$ ]]; then
    finding "$path answers $status to $what, not ${expected//|/ or }: the files of public/ or .htaccess are not the right ones, or PHP's error log says why."
  fi
}
refuses 403 submit.php 'a POST without its header' -d a=b
refuses 403 delete.php 'a POST without its header' -d a=b
refuses '403|429' store.php 'a POST without a signature' -H 'Content-Type: application/json' -d '{}'
refuses '403|429' backup.php 'a POST without a signature' -d x
# these two count against the limit of other requests of this address
refuses '403|429' work.php 'a GET without a signature'
# the headers of that answer, so that no further request counts
[ "$status" = 000 ] || headers work.php
refuses '403|429' 'run.php?id=00000000-0000-4000-8000-000000000000' 'a GET without a signature'
# While state/closed is there, the scripts of the players answer every request with 503. A broken server
# does so on work.php too, which the switch leaves alone.
closed_or_wrong_method() { # <script>
  ask "$1" || return 0
  case $status in
    405) ;;
    503) skipped "$1 answers 503, the server is closed (state/closed): what it says to a GET is not checked" ;;
    *) finding "$1 answers $status to a GET, not 405: the files of public/ or .htaccess are not the right ones, or PHP's error log says why." ;;
  esac
}
closed_or_wrong_method submit.php
closed_or_wrong_method delete.php
refuses 405 store.php 'a GET'
refuses 405 backup.php 'a GET'
refuses 405 submit.php 'a PUT' -X PUT
refuses 405 work.php 'a POST' -d a=b
refuses 405 run.php 'a POST' -d a=b
# Too large a body. Expect: 100-continue, so that a server that refuses at once gets none of it. A closed
# server answers 503 first, which says nothing about the size.
too_large() { # <script> <size> <curl arguments>...
  local script=$1 size=$2
  shift 2
  head -c "$size" /dev/zero >"$tmp/large"
  ask "$script" -H 'Expect: 100-continue' --expect100-timeout 10 --data-binary "@$tmp/large" "$@" || return 0
  if [ "$status" = 503 ] && [[ $script != @(store|backup).php ]]; then
    skipped "$script answers 503, the server is closed: its limit of size is not checked"
  elif [ "$status" != 413 ]; then
    finding "$script answers $status to a body above its limit, not 413: check that Apache reads .htaccess and that nothing in front changes the answer."
  fi
}
too_large submit.php 1500001 -H 'X-Micropolis-Score: 1'
too_large delete.php 2049 -H 'X-Micropolis-Score: 1'
# a time and a signature of the right form: the size is refused before the signature is looked at
for path in store.php backup.php; do
  too_large "$path" 6000001 -H "X-Scores-Time: $(date +%s)000" -H 'X-Scores-Signature: AAAA'
done

if ask "lists/$list"; then
  case $status in
    404) skipped "there is no list lists/$list yet: its headers are not checked" ;;
    200)
      headers "lists/$list"
      if [ "$(header cache-control)" != 'public, max-age=300' ]; then
        finding "lists/$list comes without Cache-Control: public, max-age=300: if nginx gives out json files itself, switch that off."
      fi
      ;;
    *) finding "lists/$list is answered with $status, not 200 or 404: Apache must be able to read public/lists/." ;;
  esac
fi

if [ "$findings" -gt 0 ]; then
  echo "$findings findings on $name"
  exit 1
fi
if [ "$unanswered" -gt 0 ]; then
  echo "$name did not answer everything: nothing is proved" >&2
  exit 2
fi
echo "All right: $name passed $checks checks."
