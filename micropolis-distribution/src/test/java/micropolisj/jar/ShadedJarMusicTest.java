package micropolisj.jar;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The player JAR carries the music, which no module needs to compile or to pass its tests. */
class ShadedJarMusicTest {

  @ParameterizedTest
  @ValueSource(strings = {"start", "classic-1", "metropolis-night", "disaster-fire"})
  void carriesThePiece(String piece) throws IOException {
    assertThat(ShadedJar.entryNames()).contains("music/" + piece + ".mp3");
  }
}
