package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import micropolisj.foundation.audio.SoundFamily;
import org.junit.jupiter.api.Test;

/** The effects play beside the music on a line of their own, so their sum leaves it its room. */
class EffectMixerRoomTest {
  private final EffectMixer mixer = new EffectMixer();

  private double mixed(int sounds, float level) {
    float[] samples = new float[2];
    Arrays.fill(samples, level);
    for (int i = 0; i < sounds; i++) {
      mixer.add(samples, SoundFamily.DISASTER, 1, 0);
    }
    float[] block = new float[2];
    mixer.mix(block);
    return block[0];
  }

  @Test
  void neverPassesTheRoomOfTheEffects() {
    assertThat(mixed(EffectMixer.LIMIT, 0.9f)).isCloseTo(0.66, within(1e-6));
  }

  @Test
  void bendsWhatIsAboveHalfOfFullScale() {
    // 0.5 + 0.16 * tanh(0.1 / 0.16)
    assertThat(mixed(2, 0.3f)).isCloseTo(0.588_736, within(1e-5));
  }

  @Test
  void leavesASingleSoundUnchanged() {
    assertThat((float) mixed(1, 0.5f)).isEqualTo(0.5f);
  }
}
