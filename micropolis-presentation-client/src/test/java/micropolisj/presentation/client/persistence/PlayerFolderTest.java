package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PlayerFolderTest {
  private static final String HOME_PROPERTY = "micropolis.home";
  private static final String USER_HOME = "user.home";
  private static final String FOLDER = ".micropolis";
  private static final String CITY = "city";

  @TempDir private Path dir;

  private static Properties system(Path home) {
    Properties system = new Properties();
    system.setProperty(USER_HOME, "/home/player");
    system.setProperty(HOME_PROPERTY, home.toString());
    return system;
  }

  @Test
  void createsTheFolderOfThePlayer() {
    Path home = dir.resolve(FOLDER);

    PlayerFolder.ensureExists(system(home));

    assertThat(home).isDirectory();
  }

  @Test
  void keepsWhatTheFolderHolds() throws IOException {
    Path home = Files.createDirectory(dir.resolve(FOLDER));
    Path save = Files.writeString(home.resolve("city.cty"), CITY);

    PlayerFolder.ensureExists(system(home));

    assertThat(save).hasContent(CITY);
  }

  @Test
  void usesTheHomeFolderWithoutAGivenFolder() {
    Properties system = new Properties();
    system.setProperty(USER_HOME, dir.toString());

    PlayerFolder.ensureExists(system);

    assertThat(dir.resolve(FOLDER)).isDirectory();
  }

  @Test
  void goesOnWhenTheFolderCannotBeCreated() throws IOException {
    Path blocked = Files.writeString(dir.resolve("file"), "a file is in the way");

    PlayerFolder.ensureExists(system(blocked.resolve(FOLDER)));

    assertThat(blocked).isRegularFile();
  }
}
