#!/usr/bin/env bash
# Prints what the player JAR costs in each state a player leaves it in, as a Markdown table (see
# docs/SUSTAINABILITY.md#measuring). Usage: energy.sh <jar> [state ...]
# SETTLE and MEASURE set the seconds to wait before and to measure in each state (15 and 60).
# JAVA_FLAGS adds options for the JVM of the game, a Flight Recorder for example.
# On Linux without a display it runs in a virtual one (xvfb-run).
# After the table it prints which renderer drew, as the game logged it.
set -euo pipefail
jar=$(cd "$(dirname "$1")" && pwd)/$(basename "$1")
shift
here=$(cd "$(dirname "$0")" && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

states=("$@")
if [ ${#states[@]} -eq 0 ]; then
  states=(SUPER_SLOW SLOW NORMAL FAST SUPER_FAST PAUSED MINIMIZED MINIMIZED_NO_PAUSE BACKGROUND
    BACKGROUND_NO_PAUSE COVERED COVERED_NO_PAUSE DIALOG)
fi

javac -d "$work/classes" -cp "$jar" "$here"/*.java
read -r -a flags <<<"${JAVA_FLAGS:-}"

# a virtual display where there is none, and no sleeping display where there is one
wrapper=()
if [ "$(uname)" = Darwin ]; then
  wrapper=(caffeinate -di)
elif [ -z "${DISPLAY:-}" ] && [ -z "${WAYLAND_DISPLAY:-}" ]; then
  wrapper=(xvfb-run -a -s "-screen 0 1600x1000x24")
  export SKIKO_RENDER_API=SOFTWARE
fi

echo "| State | CPU s per minute | % of one core | Context switches/s | Energy impact | Package W | In state |"
echo "|---|---:|---:|---:|---:|---:|---:|"
for state in "${states[@]}"; do
  ${wrapper[@]+"${wrapper[@]}"} java ${flags[@]+"${flags[@]}"} -cp "$work/classes:$jar" \
    -Djava.util.prefs.PreferencesFactory="MemoryPreferences\$Factory" -Duser.home="$work/home" \
    -Duser.language=en -Duser.country=US \
    EnergyProbe "$state" "${SETTLE:-15}" "${MEASURE:-60}" 2>"$work/$state.log" | grep '^|' ||
    {
      echo "| $state | failed | | | | | |"
      cat "$work/$state.log" >&2
    }
done
grep -h 'Renderer: ' "$work"/*.log | sort -u || true
