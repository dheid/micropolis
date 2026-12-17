package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RuntimeInfoTest {

  @Test
  void currentReportsTheJavaVersion() {
    assertThat(RuntimeInfo.current().javaVersion()).isEqualTo(System.getProperty("java.version"));
  }

  @Test
  void currentReportsTheJavaVendor() {
    assertThat(RuntimeInfo.current().javaVendor()).isEqualTo(System.getProperty("java.vendor"));
  }

  @Test
  void currentNamesTheOperatingSystemWithVersionAndArchitecture() {
    assertThat(RuntimeInfo.current().operatingSystem())
        .isEqualTo(
            System.getProperty("os.name")
                + " "
                + System.getProperty("os.version")
                + " ("
                + System.getProperty("os.arch")
                + ")");
  }
}
