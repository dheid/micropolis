package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Each sound of these tests is a constant level, so that the sum tells how loud each one is. */
class AmbienceMixerTest {
  private static final String LOOP = "loop";
  private static final int SECOND = 48_000;
  private static final int FADE = 480;

  private final AmbienceMixer mixer = new AmbienceMixer();

  private void playLoop() {
    short[] samples = new short[200];
    Arrays.fill(samples, Short.MAX_VALUE);
    mixer.start(LOOP, samples);
    mixer.fadeLoops(Map.of(LOOP, 1f), FADE);
  }

  private float[] mix(int frames) {
    float[] block = new float[2 * frames];
    mixer.addTo(/* warningHeard= */ false, block);
    return block;
  }

  private double levelAfter(int frames) {
    return mix(frames)[2 * frames - 1];
  }

  @Test
  void fadesALoopIn() {
    playLoop();

    assertThat(levelAfter(FADE / 2)).isCloseTo(0.5, within(0.01));
  }

  @Test
  void repeatsALoopWithoutAGap() {
    mixer.start(LOOP, (short) 3277, (short) 3277, (short) 6554, (short) 6554);
    mixer.fadeLoops(Map.of(LOOP, 1f), 1);
    mix(4);

    assertThat(mix(4))
        .containsExactly(
            new float[] {0.1f, 0.1f, 0.2f, 0.2f, 0.1f, 0.1f, 0.2f, 0.2f}, within(1e-4f));
  }

  @Test
  void dropsALoopThatIsFadedOut() {
    playLoop();
    mix(FADE);
    mixer.fadeLoops(Map.of(), FADE);
    mix(FADE);

    assertThat(mixer.isEmpty()).isTrue();
  }

  @Test
  void letsALoopComeBackWhileItFadesOut() {
    playLoop();
    mix(FADE);
    mixer.fadeLoops(Map.of(), FADE);
    mix(FADE / 2);
    mixer.fadeLoops(Map.of(LOOP, 1f), FADE);

    assertThat(levelAfter(FADE)).isCloseTo(1, within(0.001));
  }

  @Test
  void playsAtTheVolumeOfThePlayer() {
    playLoop();
    mixer.setVolume(0.25);

    assertThat(levelAfter(SECOND)).isCloseTo(0.25, within(0.001));
  }
}
