package micropolisj.presentation.client.persistence;

import static micropolisj.gameplay.persistence.CityFileCodec.EXTENSION;

import java.io.File;
import java.text.MessageFormat;
import java.util.Optional;
import micropolisj.presentation.client.text.GuiStrings;

/** The names of city files and the window titles derived from them. */
public final class CityFileNames {
  private static final String SUFFIX = "." + EXTENSION;

  private CityFileNames() {}

  /** Whether {@code name} is the name of a city file, which the file dialogs offer. */
  public static boolean isCityFile(String name) {
    return name.endsWith(SUFFIX);
  }

  public static File withExtension(File file) {
    return file.getName().endsWith(SUFFIX) ? file : new File(file.getPath() + SUFFIX);
  }

  /** The name of the city saved in {@code file}. */
  public static String name(File file) {
    String name = file.getName();
    return name.endsWith(SUFFIX) ? name.substring(0, name.length() - SUFFIX.length()) : name;
  }

  /** The window title for a city of this name, or for a new one that has none. */
  public static String caption(Optional<String> cityName) {
    return cityName
        .map(CityFileNames::namedCaption)
        .orElseGet(() -> GuiStrings.STRINGS.getString("main.caption_unnamed_city"));
  }

  private static String namedCaption(String name) {
    return MessageFormat.format(GuiStrings.STRINGS.getString("main.caption_named_city"), name);
  }

  /** A message of the bundles about a file, which is named without its folder. */
  public static String message(String key, File file) {
    return MessageFormat.format(GuiStrings.STRINGS.getString(key), file.getName());
  }
}
