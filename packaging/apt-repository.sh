#!/usr/bin/env bash
# Builds a signed APT repository (suite "stable", component "main") from deb packages with
# apt-ftparchive, together with the public key and the sources entry that players install.
#
# Usage: packaging/apt-repository.sh <output directory> <repository URL> <GnuPG key> <deb>...
#   GnuPG key: the signing key in the default keyring, as fingerprint, ID or user ID
# Requires apt-utils (apt-ftparchive) and gpg.
set -euo pipefail

if [[ $# -lt 4 ]]; then
  echo "Usage: $0 <output directory> <repository URL> <GnuPG key> <deb>..." >&2
  exit 1
fi
out=$1 url=$2 key=$3
shift 3
suite=stable
component=main
architecture=amd64
binaries="dists/$suite/$component/binary-$architecture"

rm -rf "$out"
mkdir -p "$out/pool/$component" "$out/$binaries"
cp -- "$@" "$out/pool/$component/"
cd "$out"

apt-ftparchive packages "pool/$component" > "$binaries/Packages"
gzip -9 --keep --no-name "$binaries/Packages"
apt-ftparchive \
  -o APT::FTPArchive::Release::Origin=Micropolis \
  -o APT::FTPArchive::Release::Label=Micropolis \
  -o APT::FTPArchive::Release::Suite="$suite" \
  -o APT::FTPArchive::Release::Codename="$suite" \
  -o APT::FTPArchive::Release::Architectures="$architecture" \
  -o APT::FTPArchive::Release::Components="$component" \
  release "dists/$suite" > Release.tmp # outside the directory, so its own hash is not in it
mv Release.tmp "dists/$suite/Release"
gpg --batch --yes --local-user "$key" --clearsign --output "dists/$suite/InRelease" "dists/$suite/Release"
gpg --batch --yes --local-user "$key" --armor --detach-sign --output "dists/$suite/Release.gpg" \
  "dists/$suite/Release"
gpg --batch --armor --export "$key" > micropolis.asc

# the place of the key in Signed-By is the one the setup commands in README.md download it to
cat > micropolis.sources <<SOURCES
Types: deb
URIs: $url
Suites: $suite
Components: $component
Architectures: $architecture
Signed-By: /etc/apt/keyrings/micropolis.asc
SOURCES
echo "OK: APT repository in $out with $# package(s)"
