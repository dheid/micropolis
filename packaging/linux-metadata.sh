# shellcheck shell=bash
# Sourced by package.sh: the metadata of the Linux packages that jpackage has no option for,
# namely the long description, AppStream metadata and an icon for software centers.

component=io.github.dheid.micropolis
metadata=target/linux-metadata   # files to add to the packages, as installed below /
resources=target/jpackage-resources

# the paragraphs of description.txt as continuation lines of a Debian or RPM description
debian_description() {
  sed -e 's/^$/./' -e 's/^/ /' packaging/description.txt
}

# prepare_linux_metadata <version>
prepare_linux_metadata() {
  local share="$metadata/usr/share" paragraphs
  rm -rf "$metadata" "$resources"
  mkdir -p "$share/metainfo" "$share/icons/hicolor/256x256/apps" "$resources"
  cp packaging/icons/micropolis.png "$share/icons/hicolor/256x256/apps/$component.png"
  paragraphs="$(awk 'BEGIN { RS = ""; } { print "    <p>"; print; print "    </p>" }' packaging/description.txt)"
  awk -v description="$paragraphs" -v version="$1" -v date="$(git log -1 --format=%cs)" '
    $0 == "@DESCRIPTION@" { print description; next }
    { sub("@VERSION@", version); sub("@DATE@", date); print }
  ' "packaging/linux/$component.metainfo.xml" > "$share/metainfo/$component.metainfo.xml"
  cp packaging/linux/Micropolis.desktop "$resources/"
}

# Patches the spec template of the JDK in use instead of keeping a copy, which would go stale.
prepare_rpm_spec() {
  local jdk template=jdk/jpackage/internal/resources/template.spec
  jdk="$(dirname "$(dirname "$(readlink -f "$(command -v jpackage)")")")"
  "$jdk/bin/jimage" extract --dir target/jpackage-template \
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
  ' "target/jpackage-template/jdk.jpackage/$template" > "$resources/micropolis.spec"
}

# complete_deb <package file>: adds what prepare_linux_metadata staged and the long description
complete_deb() {
  local root=target/deb-root
  rm -rf "$root"
  dpkg-deb -R "$1" "$root"
  cp -r "$metadata/usr" "$root/"
  awk -v description="$(debian_description)" '
    { print }
    /^Description:/ { print description }
  ' "$root/DEBIAN/control" > target/deb-control
  cp target/deb-control "$root/DEBIAN/control"
  dpkg-deb --root-owner-group -b "$root" "$1" > /dev/null
  rm -rf "$root"
}
