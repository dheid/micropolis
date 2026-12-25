# shellcheck shell=bash
# What the scripts of the checker share.

ID='[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}'
VERSION='(0|[1-9][0-9]{0,3})(\.(0|[1-9][0-9]{0,3})){2}'

say() { echo "$*" >&2; }
die() {
  say "$*"
  exit 1
}

# whether a listing of a player JAR (unzip -l) names a program of the checker
names_program() { # <file with the listing> <class>
  grep -qF "micropolisj/presentation/playtest/verify/$2.class" "$1"
}

# The music, pictures and native libraries are most of the game, and no part of the checker needs them. The
# archive is only rewritten: nothing of it is unpacked.
strip_game() { # <JAR>
  local status=0
  zip -q -d "$1" '*.mp3' '*.ogg' '*.wav' '*.png' '*.jpg' '*.gif' '*.ttf' '*.otf' '*.so' '*.dll' '*.dylib' \
    '*.jnilib' || status=$?
  # 12: none there
  [ "$status" = 0 ] || [ "$status" = 12 ]
}

plain_file() { [ -f "$1" ] && [ ! -L "$1" ]; }

is_run_name() { [[ $1 =~ ^($ID)\.submission\.json$ ]]; }

# A verdict in $verdicts that was written as a whole. Whether it can be used, only BuildLists says: the
# courier drops one that it did not take. The size is asked first, as nothing larger is read.
settled() { # <id>
  local verdict=${verdicts:?}/$1.verdict.json
  # the largest verdict that BuildLists takes (Verdict.MAX_BYTES)
  plain_file "$verdict" && [ "$(wc -c <"$verdict")" -le 4096 ] &&
    jq -e '.accepted | type == "boolean"' "$verdict" >/dev/null 2>&1
}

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
