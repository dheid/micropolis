package micropolisj.presentation.client.photo;

import java.io.File;
import java.util.Locale;

/** The names of picture files. */
public final class PhotoFileNames {
  /** The name the file dialog proposes. */
  public static final String SUGGESTED = "micropolis.png";

  private static final String SUFFIX = ".png";

  private PhotoFileNames() {}

  /** Whether {@code name} is the name of a PNG file, which the file dialog offers. */
  public static boolean isPicture(String name) {
    return name.toLowerCase(Locale.ROOT).endsWith(SUFFIX);
  }

  /** {@code file}, or the file with the suffix added if it has none, as PNG needs. */
  public static File withExtension(File file) {
    return isPicture(file.getName()) ? file : new File(file.getPath() + SUFFIX);
  }
}
