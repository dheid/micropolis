package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import micropolisj.foundation.audio.SoundFamily;
import org.junit.jupiter.api.Test;

class EffectMixerLevelTest {
  private final EffectMixer mixer = new EffectMixer();

  @Test
  void playsEachSoundAtItsLevel() {
    float[] samples = new float[8];
    Arrays.fill(samples, 0.5f);
    mixer.add(samples, SoundFamily.BUILDING, 0.5f, 0);
    mixer.add(samples, SoundFamily.BUILDING, 0.25f, 0);
    float[] block = new float[8];
    mixer.mix(block);

    assertThat((double) block[0]).isCloseTo(0.375, within(1e-6));
  }
}
