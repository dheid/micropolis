# shellcheck shell=bash
# delete.php. Sourced by ../test.sh.

echo '# removing'
rm -rf "$state"
deletions=$state/deletions
wrong=$(printf 'b%.0s' {1..64})
other=$(printf 'c%.0s' {1..64})
unknown=99999999-9999-4999-8999-999999999999

remove() { # <body>: prints the status
  post delete.php -d "$1"
}

answer() { # <body>: status, headers without the date and body of the answer
  curl -s -i -H 'X-Micropolis-Score: 1' -d "$1" "$url/delete.php" | grep -vi '^date:' | tr -d '\r'
}

request() { # <id> <secret>: the file of a request for removal
  printf '%s/%s.%s.json' "$deletions" "$1" "$(printf '%s' "$2" | sha256sum | cut -d ' ' -f 1)"
}

exists() { if [ -f "$1" ]; then echo yes; else echo no; fi; }

submit "$(body)" >/dev/null
cp "$pending/$id.json" "$work/waiting.json"
for_wrong_key=$(answer "id=$id&secret=$wrong")
check 'leaves a waiting run for a wrong key' yes \
  "$(if cmp -s "$pending/$id.json" "$work/waiting.json"; then echo yes; else echo no; fi)"
check 'keeps the request for the checker' "{\"id\":\"$id\",\"secret\":\"$wrong\"}" "$(cat "$(request $id "$wrong")" 2>/dev/null)"
for_unknown_id=$(answer "id=$unknown&secret=$secret")
check 'keeps a request for an unknown id' yes "$(exists "$(request $unknown "$secret")")"
for_right_key=$(answer "id=$id&secret=$secret")
check 'deletes a waiting run at once for the right key' no "$(exists "$pending/$id.json")"
check 'keeps the request for the checker, which may have fetched the run before' yes "$(exists "$(request $id "$secret")")"
check 'answers without content' 'HTTP/1.1 204 No Content' "$(head -n 1 <<<"$for_right_key")"
check 'answers a wrong key like the right one' "$for_right_key" "$for_wrong_key"
check 'answers an unknown id like the right key' "$for_right_key" "$for_unknown_id"

remove "id=$id&secret=$other" >/dev/null
check 'lets no request replace another one' yes "$(exists "$(request $id "$wrong")")"
check 'keeps each request' 4 "$(find "$deletions" -type f 2>/dev/null | wc -l | tr -d ' ')"
remove "id=$id&secret=$other" >/dev/null
check 'keeps a repeated request once' 4 "$(find "$deletions" -type f 2>/dev/null | wc -l | tr -d ' ')"
check 'lets nobody else read a request' 600 "$(stat -c %a "$(request $id "$other")" 2>/dev/null)"
check 'lets nobody else into the folder' 700 "$(stat -c %a "$deletions" 2>/dev/null)"

before=$(files)
refused_removal() { # <what> <body>
  check "refuses $1" 400 "$(remove "$2")"
}
for bad in '%0A' '%00'; do
  refused_removal "a removal with $bad after the id" "id=$id$bad&secret=$secret"
  refused_removal "a removal with $bad after the secret" "id=$id&secret=$secret$bad"
done
for bad in '' '..%2F..%2Fx' '%2Fetc%2Fpasswd' 'php%3A%2F%2Finput' "..%2Fpending%2F$id"; do
  refused_removal "the id '$bad'" "id=$bad&secret=$secret"
  refused_removal "the secret '$bad'" "id=$id&secret=$bad"
done
refused_removal 'the id as a list' "id%5B%5D=$id&secret=$secret"
refused_removal 'the secret as a list' "id=$id&secret%5B%5D=$secret"
refused_removal 'a removal without an id' "secret=$secret"
refused_removal 'a removal without a secret' "id=$id"
refused_removal 'the id twice' "id=$id&secret=$secret&id=$id"
refused_removal 'an unknown field in a removal' "id=$id&secret=$secret&key=$key"
echo secret >"$work/upload"
check 'refuses a file for a removal' 400 "$(post delete.php -F "secret=@$work/upload")"
check 'refuses another content type for a removal' 400 \
  "$(post delete.php -H 'Content-Type: text/plain' -d "id=$id&secret=$secret")"
check 'refuses a removal that is too large' 413 "$(remove "id=$id&secret=$(head -c 3000 "$work/mebibyte")")"
check 'refuses to remove by reading' 405 "$(post delete.php -G)"
check 'refuses removals of web pages' 403 \
  "$(curl -s -o /dev/null -w '%{http_code}' -d "id=$id&secret=$secret" "$url/delete.php")"
check 'writes nothing for a removal it refuses' "$before" "$(files)"

: >"$work/errors.log"
chmod 500 "$deletions" 2>/dev/null || true
check 'says that it cannot keep a request' 503 "$(remove "id=$unknown&secret=$wrong")"
chmod 700 "$deletions" 2>/dev/null || true
check 'logs no address and nothing of a removal' no \
  "$(grep -qE "127\.0\.0|$unknown|$wrong" "$work/errors.log" && echo yes || echo no)"
check 'stores no address of a sender of a removal' no \
  "$(grep -rqF 127.0.0 "$state" 2>/dev/null && echo yes || echo no)"
