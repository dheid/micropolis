package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import micropolisj.foundation.audio.SoundFamily;
import org.junit.jupiter.api.Test;

/** A musical signal is heard to its end, because the music is lowered for it. */
class EffectMixerSignalTest {
  private static final int LONG = 48_000;
  private static final float QUIET = 0.01f;
  private static final float SIGNAL = 0.3f;

  private final EffectMixer mixer = new EffectMixer();

  private void add(SoundFamily family, float level) {
    float[] samples = new float[LONG * 2];
    Arrays.fill(samples, level);
    mixer.add(samples, family, 1, 0);
  }

  private void fill(SoundFamily family) {
    for (int i = 0; i < EffectMixer.LIMIT; i++) {
      add(family, QUIET);
    }
  }

  /** The level after the next half second, when every fade is over. */
  private double level() {
    float[] block = new float[LONG];
    mixer.mix(block);
    return block[block.length - 1];
  }

  @Test
  void playsHoweverManySoundsPlay() {
    fill(SoundFamily.NEWS);
    add(SoundFamily.SIGNAL, SIGNAL);

    assertThat(level()).isCloseTo(11 * QUIET + SIGNAL, within(1e-6));
  }

  @Test
  void isNotCutOffByDisasters() {
    add(SoundFamily.SIGNAL, SIGNAL);
    fill(SoundFamily.DISASTER);

    assertThat(level()).isCloseTo(11 * QUIET + SIGNAL, within(1e-6));
  }
}
