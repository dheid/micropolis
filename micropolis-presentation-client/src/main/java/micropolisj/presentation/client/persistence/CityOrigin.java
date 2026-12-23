package micropolisj.presentation.client.persistence;

import java.io.File;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * Where the city being played comes from, which decides its name and where it is saved.
 *
 * @param name the name of the city, empty for a city that has none yet
 * @param file the file the city was read from or saved to, or {@code null} if it was never saved
 */
public record CityOrigin(String name, @Nullable File file) {

  /** A city that is as saved as {@code file} and named after it. */
  public static CityOrigin ofFile(File file) {
    return new CityOrigin(CityFileNames.name(file), file);
  }

  /** A city that has a name but belongs to no file yet. */
  public static CityOrigin ofName(String name) {
    return new CityOrigin(name, null);
  }

  /** A city that has neither a name nor a file. */
  public static CityOrigin unnamed() {
    return ofName("");
  }

  /** The name to show, if the city has one. */
  Optional<String> shownName() {
    return Optional.of(name).filter(each -> !each.isEmpty());
  }

  /** The name of the file that the player is offered when saving, empty for an unnamed city. */
  String proposedFile() {
    return name.isEmpty() ? "" : CityFileNames.withExtension(new File(name)).getName();
  }
}
