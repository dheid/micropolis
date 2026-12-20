# shellcheck shell=bash
# Sourced by package.sh: the metadata of the Linux packages that jpackage has no option for,
# namely the long description, AppStream metadata, an icon for software centers and the
# relations of the deb package to other packages.

component=io.github.dheid.micropolis
metadata=build/linux-metadata   # files to add to the packages, as installed below /
resources=build/jpackage-resources
# The deb package has its own name, because Ubuntu's universe ships the C version of the game as
# "micropolis". The rpm package keeps the name jpackage derives from --name.
deb_package=micropolis-java
rpm_package=micropolis
# Our deb packages up to 2.5 were called "micropolis" too. Ubuntu's starts with 0.0, so only
# versions from 1 on are ours and are replaced, while Ubuntu's stays installable.
old_deb_package='micropolis (>= 1~)'
# The snap Micropolis of the Snap Store is another publisher's, so ours takes the name of the deb
# package.
snap_package=micropolis-java

# the paragraphs of description.txt as continuation lines of a Debian or RPM description
debian_description() {
  sed -e 's/^$/./' -e 's/^/ /' packaging/description.txt
}

# the day of the last commit; makepkg builds from a tarball without .git and sets SOURCE_DATE_EPOCH instead
release_date() {
  date -u -d "@${SOURCE_DATE_EPOCH:-$(git log -1 --format=%ct)}" +%F
}

# metainfo <package name> <version>: the AppStream metadata of a package, whose desktop entry
# jpackage names after the package
metainfo() {
  local paragraphs
  local file lang
  paragraphs="$(for file in packaging/description.txt packaging/description_*.txt; do
    lang=
    [[ $file == */description_* ]] && lang="${file#*description_}" && lang=" xml:lang=\"${lang%.txt}\""
    awk -v lang="$lang" 'BEGIN { RS = "" } { print "    <p" lang ">"; print; print "    </p>" }' "$file"
  done)"
  awk -v description="$paragraphs" -v package="$1" -v version="$2" -v date="$(release_date)" '
    $0 == "@DESCRIPTION@" { print description; next }
    { sub("@PACKAGE@", package); sub("@VERSION@", version); sub("@DATE@", date); print }
  ' "packaging/linux/$component.metainfo.xml"
}

# prepare_linux_metadata <version>: stages the files of the rpm package; complete_deb adapts them
prepare_linux_metadata() {
  local share="$metadata/usr/share"
  linux_version=$1
  rm -rf "$metadata" "$resources"
  mkdir -p "$share/metainfo" "$share/icons/hicolor/256x256/apps" "$resources"
  cp packaging/icons/micropolis.png "$share/icons/hicolor/256x256/apps/$component.png"
  metainfo "$rpm_package" "$linux_version" > "$share/metainfo/$component.metainfo.xml"
  cp packaging/linux/Micropolis.desktop "$resources/"
}

# Patches the spec template of the JDK in use instead of keeping a copy, which would go stale.
prepare_rpm_spec() {
  local jdk template=jdk/jpackage/internal/resources/template.spec
  jdk="$(dirname "$(dirname "$(readlink -f "$(command -v jpackage)")")")"
  "$jdk/bin/jimage" extract --dir build/jpackage-template \
    --include "regex:/jdk.jpackage/$template" "$jdk/lib/modules"
  awk -v staged="$PWD/$metadata/usr" -v description="$(cat packaging/description.txt)" '
    /^%description/ { in_description = 1 }
    in_description && $0 == "APPLICATION_DESCRIPTION" {
      print; print ""; print description; in_description = 0; patched++; next
    }
    index($0, "(cd %{buildroot} && find . -path ./lib/systemd") == 1 {
      print "cp -r \"" staged "\" %{buildroot}/"; patched++
    }
    { print }
    # the directories below /usr belong to the system, not to this package
    index($0, "%dir \"&\"") { print "sed -i -e \"\\|\\\"/usr|d\" %{package_filelist}"; patched++ }
    END { if (patched != 3) { print "Unknown jpackage spec template" > "/dev/stderr"; exit 1 } }
  ' "build/jpackage-template/jdk.jpackage/$template" > "$resources/micropolis.spec"
}

# create_menu_dirs <maintainer script>: xdg-desktop-menu, which jpackage calls, fails on a system
# without a desktop environment (server, container) because the menu directories do not exist, and
# that would leave the package half configured
create_menu_dirs() {
  awk '
    /xdg-desktop-menu (un)?install / {
      print "mkdir -p /usr/share/applications /usr/share/desktop-directories /etc/xdg/menus/applications-merged"
      patched++
    }
    { print }
    END { if (!patched) { print "Unknown jpackage maintainer script" > "/dev/stderr"; exit 1 } }
  ' "$1" > build/deb-script
  cp build/deb-script "$1" # keeps the permissions of the script
}

# complete_deb <package file>: adds what prepare_linux_metadata staged, the long description, the
# menu directories and the replacement of our earlier packages
complete_deb() {
  local root=build/deb-root
  rm -rf "$root"
  dpkg-deb -R "$1" "$root"
  cp -r "$metadata/usr" "$root/"
  metainfo "$deb_package" "$linux_version" > "$root/usr/share/metainfo/$component.metainfo.xml"
  awk -v description="$(debian_description)" -v old="$old_deb_package" '
    /^Description:/ { print "Conflicts: " old; print "Replaces: " old }
    { print }
    /^Description:/ { print description }
  ' "$root/DEBIAN/control" > build/deb-control
  cp build/deb-control "$root/DEBIAN/control"
  create_menu_dirs "$root/DEBIAN/postinst"
  create_menu_dirs "$root/DEBIAN/prerm"
  dpkg-deb --root-owner-group -b "$root" "$1" > /dev/null
  rm -rf "$root"
}

# prepare_snap: stages the app image with its desktop entry, AppStream metadata and icon in build/snap,
# which snap/snapcraft.yaml packs as it is
prepare_snap() {
  local root=build/snap
  local share="$root/usr/share"
  rm -rf "$root"
  mkdir -p "$share/applications"
  cp -r "$metadata/usr" "$root/"
  cp -r build/app-image-out/Micropolis "$root/"
  # The launcher expands ${...}. The home interface hides the hidden folders of the home folder, so the
  # settings, the autosaves and the native library that Skiko unpacks (Compose, otherwise to ~/.skiko) go to
  # the data of the snap, which snapd copies to each new revision. The same holds for the archive of loaded
  # classes, whose option from jvm-options.sh names the home folder; the JVM takes the last of the same option.
  printf '%s\n' "java-options=-Djava.util.prefs.userRoot=\${SNAP_USER_DATA}" \
    "java-options=-Dmicropolis.home=\${SNAP_USER_DATA}/.micropolis" \
    "java-options=-Dskiko.data.path=\${SNAP_USER_DATA}/.skiko" \
    "java-options=-XX:SharedArchiveFile=\${SNAP_USER_DATA}/.micropolis/micropolis.jsa" \
    >> "$root/Micropolis/lib/app/Micropolis.cfg"
  metainfo "$snap_package" "$linux_version" > "$share/metainfo/$component.metainfo.xml"
  desktop_entry "$1" "$snap_package" > "$share/applications/$snap_package-Micropolis.desktop"
}

# desktop_entry <comment> <launcher>: fills the placeholders of the jpackage template as jpackage does
# for the deb and rpm packages
desktop_entry() {
  awk -v name=Micropolis -v comment="$1" -v launcher="$2" -v icon="$component" '
    /^DESKTOP_MIMES$/ { next }
    {
      sub("APPLICATION_NAME", name); sub("APPLICATION_DESCRIPTION", comment)
      sub("APPLICATION_LAUNCHER", launcher); sub("APPLICATION_ICON", icon)
      sub("DEPLOY_BUNDLE_CATEGORY", "Game;"); print
    }
  ' packaging/linux/Micropolis.desktop
}
