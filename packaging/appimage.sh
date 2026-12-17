# shellcheck shell=bash
# Sourced by package.sh: packs the app image and its Linux metadata as an AppImage, which starts on
# any distribution without installation and which AppImageUpdate updates from the release files.

# shellcheck source=linux-metadata.sh
source packaging/linux-metadata.sh

# appimagetool would download the newest runtime on its own, so both are pinned by version and checksum
appimagetool_url=https://github.com/AppImage/appimagetool/releases/download/1.9.1/appimagetool-x86_64.AppImage
appimagetool_sha256=ed4ce84f0d9caff66f50bcca6ff6f35aae54ce8135408b3fa33abfc3cb384eb0
runtime_url=https://github.com/AppImage/type2-runtime/releases/download/20251108/runtime-x86_64
runtime_sha256=2fca8b443c92510f1483a883f60061ad09b46b978b2631c807cd873a47ec260d
# where AppImageUpdate and the catalog tools look for a newer release
update_information='gh-releases-zsync|dheid|micropolis|latest|Micropolis-*-x86_64.AppImage.zsync'

# download <url> <sha256> <file>: downloads the file unless it is there and fails on another content
download() {
  [[ -f "$3" ]] || curl --fail --silent --show-error --location --retry 3 --output "$3" "$1"
  echo "$2  $3" | sha256sum --check --quiet - || { rm -f "$3"; return 1; }
}

# build_appimage <version> <description>: writes the AppImage and its .zsync file to build/dist
build_appimage() {
  local tools=build/appimage-tools root=build/AppDir
  local share="$root/usr/share" image="Micropolis-$1-x86_64.AppImage"
  command -v zsyncmake > /dev/null || { echo "zsyncmake is missing (package zsync)" >&2; return 1; }
  mkdir -p "$tools"
  download "$appimagetool_url" "$appimagetool_sha256" "$tools/appimagetool"
  download "$runtime_url" "$runtime_sha256" "$tools/runtime"
  chmod +x "$tools/appimagetool"

  rm -rf "$root"
  mkdir -p "$share/applications" "$root/usr/bin" "$root/usr/lib"
  cp -r "$metadata/usr/share/." "$share/"
  cp -r build/app-image-out/Micropolis "$root/usr/lib/"
  ln -s ../lib/Micropolis/bin/Micropolis "$root/usr/bin/Micropolis"
  ln -s usr/bin/Micropolis "$root/AppRun"
  # AppImage tools expect the desktop entry and the metadata to be named after the AppStream id
  rm "$share/metainfo/$component.metainfo.xml"
  desktop_entry "$2" Micropolis > "$share/applications/$component.desktop"
  metainfo "$deb_package" "$linux_version" \
    | sed "s|>$deb_package-Micropolis.desktop<|>$component.desktop<|" > "$share/metainfo/$component.appdata.xml"
  cp "$share/applications/$component.desktop" "$root/"
  cp "$share/icons/hicolor/256x256/apps/$component.png" "$root/"
  ln -s "$component.png" "$root/.DirIcon"

  # zsyncmake writes into the working directory, so appimagetool runs where the files belong
  (cd build/dist && ARCH=x86_64 VERSION="$1" APPIMAGE_EXTRACT_AND_RUN=1 "../../$tools/appimagetool" \
    --runtime-file "../../$tools/runtime" --updateinformation "$update_information" "../../$root" "$image")
}
