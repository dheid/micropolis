package micropolisj.presentation.client.maplook.terrain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Which loops blend into their next image, and which image follows which. */
class FrameBlendTest {
  private static final int SMOKE_FIRST = 884;
  private static final int FIRE = 56;
  private static final int STADIUM_PLAYFIELD = 932;
  private static final int ROAD_WITH_CARS = 93;
  private static final int HOUSE = 300;

  @Test
  void blendsSmoke() {
    assertThat(FrameBlend.blends(SMOKE_FIRST)).isTrue();
  }

  @Test
  void blendsFire() {
    assertThat(FrameBlend.blends(FIRE)).isTrue();
  }

  @Test
  void leavesARoadWithCarsJumping() {
    assertThat(FrameBlend.blends(ROAD_WITH_CARS)).isFalse();
  }

  @Test
  void leavesTheMovingFiguresOfTheStadiumJumping() {
    assertThat(FrameBlend.blends(STADIUM_PLAYFIELD)).isFalse();
  }

  @Test
  void leavesAHouseAlone() {
    assertThat(FrameBlend.blends(HOUSE)).isFalse();
  }

  @Test
  void ignoresTheFlagsOfACell() {
    assertThat(FrameBlend.blends(SMOKE_FIRST | 0x8000)).isTrue();
  }
}
