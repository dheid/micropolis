package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

/** A single sound that moves from one side to the other while it is heard. */
class AmbiencePassingTest {
  private static final int FRAMES = 1000;

  private final AmbienceMixer mixer = new AmbienceMixer();

  private float[] passFromLeftToRight() {
    float[] samples = new float[2 * FRAMES];
    Arrays.fill(samples, 1);
    mixer.playPassing(samples, 0.5, -0.5f, 0.5f);
    float[] block = new float[2 * FRAMES];
    mixer.addTo(/* warningHeard= */ false, block);
    return block;
  }

  @Test
  void startsOnTheLeft() {
    float[] block = passFromLeftToRight();

    assertThat(block[0]).isGreaterThan(2 * block[1]);
  }

  @Test
  void endsOnTheRight() {
    float[] block = passFromLeftToRight();

    assertThat(block[2 * FRAMES - 1]).isGreaterThan(2 * block[2 * FRAMES - 2]);
  }

  @Test
  void isHalfWayInTheMiddle() {
    float[] block = passFromLeftToRight();

    assertThat(block[FRAMES]).isCloseTo(block[FRAMES + 1], within(0.001f));
  }
}
