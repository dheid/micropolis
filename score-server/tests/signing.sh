# shellcheck shell=bash
# Signs and sends requests as the checker does (README.md). Sourced by ../test.sh.

# not %3N: some versions of date print that without its leading zeros
now() { date +%s%N | cut -c 1-13; }

signature() { # <key> <method> <script with query> <time> <body file>: prints the signature
  printf 'micropolis-scores-request\n%s\n%s\n%s\n%s\n' "$2" "$3" "$4" "$(sha256sum "$5" | cut -d ' ' -f 1)" |
    openssl dgst -sha256 -sign "$1" | openssl base64 -A
}

send() { # <method> <script with query> <time> <signature> <body file>: prints the status
  local data=()
  if [ -s "$5" ]; then data=(-H 'Content-Type: application/json' --data-binary "@$5"); fi
  curl -s -m 10 -o "$work/answer" -w '%{http_code}' -X "$1" -H "X-Scores-Time: $3" -H "X-Scores-Signature: $4" \
    "${data[@]}" "$url/$2"
}

signed() { # <method> <script with query> [<body file>]: a request of the checker, prints the status
  local time
  time=$(now)
  send "$1" "$2" "$time" "$(signature "$work/checker.key" "$1" "$2" "$time" "${3:-/dev/null}")" "${3:-/dev/null}"
}

# everything the server has written, but the count of the refused requests (limits.*)
snapshot() {
  {
    find "$app/state" "$app/public/lists" -type f ! -name 'limits.*' -printf '%p %s %T@\n' 2>/dev/null || true
    find "$app/state" "$app/public/lists" ! -type f ! -name 'limits.*' -printf '%p %y\n' 2>/dev/null || true
  } | sort
}
