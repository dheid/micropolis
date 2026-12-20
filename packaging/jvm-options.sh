# shellcheck shell=bash
# The options of the JVM of the game, in one place for every launcher: package.sh (jpackage: the installers, the
# portable app image, the AppImage and the snap) and the wrapper of the AUR package (packaging/aur/micropolisj)
# source it, so that all packages start the game alike (docs/SUSTAINABILITY.md, "JVM options").

# jvm_options <class archive>: prints the options of the JVM, one per line.
#   -Xmx1g                                       the largest heap the game needs (large maps)
#   --enable-native-access=ALL-UNNAMED           Skiko and JNA load native libraries; without it Java 25 warns
#   -XX:+AutoCreateSharedArchive                 the first run writes the classes it loaded to the archive when
#   -XX:SharedArchiveFile=<class archive>          it ends, later runs map it instead of loading, linking and
#                                                verifying them again, and a new JAR or JVM replaces it by itself
# The archive cannot be built in the release workflow: jpackage resets the modification time of the JAR on every
# copy, which an archive made beforehand (AOT cache, JEP 483) checks, so it would never match the installed JAR.
# The folder of the archive must exist, which Micropolis ensures (PlayerFolder.ensureExists).
jvm_options() {
  printf '%s\n' -Xmx1g --enable-native-access=ALL-UNNAMED -XX:+AutoCreateSharedArchive \
    "-XX:SharedArchiveFile=$1"
}
