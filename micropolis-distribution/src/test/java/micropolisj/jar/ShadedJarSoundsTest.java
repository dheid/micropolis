package micropolisj.jar;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import org.junit.jupiter.api.Test;

class ShadedJarSoundsTest {

  @Test
  void carriesTheFolderOfTheModernSounds() throws IOException {
    assertThat(ShadedJar.entryNames()).contains("sounds/modern/SOURCES.md");
  }
}
