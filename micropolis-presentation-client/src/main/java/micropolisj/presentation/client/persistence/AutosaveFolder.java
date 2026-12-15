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

/** The last {@value #KEPT} autosaved cities; number 1 is the newest. */
@RequiredArgsConstructor
public final class AutosaveFolder {
  private static final int KEPT = 3;
  private static final String HOME_PROPERTY = "micropolis.home";

  @Getter(AccessLevel.PACKAGE)
  private final Path directory;

  /**
   * The autosave folder of the player in the folder of the game's own files: {@code ~/.micropolis},
   * or the folder that the system property {@value #HOME_PROPERTY} names. A sandboxed package sets
   * it, because the snap may not write hidden folders in the home folder.
   */
  public static AutosaveFolder ofPlayer(Properties system) {
    String home =
        system.getProperty(
            HOME_PROPERTY, Path.of(system.getProperty("user.home"), ".micropolis").toString());
    return new AutosaveFolder(Path.of(home, "autosave"));
  }

  /** Adds a city and drops the oldest one; a failed write keeps all earlier ones. */
  void write(byte[] city) throws IOException {
    Files.createDirectories(directory);
    Path incoming = directory.resolve("autosave-new." + CityFileCodec.EXTENSION);
    AtomicFile.write(incoming, out -> out.write(city));
    for (int number = KEPT - 1; number >= 1; number--) {
      if (Files.exists(slot(number))) {
        Files.move(slot(number), slot(number + 1), StandardCopyOption.REPLACE_EXISTING);
      }
    }
    Files.move(incoming, slot(1), StandardCopyOption.REPLACE_EXISTING);
  }

  boolean isEmpty() {
    return IntStream.rangeClosed(1, KEPT).noneMatch(number -> Files.exists(slot(number)));
  }

  private Path slot(int number) {
    return directory.resolve("autosave-" + number + "." + CityFileCodec.EXTENSION);
  }
}
