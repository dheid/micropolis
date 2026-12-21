package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.HPOWER;
import static micropolisj.foundation.map.TileConstants.HRAIL;
import static micropolisj.foundation.map.TileConstants.INTERSECTION;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TileHeightsGroundTest {
  @Test
  void leavesLandAtTheGround() {
    assertThat(TileHeights.heightOf(DIRT)).isZero();
  }

  @Test
  void leavesWaterAtTheGround() {
    assertThat(TileHeights.heightOf(RIVER)).isZero();
  }

  @Test
  void leavesARoadAtTheGround() {
    assertThat(TileHeights.heightOf(ROADS)).isZero();
  }

  @Test
  void leavesAnIntersectionAtTheGround() {
    assertThat(TileHeights.heightOf(INTERSECTION)).isZero();
  }

  @Test
  void leavesAWireAtTheGround() {
    assertThat(TileHeights.heightOf(HPOWER)).isZero();
  }

  @Test
  void leavesARailAtTheGround() {
    assertThat(TileHeights.heightOf(HRAIL)).isZero();
  }

  @Test
  void leavesRubbleAtTheGround() {
    assertThat(TileHeights.heightOf(RUBBLE)).isZero();
  }

  @Test
  void leavesAFireAtTheGround() {
    assertThat(TileHeights.heightOf(FIRE)).isZero();
  }

  @Test
  void leavesAnEmptyZoneAtTheGround() {
    assertThat(TileHeights.heightOf(RESCLR)).isZero();
  }

  @Test
  void leavesAnEmptyCommercialZoneAtTheGround() {
    assertThat(TileHeights.heightOf(COMCLR)).isZero();
  }
}
