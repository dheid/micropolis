#!/usr/bin/env bash
# Installs the freshly built installer of this platform and checks that the installed game
# starts and keeps running, so a broken bundled runtime or a missing module is caught before a
# release. JAVA_HOME is unset so a system Java cannot mask a broken bundled runtime.
#
# On macOS, it also checks the portable archive: its programs are executable and its signature is intact.
#
# On Linux, it installs the deb package from an APT repository built from it, after an earlier
# version of the package under its old name, and starts the AppImage if there is one.
#
# Usage: packaging/smoke-test.sh   (after packaging/package.sh; reads build/dist)
#        packaging/smoke-test.sh <file.snap>   (Linux: checks the snap instead)
#        packaging/smoke-test.sh --staged-snap   (Linux: starts build/snap of `package.sh snap` in a private /tmp)
# Linux needs xvfb and xdotool (the script re-executes itself under xvfb-run, without access control on the
# display, because the snap has its own /tmp and cannot read the authority file xvfb-run writes there).
set -euo pipefail

cd "$(dirname "$0")/.."
dist=build/dist
package=micropolis-java # the deb package (packaging/linux-metadata.sh)
game_pid="" # the process check_running started, for the thread dump of a game without window
run_seconds=10 # a crash on startup (missing module, bad runtime) happens within this time
# The first run of an installed game writes its class archive when it ends (packaging/jvm-options.sh), about 60 MB.
# That took 1.7 s on a fast computer and 2.7 to 3.8 s on a slowed one; a wait of 2 s failed the release 3.9.0
end_seconds=20

# Stops the game. On Windows, killing the bash job does not end the real Micropolis.exe process.
stop_game() {
  kill "$1" 2>/dev/null || true
  case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) taskkill //F //T //IM "$(basename "$2")" > /dev/null 2>&1 || true ;;
  esac
}

# Starts the launcher in the background, waits, and fails if it died early. With a Skiko data folder
# (Linux), it also opens the About dialog, which draws its title with Compose, and fails unless Skiko
# unpacked its native library into that folder, the only place the package may write it.
check_running() {
  local launcher=$1 skiko_data=${2:-}
  [[ -x "$launcher" || -f "$launcher" ]] || { echo "Launcher not found: $launcher" >&2; exit 1; }
  # The output goes to a file: an orphaned game process that still holds the step's stdout pipe
  # would keep the CI step (and the job) hanging after the script has finished.
  [[ -z "$skiko_data" ]] || rm -rf "$skiko_data"
  env -u JAVA_HOME "$launcher" > build/smoke-test-app.log 2>&1 &
  local pid=$!
  game_pid=$pid
  sleep "$run_seconds"
  if ! kill -0 "$pid" 2>/dev/null; then
    echo "Micropolis exited within ${run_seconds}s of starting" >&2
    cat build/smoke-test-app.log >&2 || true
    wait "$pid" || true
    exit 1
  fi
  [[ -z "$skiko_data" ]] || check_compose_title "$skiko_data"
  stop_game "$pid" "$launcher"
  echo "OK: $launcher kept running for ${run_seconds}s"
}

# find_window <window name pattern>: prints the first visible window of the game whose name matches. It lists the
# windows by their class and reads each name, because `xdotool search --name` found none of the snap's windows,
# although `xdotool getwindowname` reads their names
find_window() {
  local id
  while read -r id; do
    if xdotool getwindowname "$id" 2> /dev/null | grep -q -E "$1"; then
      echo "$id"
      return
    fi
  done < <(xdotool search --onlyvisible --class micropolisj 2> /dev/null || true)
}

# click_window <window name pattern>: waits up to 30 s for the window, then gives it the focus, which X has
# not without a window manager (Xvfb), by clicking into it; fails with a list of the windows if there is none
click_window() {
  local window=""
  for _ in $(seq 1 30); do
    window="$(find_window "$1")"
    [[ -z "$window" ]] || break
    sleep 1
  done
  if [[ -z "$window" ]]; then
    echo "No window named $1 appeared within 30s; the visible windows are:" >&2
    xdotool search --onlyvisible --class micropolisj 2> /dev/null | xargs -r -n1 xdotool getwindowname >&2 || true
    echo "DISPLAY=$DISPLAY XAUTHORITY=${XAUTHORITY:-}; the game processes:" >&2
    pgrep -af "Micropolis" >&2 || true
    # The log first: an UnsatisfiedLinkError or another startup error is at its top, before the thread dump
    echo "Log of the game (first 40 lines):" >&2
    head -n 40 build/smoke-test-app.log >&2 || true
    echo "Event dispatch and main thread of the game (pid $game_pid):" >&2
    sudo kill -QUIT "$game_pid" 2> /dev/null || true
    sleep 3
    sed -n -e '/^"AWT-EventQueue-0"/,/^$/p' -e '/^"main"/,/^$/p' build/smoke-test-app.log >&2 || true
    sudo journalctl --no-pager --since "-2min" 2> /dev/null | grep "apparmor=\"DENIED\".*profile=\"snap\." | sort -u | head -20 >&2 || true
    exit 1
  fi
  xdotool mousemove --window "$window" 300 200 click 1
  sleep 1
}

# check_compose_title <Skiko data folder>: closes the welcome dialog, opens Help > About with its mnemonics
# and fails if Skiko did not unpack its library into the folder or the game reported an error while it
# drew the Compose title
check_compose_title() {
  click_window "^Welcome to Micropolis$"
  xdotool key Return
  sleep 1
  click_window "^MicropolisJ$"
  xdotool key alt+h
  sleep 1
  xdotool key a
  sleep 5
  if ! find "$1" -name "libskiko-*" 2>/dev/null | grep -q .; then
    echo "Skiko did not unpack its library into $1; the About dialog did not draw its Compose title" >&2
    sudo journalctl --no-pager --since "-2min" 2> /dev/null | grep "apparmor=\"DENIED\".*profile=\"snap\." | sort -u | head -20 >&2 || true
    cat build/smoke-test-app.log >&2 || true
    exit 1
  fi
  if grep -E "UnsatisfiedLinkError|Exception|Error:" build/smoke-test-app.log; then
    echo "The game reported an error while it drew the Compose title" >&2
    exit 1
  fi
  echo "OK: the About dialog drew its Compose title, Skiko wrote only to $1"
}

# check_portable_app <archive>: unpacks the portable archive of macOS and fails if the launcher or the program with
# which Java starts others is not executable, or if packing broke the signature, because macOS starts neither
check_portable_app() {
  local unpacked program
  unpacked="$(mktemp -d)"
  unzip -q "$1" -d "$unpacked"
  for program in MacOS/Micropolis runtime/Contents/Home/lib/jspawnhelper; do
    [[ -x "$unpacked/Micropolis.app/Contents/$program" ]] \
      || { echo "Not executable after unpacking $1: Micropolis.app/Contents/$program" >&2; exit 1; }
  done
  codesign --verify --strict "$unpacked/Micropolis.app"
  rm -rf "$unpacked"
  echo "OK: the programs in $1 are executable and its signature is intact"
}

# Fails if a process started from the installation directory is still alive after the game was
# stopped, because nothing may keep running after the player quits (docs/STORE_QUALITY.md). It waits
# for the end up to end_seconds.
check_nothing_left_running() {
  local pattern=$1 end=$((SECONDS + end_seconds))
  while pgrep -f "$pattern" > /dev/null && ((SECONDS < end)); do
    sleep 0.2
  done
  if pgrep -f "$pattern" > /dev/null; then
    echo "A process of $pattern is still running ${end_seconds}s after the game was stopped:" >&2
    pgrep -af "$pattern" >&2
    exit 1
  fi
  echo "OK: no process of $pattern left"
}

# Fails if the installed Linux package registers an auto-start entry (XDG autostart, systemd unit
# or cron job), because the game must only start when the player starts it.
check_no_autostart() {
  local files
  files="$(dpkg -L "$package")"
  if grep -E '/autostart/|/systemd/|/cron\.' <<< "$files"; then
    echo "The package registers an auto-start entry" >&2
    exit 1
  fi
  echo "OK: the package registers no auto-start entry"
}

# The denials the game's profile may show without harm. Each one is a probe of the JVM or the JDK that falls back
# when it is denied; none is an access the game needs, so none justifies another plug (docs/STORE_QUALITY.md). A denied
# socket is no such probe: the JDK creates one at each start without connecting, so its denial shows that the plug
# network is missing, without contacting a server.
JVM_PROBES=(
  'name="/sys/fs/cgroup/cgroup.controllers"'                     # the JVM asks the container support for its limits
  'name="/sys/kernel/mm/hugepages/"'                             # the JVM looks for huge page sizes
  'name="/sys/kernel/mm/transparent_hugepage/shmem_enabled"'     # the same, for shared memory
  'name="/proc/[0-9]+/coredump_filter"'                          # the JVM widens the core dump of its own process
  'name="/proc/[0-9]+/net/if_inet6"'                             # the JDK looks for IPv6 addresses and otherwise uses IPv4
)

# check_no_apparmor_denial <snap> <time>: fails if AppArmor denied the profile of the snap something besides
# JVM_PROBES since the time, as it does when the game writes to a folder the home interface hides
# (docs/STORE_QUALITY.md). Other profiles (the `who` of the CI runner, for example) are not the game's business.
check_no_apparmor_denial() {
  local denials probes
  probes="$(printf '%s|' "${JVM_PROBES[@]}")"
  denials="$(sudo journalctl --no-pager --since "$2" 2> /dev/null \
    | grep "apparmor=\"DENIED\".*profile=\"snap\.$1\.[^\"]*\"" | grep -v -E "${probes%|}" \
    | sed -E 's/^.*apparmor="DENIED" //; s/ (pid|fsuid|ouid|class|info|error)=("[^"]*"|[^ ]*)//g' | sort -u || true)"
  if [[ -n "$denials" ]]; then
    echo "AppArmor denied the snap $1 something:" >&2
    echo "$denials" >&2
    exit 1
  fi
  echo "OK: no AppArmor denial for $1"
}

# Removes the package and fails if its files stay behind.
check_uninstall_removes_everything() {
  local files
  files="$(dpkg -L "$package" | grep -E '^/(opt|usr)/' | grep -v '/$' || true)"
  sudo apt-get remove -y -qq "$package"
  local left=0 file
  while IFS= read -r file; do
    # directories such as /usr/share/icons/hicolor belong to other packages and stay behind
    if [[ -e "$file" && ! -d "$file" ]]; then
      echo "Left behind after uninstalling: $file" >&2
      left=1
    fi
  done <<< "$files"
  [[ $left -eq 0 && ! -e "/opt/$package" ]] || exit 1
  echo "OK: uninstalling removed all files of the package"
}

# install_placeholder <version>: installs an empty package called micropolis, as our deb packages
# up to 2.5 (versions from 1 on) and Ubuntu's C version of the game (0.0.x) are called
install_placeholder() {
  local root=build/placeholder
  rm -rf "$root"
  mkdir -p "$root/DEBIAN"
  printf '%s\n' 'Package: micropolis' "Version: $1" 'Architecture: all' \
    'Maintainer: Smoke test <smoke-test@localhost>' 'Description: placeholder of the smoke test' \
    > "$root/DEBIAN/control"
  dpkg-deb --root-owner-group -b "$root" build/placeholder.deb > /dev/null
  sudo dpkg -i build/placeholder.deb > /dev/null
}

# Builds a signed APT repository from the package with a key made for the test and installs the
# package from it as README.md tells players to, so the repository is checked before it is published.
install_from_repository() {
  local repository="$PWD/build/apt" sources
  GNUPGHOME="$(mktemp -d)"
  export GNUPGHOME
  gpg --batch --quiet --passphrase '' --quick-gen-key 'Micropolis smoke test' ed25519 sign never
  packaging/apt-repository.sh "$repository" "file://$repository" 'Micropolis smoke test' \
    "$dist"/"$package"_*.deb
  rm -rf "$GNUPGHOME"
  unset GNUPGHOME
  sources=/etc/apt/sources.list.d/micropolis.sources
  sudo install -D -m 644 "$repository/micropolis.asc" /etc/apt/keyrings/micropolis.asc
  sudo install -m 644 "$repository/micropolis.sources" "$sources"
  # reads only this source, so the test needs no network, and keeps the lists of the others; as root,
  # because the user _apt that apt reads with may not enter the home directory of the runner
  sudo apt-get update -qq -o Dir::Etc::SourceList="$sources" -o Dir::Etc::SourceParts=/nonexistent \
    -o APT::Get::List-Cleanup=false -o APT::Sandbox::User=root
  sudo apt-get install -y -qq -o APT::Sandbox::User=root "$package"
}

# Fails if the package called micropolis is still installed.
check_placeholder_removed() {
  if [[ "$(dpkg-query -W -f '${db:Status-Status}' micropolis 2>/dev/null)" == installed ]]; then
    echo "Installing $package did not replace the earlier package micropolis" >&2
    exit 1
  fi
  echo "OK: $package replaced the earlier package micropolis"
}

# check_appimage <AppImage>: checks that AppImageUpdate finds a newer release, and starts it the way
# a distribution without FUSE does, which CI runners need too
check_appimage() {
  local image
  image="$(realpath "$1")"
  [[ -f "$image.zsync" ]] || { echo "Missing $image.zsync" >&2; exit 1; }
  "$image" --appimage-updateinformation | grep -q "^gh-releases-zsync|dheid|micropolis|latest|" \
    || { echo "The AppImage carries no update information" >&2; exit 1; }
  APPIMAGE_EXTRACT_AND_RUN=1 check_running "$image" "$HOME/.skiko"
  # stopping the runtime, which only waits for the game it extracted, leaves the game running
  pkill -f '^[^ ]*/appimage_extracted_' || true
  check_nothing_left_running '^[^ ]*/appimage_extracted_'
}

# check_snap <snap file>: installs the snap as the Snap Store would, without the store's signature,
# starts it and removes it again, so a missing library or plug shows before a release
check_snap() {
  local snap=micropolis-java # snap/snapcraft.yaml
  sudo snap install --dangerous "$1"
  local since
  since="$(date "+%Y-%m-%d %H:%M:%S")"
  check_running "/snap/bin/$snap" "$HOME/snap/$snap/current/.skiko"
  check_no_apparmor_denial "$snap" "$since"
  check_nothing_left_running "/snap/$snap/"
  sudo snap remove --purge "$snap"
}

# check_staged_snap: starts the app image that `package.sh snap` staged in build/snap the way snapd does, without
# building or installing the snap: with SNAP_USER_DATA, which the launcher expands, and in a private /tmp that
# shows only the X socket (bubblewrap), because the snap cannot read what the host keeps there. It is no
# replacement for the CI job, which has the real AppArmor, but it shows in seconds what the job shows in minutes.
check_staged_snap() {
  command -v bwrap > /dev/null || { echo "bubblewrap (bwrap) is missing; it gives the game a private /tmp" >&2; exit 1; }
  local launcher=build/snap/Micropolis/bin/Micropolis data wrapper=build/staged-snap-launcher.sh
  [[ -x "$launcher" ]] || { echo "Run packaging/package.sh snap first: $launcher is missing" >&2; exit 1; }
  data="$(mktemp -d -p build)" && data="$(realpath "$data")" # not below /tmp, which the game sees empty
  printf '#!/usr/bin/env bash\nexec bwrap --die-with-parent --unshare-pid --bind / / --dev-bind /dev /dev --tmpfs /tmp --bind /tmp/.X11-unix /tmp/.X11-unix --setenv SNAP_USER_DATA "%s" "%s"\n' \
    "$data" "$(realpath "$launcher")" > "$wrapper"
  chmod +x "$wrapper"
  check_running "$wrapper" "$data/.skiko"
  check_nothing_left_running "$(realpath build/snap)"
  rm -rf "$data"
}

case "$(uname -s)" in
  Linux*)
    if [[ -z "${MICROPOLIS_SMOKE_XVFB:-}" ]]; then
      command -v xdotool > /dev/null || { echo "xdotool is missing; it presses the keys that open About" >&2; exit 1; }
      MICROPOLIS_SMOKE_XVFB=1 exec xvfb-run -a -s "-screen 0 1280x1024x24 -ac" "$0" "$@"
    fi
    # Xvfb has no OpenGL, so Skiko draws with the CPU
    export SKIKO_RENDER_API=SOFTWARE
    if [[ "${1:-}" == --staged-snap ]]; then
      check_staged_snap
      exit
    fi
    if [[ $# -gt 0 ]]; then
      packaging/check-metadata.sh "$1"
      check_snap "$1"
      exit
    fi
    packaging/check-metadata.sh
    install_placeholder 2.4.1
    install_from_repository
    check_placeholder_removed
    # Ubuntu's package stays installable: dpkg would refuse it if ours conflicted with it
    install_placeholder 0.0.20071228-3
    sudo dpkg -r micropolis > /dev/null
    echo "OK: the package micropolis of Ubuntu can be installed next to $package"
    check_running "/opt/$package/bin/Micropolis" "$HOME/.skiko"
    check_nothing_left_running "/opt/$package"
    check_no_autostart
    check_uninstall_removes_everything
    # only there if package.sh built it (package.sh appimage)
    appimage="$(echo "$dist"/Micropolis-*-x86_64.AppImage)"
    if [[ -f "$appimage" ]]; then
      check_appimage "$appimage"
    fi
    ;;
  Darwin*)
    check_portable_app "$(echo "$dist"/micropolis-*-macos-portable.zip)"
    mount_point="$(mktemp -d)"
    # the DMG embeds the license (package.sh --license-file) and asks to agree on stdin
    echo Y | hdiutil attach -nobrowse -readonly -mountpoint "$mount_point" "$(echo "$dist"/Micropolis-*.dmg)"
    # -f replaces the files of an earlier install: the copies in the DMG are read-only, so a plain cp fails on a second run
    cp -Rf "$mount_point/Micropolis.app" /Applications/
    plist=/Applications/Micropolis.app/Contents/Info.plist
    plutil -extract NSHumanReadableCopyright raw "$plist" | grep -q "Electronic Arts.*Daniel Heid" \
      || { echo "Package metadata: copyright is missing in $plist" >&2; exit 1; }
    hdiutil detach "$mount_point"
    check_running /Applications/Micropolis.app/Contents/MacOS/Micropolis
    ;;
  MINGW*|MSYS*|CYGWIN*)
    msi="$(cygpath -w "$(echo "$dist"/Micropolis-*.msi)")"
    msi_log="$PWD/build/msi-install.log"
    # MSYS_NO_PATHCONV keeps Git Bash from rewriting the /i /qn style switches. The timeout turns a
    # hanging installer into a failure that shows the Windows Installer log.
    if ! MSYS_NO_PATHCONV=1 timeout 180 msiexec /i "$msi" /qn /norestart /l*v "$(cygpath -w "$msi_log")"; then
      echo "msiexec failed or timed out; tail of the installer log:" >&2
      tail -n 60 "$msi_log" >&2 || true
      exit 1
    fi
    # publisher and homepage as "Installed apps" shows them
    uninstall='Software\Microsoft\Windows\CurrentVersion\Uninstall\*'
    entry="$(powershell -NoProfile -Command "Get-ItemProperty 'HKCU:\\$uninstall','HKLM:\\$uninstall' \
      -ErrorAction SilentlyContinue | Where-Object DisplayName -eq 'Micropolis' |
      ForEach-Object { \$_.Publisher + '|' + \$_.URLInfoAbout + '|' + \$_.PSChildName }" | tr -d '\r')" \
      || true # exit 1 on any silenced error
    grep -q "^Daniel Heid|https://micropolis.daniel-heid.de" <<< "$entry" \
      || { echo "Package metadata: publisher or homepage is missing: '$entry'" >&2; exit 1; }
    # package.sh installs per user (--win-per-user-install)
    check_running "$(cygpath -u "$LOCALAPPDATA")/Micropolis/Micropolis.exe"
    # check-msi-upgrade.ps1, the next step of a release build, needs a machine without the game
    if ! MSYS_NO_PATHCONV=1 timeout 180 msiexec /x "${entry##*|}" /qn /norestart \
      /l*v "$(cygpath -w "$PWD/build/msi-uninstall.log")"; then
      echo "Uninstalling failed or timed out; tail of the installer log:" >&2
      tail -n 60 build/msi-uninstall.log >&2 || true
      exit 1
    fi
    echo "OK: uninstalled"
    ;;
  *) echo "Unsupported OS: $(uname -s)" >&2; exit 1 ;;
esac
