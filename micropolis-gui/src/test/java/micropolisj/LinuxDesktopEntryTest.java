package micropolisj;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LinuxDesktopEntryTest {

  /** The desktop entry which jpackage takes for the Linux packages, seen from the module. */
  private static final Path DESKTOP_ENTRY =
      Path.of("..", "packaging", "linux", "Micropolis.desktop");

  @Test
  @DisplayName("the desktop entry claims the window class which AWT derives from the main class")
  void claimsTheWindowClassOfTheGame() throws IOException {
    assertThat(Files.readAllLines(DESKTOP_ENTRY))
        .contains("StartupWMClass=" + Micropolis.class.getName().replace('.', '-'));
  }
}
