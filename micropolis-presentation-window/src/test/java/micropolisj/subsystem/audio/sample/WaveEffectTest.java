package micropolisj.subsystem.audio.sample;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.URL;
import org.junit.jupiter.api.Test;

class WaveEffectTest {

  private static URL sound(String name) {
    return checkNotNull(WaveEffectTest.class.getResource(name), name);
  }

  @Test
  void bringsAMonoSoundOfAnotherRateToTheRateOfTheMixer() throws IOException {
    // 0.15 s at 22050 Hz
    assertThat(WaveEffect.decode(sound("/sounds/bop.wav")).length / 2).isBetween(7000, 7400);
  }

  @Test
  void decodesMuLaw() throws IOException {
    assertThat(WaveEffect.decode(sound("/sounds/honkhonk-hi.wav"))).isNotEmpty();
  }

  @Test
  void refusesAFileThatIsNoSound() {
    assertThatThrownBy(() -> WaveEffect.decode(sound("/micropolism-16.png")))
        .isInstanceOf(IOException.class);
  }
}
