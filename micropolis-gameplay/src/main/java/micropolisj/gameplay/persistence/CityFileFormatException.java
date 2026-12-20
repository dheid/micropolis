package micropolisj.gameplay.persistence;

import java.io.IOException;

/** The file can be read, but it is not a city: it is damaged or something else. */
public final class CityFileFormatException extends IOException {
  private static final long serialVersionUID = 1L;

  public CityFileFormatException(String message) {
    super(message);
  }

  public CityFileFormatException(String message, Throwable cause) {
    super(message, cause);
  }
}
