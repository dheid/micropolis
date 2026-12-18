#!/usr/bin/env bash
# Starts the player JAR in Xvfb with stored settings (for example theme and interface size), closes
# the "Found a New City" dialog and saves a screenshot of the screen: a picture of one look per call,
# without the Swing MCP server. Usage: pref-shot.sh <jar> <out.png> [key=value ...]
# Keys are those of StoredOptions (theme=LIGHT|DARK|HIGH_CONTRAST, ui_scale=100|125|150|200, zoom, language).
set -euo pipefail
jar=$1 out=$2
shift 2
scratch=$(mktemp -d)
node="$scratch/home/.java/.userPrefs/micropolisj/gui"
mkdir -p "$node"
{
  echo '<?xml version="1.0" encoding="UTF-8" standalone="no"?>'
  echo '<!DOCTYPE map SYSTEM "http://java.sun.com/dtd/preferences.dtd">'
  echo '<map MAP_XML_VERSION="1.0">'
  for pair in "$@"; do
    printf '  <entry key="%s" value="%s"/>\n' "${pair%%=*}" "${pair#*=}"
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
sleep 14
xdotool mousemove 700 400 click 1 key Escape
sleep 3
import -window root "$out"
# a game that died shows only a black screen, so say why
if ! kill -0 "$game" 2>/dev/null; then
  echo "The game exited before the screenshot; its log:" >&2
  cat "$scratch/game.log" >&2
  exit 1
fi
