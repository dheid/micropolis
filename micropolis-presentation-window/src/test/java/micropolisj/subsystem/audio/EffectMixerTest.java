package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import micropolisj.foundation.audio.SoundFamily;
import org.junit.jupiter.api.Test;

/** Each sound of these tests is a constant level, so that the sum tells which of them play. */
class EffectMixerTest {
  private static final int LONG = 48_000;
  private static final float QUIET = 0.01f;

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
  void dropsABuildingSoundBeyondTheLimit() {
    fill(SoundFamily.BUILDING);
    add(SoundFamily.BUILDING, 0.5f);

    assertThat(level()).isCloseTo(12 * QUIET, within(1e-6));
  }

  @Test
  void playsAWarningInPlaceOfABuildingSound() {
    fill(SoundFamily.BUILDING);
    add(SoundFamily.WARNING, 0.3f);

    assertThat(level()).isCloseTo(11 * QUIET + 0.3, within(1e-6));
  }

  @Test
  void givesUpTheLeastImportantSoundForADisaster() {
    for (int i = 1; i < EffectMixer.LIMIT; i++) {
      add(SoundFamily.NEWS, QUIET);
    }
    add(SoundFamily.AMBIENCE, 0.5f);
    add(SoundFamily.DISASTER, QUIET);

    assertThat(level()).isCloseTo(12 * QUIET, within(1e-6));
  }

  @Test
  void neverDropsAWarningEvenAmongDisasters() {
    fill(SoundFamily.DISASTER);
    add(SoundFamily.WARNING, 0.3f);

    assertThat(level()).isCloseTo(11 * QUIET + 0.3, within(1e-6));
  }

  @Test
  void fadesTheReplacedSoundOutInsteadOfCuttingItOff() {
    add(SoundFamily.AMBIENCE, 0.5f);
    for (int i = 1; i < EffectMixer.LIMIT; i++) {
      add(SoundFamily.NEWS, QUIET);
    }
    add(SoundFamily.DISASTER, 0);
    float[] block = new float[2 * 960];
    mixer.mix(block);

    // half way through the fade of 20 ms half of its level is left
    assertThat((double) block[2 * 480]).isCloseTo(11 * QUIET + 0.25, within(1e-3));
  }

  @Test
  void hasFadedEverythingOutSoonAfterAllWereStopped() {
    add(SoundFamily.BUILDING, 0.5f);
    mixer.fadeOutAll();
    mixer.mix(new float[2 * 48 * 21]);

    assertThat(mixer.isEmpty()).isTrue();
  }

  @Test
  void doesNotClipTheSumOfLoudSounds() {
    add(SoundFamily.BUILDING, 0.9f);
    add(SoundFamily.BUILDING, 0.9f);

    assertThat(level()).isBetween(0.65, 0.66);
  }
}
