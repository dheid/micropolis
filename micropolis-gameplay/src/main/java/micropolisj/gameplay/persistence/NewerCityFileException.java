package micropolisj.gameplay.persistence;

import java.io.IOException;
import lombok.Getter;

/**
 * The file is a city, but a newer version of the game saved it in a format this one cannot read.
 */
public final class NewerCityFileException extends IOException {
  private static final long serialVersionUID = 1L;

  /** The format version of the file, which is newer than the one this game reads. */
  @Getter private final int formatVersion;

  NewerCityFileException(int formatVersion) {
    super("City file of the newer format version " + formatVersion);
    this.formatVersion = formatVersion;
  }
}
