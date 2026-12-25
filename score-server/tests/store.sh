# shellcheck shell=bash
# store.php. Sourced by ../test.sh.

echo '# storing lists'
rm -rf "$state" "$app/public/lists"
lists=$app/public/lists
outside=$work/outside

listed() { # <path> <text>: a file of a change
  jq -cn --arg path "$1" --arg text "$2" '{path: $path, text: $text}'
}

changes() { # <files> <remove> [<done runs> [<done removals>]]: a change
  jq -cn --argjson files "$1" --argjson remove "$2" --argjson runs "${3:-[]}" --argjson removals "${4:-[]}" \
    '{files: $files, remove: $remove, done: {runs: $runs, removals: $removals}}'
}

store() { # <change>: prints the status
  printf '%s' "$1" >"$work/change.json"
  signed POST store.php "$work/change.json"
}

content() { cat "$lists/$1" 2>/dev/null || echo missing; }

old='{"content":"old"}'
text='{"content":"{\"name\":\"Gr\u00fcn \\n\"}","signature":"QUJD"}
'
check 'stores lists' 204 "$(store "$(changes "[$(listed a/b/summary.json "$text"),$(listed a/c/page-1.json "$old")]" '[]')")"
printf '%s' "$text" >"$work/expected"
check 'stores a text as it is' yes "$(if cmp -s "$work/expected" "$lists/a/b/summary.json"; then echo yes; else echo no; fi)"
check 'lets the web server read a list' '644 755 755 755' \
  "$(stat -c %a "$lists/a/b/summary.json" "$lists" "$lists/a" "$lists/a/b" 2>/dev/null | xargs)"
check 'replaces a list' 204 "$(store "$(changes "[$(listed a/b/summary.json "$old")]" '[]')")"
check 'keeps the new text' "$old" "$(content a/b/summary.json)"
check 'takes a path of eight names, the longest each' 204 \
  "$(store "$(changes "[$(listed "d/d/d/d/d/d/d/$(printf 'a%.0s' {1..48}).json" 1)]" '[]')")"
check 'takes the sign of life beside the boards' 204 "$(store "$(changes "[$(listed alive.json "$old")]" '[]')")"
check 'which the web server can read' "$old 644" "$(content alive.json) $(stat -c %a "$lists/alive.json" 2>/dev/null)"
check 'leaves no temporary file' '' "$(find "$lists" -name '.*' 2>/dev/null)"

check 'removes lists' 204 "$(store "$(changes '[]' '["a/b/summary.json","a/never/there.json"]')")"
check 'keeps the others' "$old" "$(content a/c/page-1.json)"
check 'removes the folders that are empty now' 'no yes' \
  "$(for folder in a/b a; do if [ -e "$lists/$folder" ]; then echo yes; else echo no; fi; done | xargs)"
store "$(changes '[]' '["a/c/page-1.json"]')" >/dev/null
check 'keeps lists/ itself' yes "$(if [ -d "$lists" ]; then echo yes; else echo no; fi)"

# every refusal is of the whole request: the good file comes first
store "$(changes "[$(listed a/b.json "$old")]" '[]')" >/dev/null
before=$(find "$app/public" -printf '%p %y %s %T@\n' | sort)
fine=$(listed new/good.json 1)
refused_change() { # <what> <change>
  check "refuses $1" 400 "$(store "$2")"
}
for path in '"../x/y.json"' '"a/../y.json"' '"a/.."' '"/a/y.json"' '"A/y.json"' '"a/Y.json"' '"a/y.php"' \
  '"a/.htaccess"' '"a/.json"' '"a/y.json\n"' '"a/y.json\u0000"' '"a/y.JSON"' '"a//y.json"' '"./a/y.json"' \
  '"a_b/y.json"' '"a\\y.json"' '"a/y.php.json"' '"y.json"' '"alive.json\n"' '"Alive.json"' '"/alive.json"' '"./alive.json"' '"a/a/a/a/a/a/a/a/y.json"' \
  "\"a/$(printf 'a%.0s' {1..49}).json\"" '""' '7' 'null' '["a/y.json"]'; do
  refused_change "to store the path $path" "$(changes "[$fine,{\"path\":$path,\"text\":\"1\"}]" '["a/b.json"]')"
  refused_change "to remove the path $path" "$(changes "[$fine]" "[\"a/b.json\",$path]")"
done
for bad in 7 'null' '""' '"{"' '"1 2"' '"\ud800"' '{}' "\"$(head -c 1000001 /dev/zero | tr '\0' 1)\""; do
  change=$(changes "[$fine,$(listed a/y.json MARK)]" '[]')
  refused_change "a text ${bad:0:20}" "${change/'"MARK"'/$bad}"
done
refused_change 'the same path twice' "$(changes "[$fine,$fine]" '[]')"
refused_change 'the same path twice to remove' "$(changes "[$fine]" '["a/b.json","a/b.json"]')"
refused_change 'a path to store and to remove' "$(changes "[$fine]" '["new/good.json"]')"
whole=$(changes "[$fine]" '["a/b.json"]')
for broken in 'del(.files)' 'del(.remove)' 'del(.done)' 'del(.done.runs)' 'del(.done.removals)' '.more = []' \
  '.done.more = []' '.files = {}' '.files = null' '.remove = "a/b.json"' '.done = []' '.done.runs = {}' \
  '.files[0].more = 1' 'del(.files[0].text)' '.files[0] = "x"' '.done.runs = ["x"]' \
  ".done.runs = [{id: \"$id\"}]" ".done.runs = [{id: \"../$id\", hash: \"$key\"}]" \
  ".done.runs = [{id: \"$id\", hash: \"x\"}]" ".done.removals = [{id: \"$id\", secret: \"$key\"}]" \
  ".done.removals = [{id: \"$id\", hash: \"$key\", more: 1}]" ".done.removals = [{id: 7, hash: \"$key\"}]"; do
  refused_change "a change with $broken" "$(jq -c "$broken" <<<"$whole")"
done
refused_change 'what is no JSON' "${whole%?}"
refused_change 'a list instead of a change' "[$whole]"
refused_change 'a change that is not UTF-8' "$(printf '%s' "$whole" | sed 's/"1"/"\xff"/')"
check 'writes nothing of a refused change' "$before" "$(find "$app/public" -printf '%p %y %s %T@\n' | sort)"

mkdir -p "$outside"
echo '"outside"' >"$outside/x.json"
ln -s "$outside" "$lists/link"
ln -s "$outside/x.json" "$lists/a/link.json"
# also a link that stays in the folder of the server, and one that leads nowhere
echo '"own"' >"$app/public/own.json"
ln -s .. "$lists/up"
ln -s "$work/nowhere" "$lists/nowhere"
for path in link/x.json a/link.json up/own.json nowhere/x.json; do
  check "does not store through the link $path" 503 "$(store "$(changes "[$fine,$(listed "$path" 1)]" '[]')")"
  check "does not remove through the link $path" 503 "$(store "$(changes "[$fine]" "[\"$path\"]")")"
done
check 'leaves what a link leads to' '"outside"' "$(cat "$outside/x.json" 2>/dev/null)"
check 'leaves what a link within the server leads to' '"own"' "$(cat "$app/public/own.json" 2>/dev/null)"
check 'writes nothing before it sees a link' missing "$(content new/good.json)"
rm -f "$lists/link" "$lists/a/link.json" "$lists/up" "$lists/nowhere" "$app/public/own.json"
mv "$lists" "$work/lists"
ln -s "$outside" "$lists"
check 'does not follow lists/ as a link' 503 "$(store "$(changes "[$fine]" '[]')")"
check 'writes nothing through it' 'x.json' "$(ls -A "$outside")"
rm -f "$lists" && mv "$work/lists" "$lists"

echo '# finishing'
submit "$(body)" >/dev/null
post delete.php -d "id=$id&secret=$wrong" >/dev/null
post delete.php -d "id=$id&secret=$other" >/dev/null
signed GET "run.php?id=$id" >/dev/null
fetched=$(jq -cn --arg id "$id" --arg hash "$(sha256sum "$work/answer" | cut -d ' ' -f 1)" '{id: $id, hash: $hash}')
removal() { # <secret>: what names its request as finished
  jq -cn --arg id "$id" --arg hash "$(printf '%s' "$1" | sha256sum | cut -d ' ' -f 1)" '{id: $id, hash: $hash}'
}

# a change that ends halfway: the second list cannot be written
store "$(changes "[$(listed a/c.json "$old"),$(listed e/f.json "$old")]" '[]')" >/dev/null
chmod 500 "$lists/e"
check 'says that it cannot store a list' 503 \
  "$(store "$(changes "[$(listed a/c.json 2),$(listed e/f.json 2)]" '["a/b.json"]' "[$fetched]" "[$(removal "$wrong")]")")"
chmod 700 "$lists/e"
check 'has stored the lists before it' 2 "$(content a/c.json)"
check 'leaves the old list readable' "$old" "$(content e/f.json)"
check 'removes nothing then' "$old" "$(content a/b.json)"
check 'finishes nothing then' 'yes yes' "$(exists "$pending/$id.json") $(exists "$(request "$id" "$wrong")")"
check 'leaves no temporary file behind' '' "$(find "$lists" -name '.*')"

check 'finishes a request for removal' 204 "$(store "$(changes '[]' '[]' '[]' "[$(removal "$wrong")]")")"
check 'deletes just the named request' 'no yes' \
  "$(exists "$(request "$id" "$wrong")") $(exists "$(request "$id" "$other")")"

# fetched, removed by its player and sent again, maybe with another result
post delete.php -d "id=$id&secret=$secret" >/dev/null
submit "$(body value 9999)" >/dev/null
check 'finishes a run that was sent again' 204 "$(store "$(changes '[]' '[]' "[$fetched]")")"
check 'keeps a run that is not the fetched one' 9999 "$(stored value)"
check 'keeps the request that came after the work was fetched' yes "$(exists "$(request "$id" "$secret")")"
signed GET "run.php?id=$id" >/dev/null
fetched=$(jq -c --arg hash "$(sha256sum "$work/answer" | cut -d ' ' -f 1)" '.hash = $hash' <<<"$fetched")
store "$(changes '[]' '[]' "[$fetched]")" >/dev/null
check 'finishes the fetched run' no "$(exists "$pending/$id.json")"
check 'takes a run and a request that are gone already' 204 \
  "$(store "$(changes '[]' '[]' "[$fetched,$fetched]" "[$(removal "$wrong")]")")"
check 'keeps only runs, requests, the last time and the counts in state/' \
  'deletions last-request limits.json limits.lock pending request.lock state.lock' \
  "$(find "$state" -mindepth 1 -maxdepth 1 -printf '%f\n' | sort | xargs)"
