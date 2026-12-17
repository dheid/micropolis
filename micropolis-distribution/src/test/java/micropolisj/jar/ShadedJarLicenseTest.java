package micropolisj.jar;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import org.junit.jupiter.api.Test;

/** The player JAR carries the license and the notice of the game next to those of the libraries. */
class ShadedJarLicenseTest {

  @Test
  void carriesTheLicenseOfTheGame() throws IOException {
    assertThat(ShadedJar.text("META-INF/licenses/micropolis/LICENSE"))
        .contains("GNU GENERAL PUBLIC LICENSE");
  }

  @Test
  void carriesTheNoticeAboutTheOriginalGame() throws IOException {
    assertThat(ShadedJar.text("META-INF/licenses/micropolis/NOTICE")).contains("Electronic Arts");
  }

  @Test
  void carriesTheApacheLicenseOfTheComposeLibraries() throws IOException {
    assertThat(ShadedJar.text("META-INF/LICENSE")).contains("Apache License");
  }
}
