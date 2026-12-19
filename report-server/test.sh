#!/usr/bin/env bash
# Tests the report server from outside: starts it in PHP's own web server with a fake sendmail that
# stores the mail, sends requests with curl and checks the status and the mail. Needs PHP, curl and
# the libraries (composer install).
set -euo pipefail
cd "$(dirname "$0")"

work=$(mktemp -d)
port=${PORT:-18176}
url="http://127.0.0.1:$port/"
failures=0
server=

start() { # <reports per sender> [<exit status of sendmail>]
  stop
  rm -rf "$work/state" "$work/mail"
  printf '#!/bin/sh\ncat >"%s"\nexit %s\n' "$work/mail" "${2:-0}" >"$work/sendmail"
  chmod +x "$work/sendmail"
  cat >"$work/config.php" <<PHP
<?php return ['to' => 'to@example.org', 'from' => 'from@example.org', 'state' => '$work/state',
    'perSender' => $1, 'perDay' => 100];
PHP
  MICROPOLIS_REPORT_CONFIG="$work/config.php" php -d post_max_size=8M \
    -d sendmail_path="$work/sendmail" -d display_errors=0 -S "127.0.0.1:$port" -t public \
    >"$work/log" 2>&1 &
  server=$!
  curl -s -o /dev/null --retry 20 --retry-connrefused --retry-delay 1 "$url"
}

stop() {
  if [ -n "$server" ]; then
    kill "$server" 2>/dev/null || true
    wait "$server" 2>/dev/null || true
  fi
}

trap 'stop; rm -rf "$work"' EXIT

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

mailed() { # <text>: whether the mail contains it
  if grep -qF -- "$1" "$work/mail" 2>/dev/null; then echo yes; else echo no; fi
}

base64url() { base64 -w0 "$1" | tr '+/' '-_' | tr -d '='; }

png='iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk-M9QDwADhgGAWjR9awAAAABJRU5ErkJggg'
head -c 27120 /dev/zero >"$work/city"
head -c 9000000 /dev/zero | tr '\0' 'a' >"$work/large"
printf 'picture=' >"$work/picture-field"
head -c 5000000 /dev/zero | tr '\0' 'A' >>"$work/picture-field"
printf 'city=' >"$work/city-field"
base64url "$work/city" >>"$work/city-field"

start 100
check 'takes a report' 204 "$(post -d 'title=No power' -d 'text=It is dark')"
check 'mails it to the configured address' yes "$(mailed 'To: to@example.org')"
check 'names the problem in the subject' yes "$(mailed 'Subject: Micropolis report: No power')"
check 'mails the text' yes "$(mailed 'It is dark')"

check 'takes a picture, a city and a reply address' 204 "$(post -d text=x -d "picture=$png" \
  -d "@$work/city-field" -d reply=player@example.org)"
check 'attaches the picture' yes "$(mailed 'filename=screenshot.png')"
check 'attaches the city' yes "$(mailed 'filename=city.cty')"
check 'answers go to the player' yes "$(mailed 'Reply-To: player@example.org')"

rm -f "$work/mail"
check 'refuses a report without text' 400 "$(post -d text=)"
check 'refuses a list instead of a text' 400 "$(post -d 'text[]=x')"
check 'refuses text that is no UTF-8' 400 "$(post -d 'text=%ff%fe')"
check 'refuses a picture that is no PNG' 400 "$(post -d text=x -d picture=PHN2Zz4)"
check 'refuses a picture that is no Base64' 400 "$(post -d text=x -d 'picture=%%%')"
check 'refuses a city of a wrong size' 400 "$(post -d text=x -d city=AAAA)"
check 'refuses an invalid reply address' 400 "$(post -d text=x -d reply=nobody)"
check 'refuses a second header in the reply address' 400 \
  "$(post -d text=x --data-urlencode $'reply=a@example.org\r\nBcc: b@example.org')"
check 'refuses a picture that is too large' 413 "$(post -d text=x -d "@$work/picture-field")"
check 'refuses a request that is too large' 413 "$(post --data-binary "@$work/large")"
check 'refuses other methods' 405 "$(post -G)"
check 'refuses requests of web pages' 403 \
  "$(curl -s -o /dev/null -w '%{http_code}' -d text=x "$url")"
check 'mails nothing it refuses' no "$(mailed '')"

post -d text=x --data-urlencode $'title=a\r\nBcc: b@example.org' >/dev/null
check 'keeps a title in one header' no "$(if grep -q '^Bcc:' "$work/mail"; then echo yes; else echo no; fi)"

start 2
post -d text=x >/dev/null
post -d text=x >/dev/null
check 'refuses too many reports of one sender' 429 "$(post -d text=x)"
check 'stores no address of a sender' no \
  "$(if grep -rqF 127.0.0 "$work/state"; then echo yes; else echo no; fi)"

start 100 1
check 'tells when the mail cannot be sent' 502 "$(post -d text=x)"

[ "$failures" -eq 0 ] || { cat "$work/log"; exit 1; }
