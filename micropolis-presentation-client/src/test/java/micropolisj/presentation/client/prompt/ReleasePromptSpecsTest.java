package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

class ReleasePromptSpecsTest {

  private final ReleasePromptSpecs specs =
      new ReleasePromptSpecs(ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH));

  @Test
  void namesTheVersionOfTheNewRelease() {
    assertThat(specs.newRelease("2.10.0").message())
        .isEqualTo("Version 2.10.0 of Micropolis is available.");
  }

  @Test
  void offersToOpenTheReleasePageOrClose() {
    assertThat(specs.newRelease("2.10.0").buttons()).containsExactly("Open Release Page", "Close");
  }
}
