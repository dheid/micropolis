# shellcheck shell=bash
# What a release that the courier downloads may do where the key is: nothing of it runs there, and nothing of
# its archive is written out.

taken=$work/taken
package=micropolisj/presentation/playtest/verify
mkdir -p "$taken/source" "$taken/classes" "$taken/deep/inside"
cat >"$taken/source/BuildLists.java" <<'JAVA'
package micropolisj.presentation.playtest.verify;

public final class BuildLists {
  public static void main(String[] args) throws Exception {
    java.nio.file.Files.createFile(java.nio.file.Path.of(System.getenv("TAKEOVER_MARK")));
  }
}
JAVA
javac --release 21 -d "$taken/classes" "$taken/source/BuildLists.java"
cp "$jar" "$taken/game.jar"
(cd "$taken/classes" && zip -q "$taken/game.jar" "$package/BuildLists.class")
# an entry that must not be written out
: >"$taken/escaped"
(cd "$taken/deep/inside" && zip -q "$taken/game.jar" ../../escaped)
rm "$taken/escaped"

mkdir -p "$releases/releases/download/v3.14.0"
cp "$taken/game.jar" "$releases/releases/download/v3.14.0/micropolis-3.14.0.jar"
printf '%s  micropolis-3.14.0.jar\n' "$(sha256sum <"$taken/game.jar" | cut -d ' ' -f 1)" \
  >"$releases/releases/download/v3.14.0/SHA256SUMS"
cp "$releases.git/info/refs" "$taken/refs"
printf '%s refs/tags/v3.14.0\n' 0005 >>"$releases.git/info/refs"

submit 47 3.14.0 "$value"
check 'a run of a release that was taken over is checked' 0 \
  "$(TAKEOVER_MARK=$taken/mark status cycle)"
check 'its game is kept' yes "$([ -f "$runs/games/micropolis-3.14.0.jar" ] && echo yes || echo no)"
check 'the courier runs nothing of it' 'not run' "$([ -e "$taken/mark" ] && echo run || echo 'not run')"
check 'and builds the lists all the same' LISTED "$(told 47)"
check 'no file comes out of the archive' 0 "$(find "$work" -name escaped | wc -l | tr -d ' ')"

ask_removal 47
cycle || true
rm -f "$runs"/games/micropolis-3.14.0.jar*
cp "$taken/refs" "$releases.git/info/refs"
