#!/usr/bin/env bash
# Prints the size of the finished website and fails if it is above the 1 GB that GitHub Pages allows for a site.
#
# Usage: packaging/check-site-size.sh <site directory>
set -euo pipefail

if [[ $# -ne 1 || ! -d $1 ]]; then
  echo "Usage: $0 <site directory>" >&2
  exit 1
fi
limit=1000000000
size="$(find "$1" -type f -printf '%s\n' | awk '{ total += $1 } END { printf "%.0f", total }')"
echo "Size of the site: $size bytes (limit of GitHub Pages: $limit bytes)"
if ((size > limit)); then
  echo "::error::The site has $size bytes, more than the $limit bytes that GitHub Pages allows"
  exit 1
fi
