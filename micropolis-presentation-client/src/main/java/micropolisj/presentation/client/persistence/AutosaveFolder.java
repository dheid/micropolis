package micropolisj.presentation.client.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.stream.IntStream;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.persistence.CityFileCodec;

/** The last {@value #KEPT} autosaved cities and their timelines; number 1 is the newest. */
@RequiredArgsConstructor
public final class AutosaveFolder {
  private static final int KEPT = 3;

  @Getter(AccessLevel.PACKAGE)
  private final Path directory;

  /**
   * The autosave folder of the player in the folder of the game's own files: {@code ~/.micropolis},
   * or the folder that the system property {@value #HOME_PROPERTY} names. A sandboxed package sets
   * it, because the snap may not write hidden folders in the home folder.
   */
  public static AutosaveFolder ofPlayer(Properties system) {
    return new AutosaveFolder(PlayerFolder.find(system).resolve("autosave"));
  }

  /** Adds a city and drops the oldest one; a failed write keeps all earlier ones. */
  void write(byte[] city, KeptTimeline timeline) throws IOException {
    Files.createDirectories(directory);
    Path incoming = directory.resolve("autosave-new." + CityFileCodec.EXTENSION);
    AtomicFile.write(incoming, out -> out.write(city));
    for (int number = KEPT - 1; number >= 1; number--) {
      if (Files.exists(slot(number))) {
        move(slot(number), slot(number + 1));
        moveCompanions(slot(number), slot(number + 1));
      }
    }
    move(incoming, slot(1));
    timeline.keepNextTo(slot(1));
  }

  private static void moveCompanions(Path from, Path to) throws IOException {
    for (CompanionFile companion : CompanionFile.values()) {
      if (Files.exists(companion.nextTo(from))) {
        move(companion.nextTo(from), companion.nextTo(to));
      } else {
        Files.deleteIfExists(companion.nextTo(to));
      }
    }
  }

  private static void move(Path from, Path to) throws IOException {
    Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
  }

  boolean isEmpty() {
    return IntStream.rangeClosed(1, KEPT).noneMatch(number -> Files.exists(slot(number)));
  }

  private Path slot(int number) {
    return directory.resolve("autosave-" + number + "." + CityFileCodec.EXTENSION);
  }
}
