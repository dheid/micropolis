package micropolisj.presentation.client.minimap;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FrameGlideTest {
  private static final ViewFrame OLD = new ViewFrame(10, 20, 30, 40);
  private static final ViewFrame NEW = new ViewFrame(50, 60, 30, 40);

  @Test
  void startsAtTheOldPlace() {
    assertThat(FrameGlide.between(OLD, NEW, 0)).isEqualTo(OLD);
  }

  @Test
  void arrivesAtTheNewPlaceAfterTheGlide() {
    assertThat(FrameGlide.between(OLD, NEW, FrameGlide.GLIDE_MILLIS)).isEqualTo(NEW);
  }

  @Test
  void staysAtTheNewPlaceAfterwards() {
    assertThat(FrameGlide.between(OLD, NEW, FrameGlide.GLIDE_MILLIS * 10)).isEqualTo(NEW);
  }

  @Test
  void easesOutSoThatItIsMoreThanHalfWayAtHalfTime() {
    assertThat(FrameGlide.between(OLD, NEW, FrameGlide.GLIDE_MILLIS / 2).x()).isGreaterThan(30);
  }

  @Test
  void isNotAtTheTargetBeforeTheEnd() {
    assertThat(FrameGlide.between(OLD, NEW, FrameGlide.GLIDE_MILLIS - 1).x()).isLessThan(50);
  }

  @Test
  void glidesForOneHundredFiftyMilliseconds() {
    assertThat(FrameGlide.GLIDE_MILLIS).isEqualTo(150);
  }
}
