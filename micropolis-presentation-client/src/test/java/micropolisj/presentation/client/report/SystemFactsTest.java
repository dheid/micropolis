package micropolisj.presentation.client.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class SystemFactsTest {

  private static SystemFacts facts(Map<String, String> environment, Map<String, String> system) {
    Properties properties = new Properties();
    properties.putAll(system);
    return SystemFacts.read(properties, environment::get, Runtime.getRuntime());
  }

  @Test
  void namesThePlainJar() {
    assertThat(facts(Map.of(), Map.of()).installation()).isEqualTo("JAR");
  }

  @Test
  void namesTheSnapWithoutItsFolder() {
    assertThat(facts(Map.of("SNAP", "/snap/micropolis/7"), Map.of()).installation())
        .isEqualTo("snap");
  }

  @Test
  void namesTheAppImageWithoutItsFile() {
    assertThat(facts(Map.of("APPIMAGE", "/home/jdoe/a.AppImage"), Map.of()).installation())
        .isEqualTo("AppImage");
  }

  @Test
  void namesAnInstalledGameWithoutItsFolder() {
    assertThat(facts(Map.of(), Map.of("jpackage.app-path", "/opt/m")).installation())
        .isEqualTo("installer or archive");
  }

  @Test
  void namesTheDesktopAndItsSession() {
    assertThat(
            facts(Map.of("XDG_CURRENT_DESKTOP", "GNOME", "XDG_SESSION_TYPE", "wayland"), Map.of())
                .desktop())
        .isEqualTo("wayland, GNOME");
  }

  @Test
  void tellsTheMemoryInMegabytes() {
    assertThat(facts(Map.of(), Map.of()).memory()).matches("\\d+ of \\d+ MB, \\d+ processors");
  }
}
