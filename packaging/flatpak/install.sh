#!/usr/bin/env bash
# Run by io.github.dheid.micropolis.yml in the unpacked source archive of the release, next to its
# micropolis.jar: installs the game, its launcher and its metadata into /app.
set -euo pipefail

# shellcheck source=../linux-metadata.sh
source packaging/linux-metadata.sh
# shellcheck source=../jvm-options.sh
source packaging/jvm-options.sh

launcher=micropolis-java
jar=/app/share/micropolis-java/micropolis.jar
share=/app/share
# the version of the JAR, so that an update of the manifest changes nothing but the URLs and checksums
version="$(unzip -p micropolis.jar META-INF/MANIFEST.MF | tr -d '\r' | sed -n 's/^Implementation-Version: //p')"
# the date of the release: the archive holds no .git, but its files have the time of the tagged commit
SOURCE_DATE_EPOCH="$(stat -c %Y packaging/linux-metadata.sh)"

install -Dm644 micropolis.jar "$jar"

# The options of the other packages; the launcher expands $HOME and $XDG_CACHE_HOME. --persist keeps
# ~/.micropolis, where the archive of loaded classes lands. Skiko would unpack its native library to ~/.skiko,
# which the sandbox drops at exit, so it goes to the cache folder of the app.
# shellcheck disable=SC2016 # the launcher expands the variable, not this script
options="$(jvm_options '$HOME/.micropolis/micropolis.jsa' \
  | sed 's/^\(-XX:SharedArchiveFile=\)\(.*\)$/\1"\2"/' | tr '\n' ' ')"
install -Dm755 /dev/stdin "/app/bin/$launcher" <<END
#!/bin/sh
exec /app/jre/bin/java $options-Dskiko.data.path="\$XDG_CACHE_HOME/skiko" -jar $jar "\$@"
END

install -d "$share/applications" "$share/metainfo"
# Flathub wants the desktop entry, the icons and the metadata named after the id of the app
desktop_entry 'Open source city simulation' "$launcher" > "$share/applications/$component.desktop"
metainfo "$launcher" "$version" \
  | sed "s|>$launcher-Micropolis.desktop<|>$component.desktop<|" > "$share/metainfo/$component.metainfo.xml"
install -Dm644 packaging/icons/micropolis.png "$share/icons/hicolor/256x256/apps/$component.png"
install -Dm644 packaging/icons/micropolis.svg "$share/icons/hicolor/scalable/apps/$component.svg"
install -Dm644 LICENSE "$share/licenses/$component/LICENSE"
