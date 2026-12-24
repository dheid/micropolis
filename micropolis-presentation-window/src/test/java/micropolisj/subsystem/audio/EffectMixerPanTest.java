package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import micropolisj.foundation.audio.SoundFamily;
import org.junit.jupiter.api.Test;

class EffectMixerPanTest {
  private static final float LEVEL = 0.25f;

  private final EffectMixer mixer = new EffectMixer();

  /** The first frame of a sound that is as loud on both channels, played with that pan. */
  private float[] played(float pan) {
    float[] samples = new float[8];
    Arrays.fill(samples, LEVEL);
    mixer.add(samples, SoundFamily.BUILDING, 1, pan);
    float[] block = new float[8];
    mixer.mix(block);
    return Arrays.copyOf(block, 2);
  }

  @Test
  void leavesACentredSoundAsItIs() {
    assertThat(played(0)).containsExactly(LEVEL, LEVEL);
  }

  @Test
  void makesASoundOnTheRightLouderThereThanOnTheLeft() {
    float[] frame = played(0.7f);

    assertThat(frame[1]).isGreaterThan(frame[0]);
  }

  @Test
  void keepsThePowerOfASoundThatMoves() {
    float[] frame = played(-0.7f);

    assertThat((double) frame[0] * frame[0] + frame[1] * frame[1])
        .isCloseTo(2 * LEVEL * LEVEL, within(1e-6));
  }
}
