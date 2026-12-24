package micropolisj.foundation.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AmbientLoopTest {
  private static URL file() throws MalformedURLException {
    return URI.create("file:/birds.mp3").toURL();
  }

  @ParameterizedTest
  @ValueSource(floats = {0, 0.4f, 1})
  void takesALevelFromSilentToAsRecorded(float level) throws MalformedURLException {
    assertThat(new AmbientLoop(file(), level).level()).isEqualTo(level);
  }

  @ParameterizedTest
  @ValueSource(floats = {-0.1f, 1.1f, Float.NaN})
  void refusesALevelThatWouldBreakTheLoudness(float level) {
    assertThatThrownBy(() -> new AmbientLoop(file(), level))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
