package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.PWRBIT;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TripTilesRoadChangeTest {

  @Test
  void aNewRoadChangesTheRoads() {
    assertThat(TripTiles.isRoadChange(RUBBLE, ROADS)).isTrue();
  }

  @Test
  void aRemovedRoadChangesTheRoads() {
    assertThat(TripTiles.isRoadChange(ROADS, RUBBLE)).isTrue();
  }

  @Test
  void aLevelCrossingMadeOfARailChangesTheRoads() {
    assertThat(TripTiles.isRoadChange(LHRAIL, HRAILROAD)).isTrue();
  }

  @Test
  void anotherLookOfARoadChangesNoRoad() {
    assertThat(TripTiles.isRoadChange(ROADS, (ROADS + 16) | PWRBIT)).isFalse();
  }

  @Test
  void aWidenedRoadStaysARoad() {
    assertThat(TripTiles.isRoadChange(ROADS, WIDE_ROADS)).isFalse();
  }
}
