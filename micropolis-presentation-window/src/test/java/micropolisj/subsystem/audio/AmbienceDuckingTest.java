package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import java.util.Map;
import micropolisj.foundation.audio.SoundFamily;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** How the ambience, here a loop at a tenth of full scale, steps back for what matters more. */
class AmbienceDuckingTest {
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
  void goesDownByEightDecibelsUnderAWarningWithinAFifthOfASecond() {
    silentSound(SoundFamily.WARNING, 1000);

    assertThat(levelAfter(202)).isCloseTo(0.0398, within(1e-4));
  }

  @Test
  void goesDownUnderADisaster() {
    silentSound(SoundFamily.DISASTER, 1000);

    assertThat(levelAfter(202)).isCloseTo(0.0398, within(1e-4));
  }

  @Test
  void goesDownUnderAMusicalSignalAsTheMusicDoes() {
    silentSound(SoundFamily.SIGNAL, 1000);

    assertThat(levelAfter(202)).isCloseTo(0.0398, within(1e-4));
  }

  @Test
  void staysAsItIsUnderABuildingSound() {
    silentSound(SoundFamily.BUILDING, 1000);

    assertThat(levelAfter(202)).isCloseTo(LOOP, within(1e-4));
  }

  @Test
  void isStillOnItsWayBackASecondAfterTheWarning() {
    silentSound(SoundFamily.WARNING, 500);
    levelAfter(501);

    assertThat(levelAfter(750)).isCloseTo(0.07, within(0.001));
  }

  @Test
  void isBackWithinOneAndAHalfSeconds() {
    silentSound(SoundFamily.WARNING, 500);
    levelAfter(501);

    assertThat(levelAfter(1501)).isCloseTo(LOOP, within(1e-4));
  }
}
