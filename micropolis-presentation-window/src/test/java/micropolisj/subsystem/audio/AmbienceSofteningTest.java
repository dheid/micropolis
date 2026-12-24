package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import java.util.Map;
import micropolisj.foundation.audio.SoundFamily;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** How the ambience, a loop at a tenth of full scale, fits in with a dialog and the effects. */
class AmbienceSofteningTest {
  private static final double LOOP = 0.1;
  private static final int MILLIS = 48;

  private final EffectMixer mixer = new EffectMixer();

  @BeforeEach
  void playALoop() {
    short[] samples = new short[2];
    Arrays.fill(samples, (short) Math.round(LOOP * Short.MAX_VALUE));
    mixer.getAmbience().start("loop", samples);
    mixer.getAmbience().fadeLoops(Map.of("loop", 1f), 1);
    levelAfter(10);
  }

  private void silentSound(SoundFamily family, int millis) {
    mixer.add(new float[2 * millis * MILLIS], family, 1, 0);
  }

  private double levelAfter(int millis) {
    float[] block = new float[2 * MILLIS];
    for (int i = 0; i < millis; i++) {
      mixer.mix(block);
    }
    return block[0];
  }

  @Test
  void doesNotAddUpAWarningAndADialog() {
    mixer.getAmbience().setSoftened(0.63);
    silentSound(SoundFamily.WARNING, 1000);

    assertThat(levelAfter(202)).isCloseTo(0.0398, within(1e-4));
  }

  @Test
  void isSoftenedAsLongAsItIsAskedFor() {
    mixer.getAmbience().setSoftened(0.63);

    assertThat(levelAfter(202)).isCloseTo(0.063, within(1e-4));
  }

  @Test
  void sharesTheRoomOfTheEffects() {
    float[] loud = new float[2000];
    Arrays.fill(loud, 0.9f);
    mixer.add(loud, SoundFamily.BUILDING, 1, 0);

    assertThat(levelAfter(1)).isBetween(0.62, 0.66);
  }
}
