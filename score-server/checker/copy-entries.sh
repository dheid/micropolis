#!/usr/bin/env bash
# The weekly copy of the entries for the case that the Google project is lost: one encrypted file, which
# replaces the one before (../README.md, "The weekly copy").
#
#   copy-entries.sh <project> <file> <recipient>
#
# Needs gcloud, logged in as the owner of the project, gpg and tar. <recipient> is the fingerprint of the
# GPG key to encrypt for: the key is taken as given, so name your own.
set -euo pipefail
umask 077
# shellcheck source=common.sh
. "$(dirname "$0")/common.sh"

[ $# -eq 3 ] || die 'usage: copy-entries.sh <project> <file> <recipient>'
project=$1 file=$2 recipient=$3
tmp=$(mktemp -d)
new=$file.new
trap 'rm -rf "${tmp:?}"; rm -f "${new:?}"' EXIT

gcloud storage rsync "gs://$project-entries" "$tmp" --project="$project" ||
  die 'the entries cannot be fetched, the copy before stays'
compgen -G "$tmp/state-*.json" >/dev/null || die 'the bucket holds no state of the entries, the copy before stays'
tar -C "$tmp" -c . |
  gpg --batch --yes --trust-model always --encrypt --recipient "$recipient" --output "$new" ||
  die 'the copy cannot be encrypted, the copy before stays'
mv "$new" "$file"
say "$file: the copy of today, delete any other"
