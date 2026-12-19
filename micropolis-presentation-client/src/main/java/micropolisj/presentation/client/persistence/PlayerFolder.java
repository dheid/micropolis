package micropolisj.presentation.client.persistence;

import java.nio.file.Path;
import java.util.Properties;

/** The folder of the game in the home of the player: {@code ~/.micropolis}, or what a test sets. */
public final class PlayerFolder {

  private static final String HOME_PROPERTY = "micropolis.home";

  private PlayerFolder() {}

  public static Path find(Properties system) {
    String home =
        system.getProperty(
            HOME_PROPERTY, Path.of(system.getProperty("user.home"), ".micropolis").toString());
    return Path.of(home);
  }
}
