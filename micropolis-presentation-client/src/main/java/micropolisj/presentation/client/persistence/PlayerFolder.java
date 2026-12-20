package micropolisj.presentation.client.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The folder of the game in the home of the player: {@code ~/.micropolis}, or what a test sets. */
public final class PlayerFolder {

  private static final Logger LOG = LoggerFactory.getLogger(PlayerFolder.class);
  private static final String HOME_PROPERTY = "micropolis.home";

  private PlayerFolder() {}

  public static Path find(Properties system) {
    String home =
        system.getProperty(
            HOME_PROPERTY, Path.of(system.getProperty("user.home"), ".micropolis").toString());
    return Path.of(home);
  }

  /**
   * Creates the folder if it is missing, because the JVM writes its archive of loaded classes there
   * when the game ends (the launchers name it, {@code packaging/jvm-options.sh}) and does not
   * create folders itself. A folder that cannot be created costs only that archive, so the game
   * goes on.
   */
  public static void ensureExists(Properties system) {
    Path folder = find(system);
    try {
      Files.createDirectories(folder);
    } catch (IOException e) {
      LOG.warn("Cannot create the folder of the game {}", folder, e);
    }
  }
}
