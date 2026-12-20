#!/usr/bin/env bash
# Starts the player JAR in Xvfb with stored settings and saves screenshots of the screen, under Xvfb.
# Usage: pref-shot.sh <jar> <out.png> [--recent <city file>]... [--steps <file>] [--wait <seconds>] [key=value ...]
#
# Without --steps the "Found a New City" dialog is closed with a click and Escape, and one screenshot is
# saved to <out.png>. With --steps the start screen is left alone and the file lists one xdotool action per
# line, run in order; each action is followed by a screenshot <out>-step-NN.png (the number of the line, two
# digits). A line starting with "wait" sleeps for the given seconds instead (wait 2). Example steps file:
#   mousemove 700 400 click 1
#   wait 1
#   key Escape
#
# --recent <file> seeds one entry of the recent cities (repeat it, most recent first; the file is made absolute).
# Without a key=value of its own, every run sets update_check_asked=true, because the question "look for a newer
# version" is shown at the start only while that preference is missing (UpdateAtStart); so it cannot cover the window.
# key=value pairs are keys of StoredOptions (theme=LIGHT|DARK|HIGH_CONTRAST, ui_scale=100|125|150|200, zoom,
# language) or any other key of the preferences node, for example recent.cities.count=0.
set -euo pipefail

usage() {
  echo "Usage: pref-shot.sh <jar> <out.png> [--recent <city file>]... [--steps <file>] [--wait <seconds>] [key=value ...]" >&2
  exit 2
}

# escapes the characters that are special in XML attribute values
xml_escape() {
  local s=$1
  s=${s//&/&amp;}
  s=${s//</&lt;}
  s=${s//>/&gt;}
  s=${s//\"/&quot;}
  printf '%s' "$s"
}

(($# >= 2)) || usage
jar=$1 out=$2
shift 2

steps='' wait_seconds=14
declare -A prefs=([update_check_asked]=true)
recent=()
while (($# > 0)); do
  case $1 in
    --recent) (($# >= 2)) || usage; recent+=("$(realpath -- "$2")"); shift 2 ;;
    --steps) (($# >= 2)) || usage; steps=$2; shift 2 ;;
    --wait) (($# >= 2)) || usage; wait_seconds=$2; shift 2 ;;
    --*) usage ;;
    *=*) prefs[${1%%=*}]=${1#*=}; shift ;;
    *) usage ;;
  esac
done
if ((${#recent[@]} > 0)); then
  prefs[recent.cities.count]=${#recent[@]}
  for i in "${!recent[@]}"; do
    prefs[recent.city.$i]=${recent[$i]}
  done
fi

scratch=$(mktemp -d)
node="$scratch/home/.java/.userPrefs/micropolisj/gui"
mkdir -p "$node"
{
  echo '<?xml version="1.0" encoding="UTF-8" standalone="no"?>'
  echo '<!DOCTYPE map SYSTEM "http://java.sun.com/dtd/preferences.dtd">'
  echo '<map MAP_XML_VERSION="1.0">'
  for key in "${!prefs[@]}"; do
    printf '  <entry key="%s" value="%s"/>\n' "$(xml_escape "$key")" "$(xml_escape "${prefs[$key]}")"
  done
  echo '</map>'
} >"$node/prefs.xml"

# a display number of its own, so that several shots can run at the same time
export SKIKO_RENDER_API=SOFTWARE DISPLAY=:$((100 + $$ % 800))
Xvfb "$DISPLAY" -screen 0 1600x1000x24 &
xvfb=$!
java -Duser.language=en -Duser.country=US -Djava.util.prefs.userRoot="$scratch/home" \
  -Duser.home="$scratch/home" -jar "$jar" >"$scratch/game.log" 2>&1 &
game=$!
trap 'kill $game $xvfb 2>/dev/null || true; rm -rf "$scratch"' EXIT

# a game that died shows only a black screen, so say why
check_game() {
  if ! kill -0 "$game" 2>/dev/null; then
    echo "The game exited before the screenshot; its log:" >&2
    cat "$scratch/game.log" >&2
    exit 1
  fi
}

sleep "$wait_seconds"
if [[ -z "$steps" ]]; then
  xdotool mousemove 700 400 click 1 key Escape
  sleep 3
  import -window root "$out"
  check_game
  exit 0
fi

# one action per line: its arguments go to xdotool, "wait <seconds>" sleeps
number=0
while IFS= read -r line || [[ -n "$line" ]]; do
  [[ -z "${line//[[:space:]]/}" || "$line" == \#* ]] && continue
  number=$((number + 1))
  read -r -a action <<<"$line"
  if [[ "${action[0]}" == wait ]]; then
    sleep "${action[1]:?wait needs seconds}"
  else
    xdotool "${action[@]}"
    sleep 1
  fi
  import -window root "${out%.png}-step-$(printf '%02d' "$number").png"
  check_game
done <"$steps"
