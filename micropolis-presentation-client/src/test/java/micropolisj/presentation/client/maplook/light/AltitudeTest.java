package micropolisj.presentation.client.maplook.light;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class AltitudeTest {
  private static final float TOLERANCE = 1e-5f;

  @Test
  void aTileOfSixteenPixelsIsSeenFromTheGround() {
    assertThat(Altitude.strengthOf(16f)).isZero();
  }

  @Test
  void aLargerTileIsSeenFromTheGroundToo() {
    assertThat(Altitude.strengthOf(48f)).isZero();
  }

  @Test
  void aTileOfFourPixelsIsSeenFromTheHighestPoint() {
    assertThat(Altitude.strengthOf(4f)).isEqualTo(1f);
  }

  @Test
  void aSmallerTileIsSeenFromTheHighestPointToo() {
    assertThat(Altitude.strengthOf(1f)).isEqualTo(1f);
  }

  @Test
  void aTileOfTenPixelsIsHalfWayUp() {
    assertThat(Altitude.strengthOf(10f)).isCloseTo(0.5f, within(TOLERANCE));
  }

  @Test
  void theCloudsMoveThirtyPercentFasterThanTheMap() {
    assertThat(Altitude.parallaxShiftTiles(10f)).isCloseTo(3f, within(TOLERANCE));
  }

  @Test
  void aCloudMovesByThirteenTilesWhenTheMapMovesByTen() {
    assertThat(10f + Altitude.parallaxShiftTiles(10f)).isCloseTo(13f, within(TOLERANCE));
  }
}
