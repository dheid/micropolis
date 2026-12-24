package micropolisj.foundation.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.io.IOException;
import java.net.URI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SoundCueTest {

  @Test
  void carriesTheFamilyThatItWasGiven() throws IOException {
    SoundCue cue = new SoundCue(URI.create("file:/bop.wav").toURL(), SoundFamily.NEWS, 1);

    assertThat(cue.family()).isEqualTo(SoundFamily.NEWS);
  }

  @ParameterizedTest
  @ValueSource(floats = {-0.1f, 1.1f, Float.NaN})
  void rejectsALevelOutsideZeroToOne(float level) {
    assertThatIllegalArgumentException()
        .isThrownBy(
            () -> new SoundCue(URI.create("file:/bop.wav").toURL(), SoundFamily.NEWS, level));
  }
}
