package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import org.junit.jupiter.api.Test;

/** How far a tile blends toward the next image of its loop during a step. */
class FrameBlendShareTest {
  private static final int STEP = 100;

  @Test
  void startsWithNothingOfTheNextImage() {
    assertThat(FrameBlend.share(0, STEP)).isZero();
  }

  @Test
  void endsWithTheNextImage() {
    assertThat(FrameBlend.share(STEP, STEP)).isEqualTo(1.0);
  }

  @Test
  void isHalfwayAtHalfTheStep() {
    assertThat(FrameBlend.share(STEP / 2, STEP)).isEqualTo(0.5, offset(1e-9));
  }

  @Test
  void easesTheStartOfTheStep() {
    assertThat(FrameBlend.share(STEP / 4, STEP)).isEqualTo(0.156_25, offset(1e-9));
  }

  @Test
  void staysAtTheNextImageWhenTheStepIsLate() {
    assertThat(FrameBlend.share(3 * STEP, STEP)).isEqualTo(1.0);
  }

  @Test
  void blendsNothingWithoutAKnownStep() {
    assertThat(FrameBlend.share(STEP, 0)).isZero();
  }
}
