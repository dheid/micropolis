#!/usr/bin/env bash
# Tests the report server from outside: starts it in PHP's own web server beside a stand-in for the
# GitHub API (test-github.php) that stores what it gets, sends requests with curl and checks the
# status and the issue. Needs PHP and curl.
set -euo pipefail
cd "$(dirname "$0")"

work=$(mktemp -d)
port=${PORT:-18176}
github=$((port + 1))
url="http://127.0.0.1:$port/"
failures=0
server=

start() { # <reports per sender> [<mode of the repository>]
  stop
  rm -rf "$work/state"
  mkdir "$work/state"
  forget
  echo "${2:-private}" >"$work/mode"
  # at the end of a request the configuration logs whether the script could still read this file outside its folders
  cat >"$work/config.php" <<PHP
<?php
register_shutdown_function(static function () {
    error_log(@is_readable('$work/config.php') ? 'outside open' : 'outside closed');
});
return ['repository' => 'me/reports', 'token' => 'secret-token', 'state' => '$work/state',
    'perSender' => $1, 'perDay' => 100, 'api' => 'http://127.0.0.1:$github'];
PHP
  MICROPOLIS_REPORT_CONFIG="$work/config.php" php -d post_max_size=8M -d display_errors=0 \
    -S "127.0.0.1:$port" -t public >"$work/log" 2>&1 &
  server=$!
  curl -s -o /dev/null --retry 20 --retry-connrefused --retry-delay 1 "$url"
}

stop() {
  if [ -n "$server" ]; then
    kill "$server" 2>/dev/null || true
    wait "$server" 2>/dev/null || true
  fi
}

forget() { rm -f "$work/issue" "$work/screenshot.png" "$work/city.cty" "$work/report.txt"; }

trap 'stop; kill "$api" 2>/dev/null || true; rm -rf "$work"' EXIT

post() { # <curl arguments...>: prints the status
  curl -s -o /dev/null -w '%{http_code}' -H 'X-Micropolis-Report: 1' "$@" "$url"
}

check() { # <name> <expected> <actual>
  if [ "$2" = "$3" ]; then
    echo "ok    $1"
  else
    echo "FAIL  $1: expected $2, got $3"
    failures=$((failures + 1))
  fi
}

filed() { # <text>: whether the issue contains it
  if grep -qF -- "$1" "$work/issue" 2>/dev/null; then echo yes; else echo no; fi
}

same() { if cmp -s "$1" "$2"; then echo yes; else echo no; fi; }

base64url() { base64 -w0 "$1" | tr '+/' '-_' | tr -d '='; }

png='iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk-M9QDwADhgGAWjR9awAAAABJRU5ErkJggg'
head -c 27120 /dev/zero >"$work/city"
head -c 9000000 /dev/zero | tr '\0' 'a' >"$work/large"
printf 'picture=' >"$work/picture-field"
head -c 5000000 /dev/zero | tr '\0' 'A' >>"$work/picture-field"
printf 'city=' >"$work/city-field"
base64url "$work/city" >>"$work/city-field"
printf 'text=' >"$work/text-field"
head -c 100000 /dev/zero | tr '\0' 'x' >>"$work/text-field"

STORE="$work" php -S "127.0.0.1:$github" test-github.php >"$work/github-log" 2>&1 &
api=$!
echo private >"$work/mode"
curl -s -o /dev/null --retry 20 --retry-connrefused --retry-delay 1 "http://127.0.0.1:$github/"

start 100
check 'takes a report' 204 "$(post -d 'title=No power' -d 'text=It is dark')"
check 'names the problem in the title' 'No power' "$(head -1 "$work/issue")"
check 'files the text' yes "$(filed 'It is dark')"
check 'names no picture without one' no "$(filed 'screenshot.png')"
check 'locks itself out of the rest of the web space' 'outside closed' "$(grep -o 'outside .*' "$work/log")"

check 'takes a picture, a city and a reply address' 204 "$(post -d text=x -d "picture=$png" \
  -d "@$work/city-field" -d reply=player@example.org)"
check 'shows the picture' yes "$(filed '![screenshot.png](https://github.example/screenshot.png?raw=true)')"
check 'links the city' yes "$(filed '[city.cty](https://github.example/city.cty)')"
check 'stores the city unchanged' yes "$(same "$work/city" "$work/city.cty")"
check 'tells the address for questions' yes "$(filed 'Reply to: player@example.org')"

# shellcheck disable=SC2016 # the backticks are the text of the report, not a command
post --data-urlencode $'text=```\n@someone' >/dev/null
check 'keeps the text of a stranger in a code block' yes "$(filed '````')"

check 'takes a text too long for an issue' 204 "$(post -d "@$work/text-field")"
check 'stores the long text as a file' 100000 "$(wc -c <"$work/report.txt" | tr -d ' ')"
check 'keeps the issue within the limit of GitHub' yes \
  "$([ "$(wc -c <"$work/issue")" -lt 65536 ] && echo yes || echo no)"

forget
check 'refuses a report without text' 400 "$(post -d text=)"
check 'refuses a list instead of a text' 400 "$(post -d 'text[]=x')"
check 'refuses text that is no UTF-8' 400 "$(post -d 'text=%ff%fe')"
check 'refuses a picture that is no PNG' 400 "$(post -d text=x -d picture=PHN2Zz4)"
check 'refuses a picture that is no Base64' 400 "$(post -d text=x -d 'picture=%%%')"
check 'refuses a city of a wrong size' 400 "$(post -d text=x -d city=AAAA)"
check 'refuses an invalid reply address' 400 "$(post -d text=x -d reply=nobody)"
check 'refuses a picture that is too large' 413 "$(post -d text=x -d "@$work/picture-field")"
check 'refuses a request that is too large' 413 "$(post --data-binary "@$work/large")"
check 'refuses other methods' 405 "$(post -G)"
check 'refuses requests of web pages' 403 \
  "$(curl -s -o /dev/null -w '%{http_code}' -d text=x "$url")"
check 'files nothing it refuses' no "$(filed '')"

check 'answers a check' 204 "$(post -d check=1)"
check 'files nothing for a check' no "$(filed '')"

start 2
post -d text=x >/dev/null
post -d text=x >/dev/null
check 'refuses too many reports of one sender' 429 "$(post -d text=x)"
check 'stores no address of a sender' no \
  "$(if grep -rqF 127.0.0 "$work/state"; then echo yes; else echo no; fi)"

start 100 public
check 'refuses to file in a public repository' 502 "$(post -d text=x)"
check 'publishes nothing' no "$(filed '')"
start 100 public
check 'fails a check if the repository is public' 502 "$(post -d check=1)"

start 100 broken
check 'passes a check before a report is lost' 204 "$(post -d check=1)"
check 'tells when the issue cannot be filed' 502 "$(post -d text=x)"
check 'fails a check after a report was lost' 502 "$(post -d check=1)"
touch -d '2 days ago' "$work/state/lost"
check 'forgets a lost report after a day' 204 "$(post -d check=1)"
check 'keeps the token out of the log' no \
  "$(if grep -qF secret-token "$work/log"; then echo yes; else echo no; fi)"

[ "$failures" -eq 0 ] || { cat "$work/log"; exit 1; }
