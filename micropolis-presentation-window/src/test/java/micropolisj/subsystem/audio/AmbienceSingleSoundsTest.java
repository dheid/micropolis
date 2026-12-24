package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** How single sounds and loops share one loudness; each one is a constant level. */
class AmbienceSingleSoundsTest {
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

  private static float[] single(float sample) {
    float[] samples = new float[2 * SECOND];
    Arrays.fill(samples, sample);
    return samples;
  }

  @Test
  void letsTheLoopsStepBackBySixDecibelsUnderSingleSounds() {
    playLoop();
    mixer.playOnce(single(0), 1, 0);

    assertThat(levelAfter(SECOND / 2)).isCloseTo(0.5, within(0.001));
  }

  @Test
  void letsTheLoopsComeBackAfterASingleSound() {
    playLoop();
    mixer.playOnce(single(0), 1, 0);
    mix(SECOND + 1);
    mix(1);

    assertThat(levelAfter(SECOND * 3 / 2)).isCloseTo(1, within(0.001));
  }

  @Test
  void leavesOutASingleSoundThatTheOthersLeaveNoPower() {
    mixer.playOnce(single(0.1f), 1, 0);
    mixer.playOnce(single(0.1f), 1, 0);

    // the square root of the three quarters that single sounds share
    assertThat(levelAfter(1)).isCloseTo(0.0866, within(0.0001));
  }

  @Test
  void fadesOutSingleSoundsToo() {
    mixer.playOnce(single(1), 1, 0);
    mixer.fadeOut(FADE);
    mix(FADE);

    assertThat(mixer.isEmpty()).isTrue();
  }
}
