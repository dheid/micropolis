#!/usr/bin/env bash
# Starts the player JAR in Xvfb, closes the "Found a New City" dialog, clicks a menu and its first
# item with the keyboard and saves a screenshot of the screen; for dialogs, where the Swing MCP
# server is not needed. Usage: menu-shot.sh <jar> <menu x> <keys after the click> <out.png> [scratch dir]
set -euo pipefail
jar=$1 menu_x=$2 keys=$3 out=$4 scratch=${5:-$(mktemp -d)}
export SKIKO_RENDER_API=SOFTWARE DISPLAY=:97
Xvfb :97 -screen 0 1400x900x24 &
xvfb=$!
java -Duser.language=en -Duser.country=US -Djava.util.prefs.userRoot="$scratch/prefs" \
  -Duser.home="$scratch/home" -jar "$jar" >"$scratch/game.log" 2>&1 &
game=$!
trap 'kill $game $xvfb 2>/dev/null || true' EXIT
sleep 14
xdotool mousemove 700 400 click 1 key Escape
sleep 2
xdotool mousemove "$menu_x" 15 click 1
sleep 1
# shellcheck disable=SC2086 # $keys is a list of key names
xdotool key $keys
sleep 5
import -window root "$out"
