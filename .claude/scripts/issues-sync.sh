#!/usr/bin/env bash
# Edit the open issues of a milestone as local files, and send back only the ones that changed.
#   issues-sync.sh pull <milestone-number> <dir>   writes <dir>/<issue>.md (body) and <dir>/<issue>.orig
#   issues-sync.sh check <dir>                     reports classes, files and keys in the bodies that the code lacks
#   issues-sync.sh push <dir>                      runs `gh issue edit --body-file` for every body that differs from .orig
set -euo pipefail
repo=dheid/micropolis
usage() { sed -n '2,5p' "$0" | sed 's/^# \{0,1\}//'; exit 2; }
[ $# -ge 2 ] || usage
command=$1
case $command in
  pull)
    [ $# -eq 3 ] || usage
    dir=$3
    mkdir -p "$dir"
    title=$(gh api "repos/$repo/milestones/$2" --jq .title)
    gh issue list -R "$repo" --milestone "$title" --state open --limit 200 --json number,title,body \
      --jq '.[] | [.number, .title] | @tsv' >"$dir/index.tsv"
    while IFS=$'\t' read -r number _; do
      gh issue view "$number" -R "$repo" --json body --jq .body >"$dir/$number.md"
      cp "$dir/$number.md" "$dir/$number.orig"
    done <"$dir/index.tsv"
    echo "$(wc -l <"$dir/index.tsv") issues in $dir (index.tsv)"
    ;;
  check)
    dir=$2
    tick=$(printf "\\140")
    for body in "$dir"/*.md; do
      number=$(basename "$body" .md)
      # `Name.kt`, `Name.java`, `path/to/file.ext`, `docs/X.md`, `some.bundle.key`
      { grep -oE "${tick}[A-Za-z0-9_./-]+\.(kt|java|md|properties|sh|yml|kts)${tick}" "$body" || true; } | tr -d "${tick}" | sort -u |
        while read -r file; do
          [ -n "$(fd -HI --glob "$(basename "$file")" -E .claude/worktrees -E build -E node_modules . 2>/dev/null | head -1)" ] ||
            echo "#$number: file not found: $file"
        done
      { grep -oE "${tick}[A-Z][A-Za-z0-9]+${tick}" "$body" || true; } | tr -d "${tick}" | sort -u |
        while read -r symbol; do
          rg -q --no-messages -g '*.java' -g '*.kt' -g '!.claude/**' "\\b$symbol\\b" . ||
            echo "#$number: symbol not found: $symbol"
        done
    done
    ;;
  push)
    dir=$2
    for body in "$dir"/*.md; do
      number=$(basename "$body" .md)
      if ! cmp -s "$body" "$dir/$number.orig"; then
        gh issue edit "$number" -R "$repo" --body-file "$body" >/dev/null
        cp "$body" "$dir/$number.orig"
        echo "updated #$number"
      fi
    done
    ;;
  *) usage ;;
esac
