# shellcheck shell=sh
# Sourced, not run: gives the checkout of the current directory a Gradle daemon of its own. Daemons with the
# same JVM arguments count as duplicates, and Gradle stops the one used less recently after seconds, so
# parallel sessions kept starting cold daemons (docs/BUILD.md, "Measured so far"). The path of the heap dump
# makes the arguments differ. They replace those of gradle.properties, so they are read from there first:
# the file of the user wins, as in Gradle. Changes nothing outside of a checkout, or if GRADLE_OPTS already
# sets the arguments of another tool.
own_gradle_daemon() {
  checkout=$(git rev-parse --show-toplevel 2>/dev/null) || return 0
  [ -x "$checkout/gradlew" ] || return 0
  case "$checkout" in *[!A-Za-z0-9/._-]*) return 0 ;; esac
  case "${GRADLE_OPTS:-}" in
    *micropolis-daemon.hprof*) GRADLE_OPTS=${MICROPOLIS_OUTER_GRADLE_OPTS:-} ;;
    *org.gradle.jvmargs*) return 0 ;;
  esac
  MICROPOLIS_OUTER_GRADLE_OPTS=${GRADLE_OPTS:-}
  arguments=
  for properties in "${GRADLE_USER_HOME:-$HOME/.gradle}/gradle.properties" "$checkout/gradle.properties"; do
    [ -r "$properties" ] || continue
    arguments=$(sed -n 's/^org\.gradle\.jvmargs=//p' "$properties" | tail -n 1)
    [ -z "$arguments" ] || break
  done
  case "$arguments" in *[\'\"\\]*) return 0 ;; esac
  # gradlew splits GRADLE_OPTS with xargs, which respects the quotes
  GRADLE_OPTS=$(printf "%s '-Dorg.gradle.jvmargs=%s -XX:HeapDumpPath=%s/build/micropolis-daemon.hprof'" \
    "${GRADLE_OPTS:-}" "$arguments" "$checkout")
  export GRADLE_OPTS MICROPOLIS_OUTER_GRADLE_OPTS
}
own_gradle_daemon
unset -f own_gradle_daemon
unset checkout arguments properties
