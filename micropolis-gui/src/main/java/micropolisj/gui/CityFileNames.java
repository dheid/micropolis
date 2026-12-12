package micropolisj.gui;

import java.io.File;
import java.text.MessageFormat;
import java.util.Optional;

/** The names of city files and the window titles derived from them. */
final class CityFileNames {
  /** The file name extension of city files. */
  static final String EXTENSION = "cty";

  private static final String SUFFIX = "." + EXTENSION;

  private CityFileNames() {}

  static File withExtension(File file) {
    return file.getName().endsWith(SUFFIX) ? file : new File(file.getPath() + SUFFIX);
  }

  /** The window title for the city saved in {@code file}, or for a new one. */
  static String caption(Optional<File> file) {
    return file.map(File::getName)
        .map(name ->
            name.endsWith(SUFFIX) ? name.substring(0, name.length() - SUFFIX.length()) : name)
        .map(name ->
            MessageFormat.format(GuiStrings.STRINGS.getString("main.caption_named_city"), name))
        .orElseGet(() -> GuiStrings.STRINGS.getString("main.caption_unnamed_city"));
  }

  /** A message of the bundles about a file, which is named without its folder. */
  static String message(String key, File file) {
    return MessageFormat.format(GuiStrings.STRINGS.getString(key), file.getName());
  }
}
