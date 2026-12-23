#!/usr/bin/env bash
# Chooses the releases whose deb packages go into the APT repository of the website. GitHub Pages allows 1 GB for the
# whole site, so the packages share a budget: from the newest release on, as long as their sizes stay within it, three
# at most. The newest one is always taken, even if it is above the budget alone (check-site-size.sh decides then).
#
# Usage: packaging/apt-releases.sh < releases
#   releases: one line "<tag> <size of the deb package in bytes>" per release with a package, newest first
# Prints the chosen tags, one per line.
set -euo pipefail

budget=800000000 # leaves 200 MB of the 1 GB for the rest of the site
most=3
count=0
total=0
while read -r tag size; do
  [[ -n $tag ]] || continue
  if [[ ! $size =~ ^[0-9]+$ ]]; then
    echo "$0: no size in bytes for release $tag: '$size'" >&2
    exit 1
  fi
  total=$((total + size))
  if ((count > 0 && total > budget)); then
    break
  fi
  echo "$tag"
  count=$((count + 1))
  if ((count == most)); then
    break
  fi
done
