# shellcheck shell=bash
# Builds the image of the checker from its scripts and from a player JAR of this checkout, whose stripped copy
# builds the lists. Beside the key runs only what is in the image, never a release that was downloaded.

# the JAR to build the image with, after a look into it
checker_jar() { # <score-server folder>
  local jar=${MICROPOLIS_CHECKER_JAR:-} found listing
  if [ -z "$jar" ]; then
    for found in "$1"/../build/libs/micropolis-*.jar; do
      if [ -f "$found" ] && { [ -z "$jar" ] || [ "$found" -nt "$jar" ]; }; then jar=$found; fi
    done
  fi
  [ -f "$jar" ] ||
    die 'no game for the image: run ./gradlew shadowJar, or name a player JAR in MICROPOLIS_CHECKER_JAR'
  listing=$(unzip -l "$jar") || die "no game for the image: $jar cannot be read as a JAR"
  names_program /dev/stdin BuildLists <<<"$listing" ||
    die "no game for the image: $jar holds no BuildLists, which builds the lists"
  printf '%s\n' "$jar"
}

# docker build, with the context as a stream, so that Docker needs to see no folder of this computer
build_image() { # <score-server folder> <JAR> <options of docker build>...
  local source=$1 stage status=0
  stage=$(mktemp -d)
  ln -s "$(realpath "$2")" "$stage/game.jar"
  shift 2
  tar -C "$source" -ch check-installation.sh checker -C "$stage" game.jar |
    docker build "$@" -f checker/Dockerfile - || status=$?
  rm -rf "${stage:?}"
  return "$status"
}
