# shellcheck shell=bash
# What the scripts of the checker share.

ID='[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}'
VERSION='(0|[1-9][0-9]{0,3})(\.(0|[1-9][0-9]{0,3})){2}'

say() { echo "$*" >&2; }
die() {
  say "$*"
  exit 1
}

plain_file() { [ -f "$1" ] && [ ! -L "$1" ]; }

is_run_name() { [[ $1 =~ ^($ID)\.submission\.json$ ]]; }

# the version of the game that a submission names, or nothing
game_of() { # <submission>
  local game
  game=$(jq -r '.game | select(type == "string")' "$1" 2>/dev/null) || return 0
  [[ $game =~ ^$VERSION$ ]] && printf '%s\n' "$game"
  return 0
}

game_jar() { printf '%s/games/micropolis-%s.jar\n' "$1" "$2"; } # <runs> <version>

# a game counts only with the sum that was written after it, so that a half copy is never run
game_complete() { # <runs> <version>
  local jar
  jar=$(game_jar "$1" "$2")
  plain_file "$jar" && plain_file "$jar.sha256" && [ "$(sha256sum <"$jar")" = "$(cat "$jar.sha256")" ]
}
