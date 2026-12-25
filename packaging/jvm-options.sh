# shellcheck shell=bash
# The options of the JVM of the game, in one place for every launcher: package.sh (jpackage: the installers, the
# portable app image, the AppImage and the snap), the wrappers of the AUR and OBS packages (packaging/aur, obs) and
# the launcher of the Flatpak (packaging/flatpak) source it, so that all packages start the game alike
# (docs/SUSTAINABILITY.md, "JVM options").

# jvm_options <class archive>: prints the options of the JVM, one per line.
#   -Xmx1g                                       the largest heap the game needs (large maps)
#   -XX:+AutoCreateSharedArchive                 the first run writes the classes it loaded to the archive when
#   -XX:SharedArchiveFile=<class archive>          it ends, later runs map it instead of loading, linking and
#                                                verifying them again, and a new JAR or JVM replaces it by itself
# No --enable-native-access: the JAR's manifest holds Enable-Native-Access for Skiko and JNA, and every launcher
# starts the JAR as one (java -jar, jpackage too); the option on top makes a JVM that uses the archive log an error.
# The archive cannot be built in the release workflow: jpackage resets the modification time of the JAR on every
# copy, which an archive made beforehand (AOT cache, JEP 483) checks, so it would never match the installed JAR.
# The folder of the archive must exist, which Micropolis ensures (PlayerFolder.ensureExists).
jvm_options() {
  printf '%s\n' -Xmx1g -XX:+AutoCreateSharedArchive \
    "-XX:SharedArchiveFile=$1"
}
