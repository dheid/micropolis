package micropolisj.subsystem.audio.sample;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.io.IOException;
import org.junit.jupiter.api.Test;

/** {@code effect.mp3} is a cosine of three seconds at half of full scale. */
class Mp3EffectTest {

  private static float[] decoded() throws IOException {
    return Mp3Effect.decode(Tones.url("effect.mp3"));
  }

  @Test
  void decodesTheWholeSound() throws IOException {
    // MP3 fills its last frame and the one after it with silence
    assertThat(decoded().length / StereoAudio.CHANNELS).isBetween(144_000, 144_000 + 2 * 1152);
  }

  @Test
  void isHeardFromItsFirstSampleOn() throws IOException {
    // the encoder rounds off the abrupt start, but no silence comes before it
    assertThat(decoded()[0]).isGreaterThan(0.2f);
  }

  @Test
  void leavesOutExactlyTheDelayOfTheEncoding() throws IOException {
    // a quarter period after half a second the cosine crosses zero, where each sample that is left
    // out too many or too few changes the value by 0.03
    assertThat(decoded()[24_027 * StereoAudio.CHANNELS]).isCloseTo(0.008f, within(0.03f));
  }

  @Test
  void refusesAFileThatIsNoMp3() {
    assertThatThrownBy(() -> Mp3Effect.decode(Tones.url("generate-tones.sh")))
        .isInstanceOf(IOException.class);
  }
}
