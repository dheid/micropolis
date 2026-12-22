package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.LASTRAIL;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.POWERBASE;
import static micropolisj.foundation.map.TileConstants.RAILHPOWERV;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.TRAIN_STATION;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class TripTilesTest {

  private static final int TILES = 1024;

  @Test
  void tripsTakeTheRoadsAndRails() {
    assertThat(IntStream.range(0, TILES).filter(TripTiles::isPassable).toArray())
        .containsExactly(
            IntStream.rangeClosed(ROADBASE, LASTRAIL)
                .filter(tile -> tile < POWERBASE || tile >= RAILHPOWERV)
                .toArray());
  }

  @Test
  void aNewRoadIsAGain() {
    assertThat(TripTiles.isGain(RUBBLE, ROADS)).isTrue();
  }

  @Test
  void anotherLookOfTheSameRoadIsNoGain() {
    assertThat(TripTiles.isGain(ROADS, ROADS + 16)).isFalse();
  }

  @Test
  void aRoadTurnedIntoARailIsAGain() {
    assertThat(TripTiles.isGain(ROADS, LHRAIL)).isTrue();
  }

  @Test
  void aRoadTurnedIntoAWideRoadIsAGain() {
    assertThat(TripTiles.isGain(ROADS, WIDE_ROADS)).isTrue();
  }

  @Test
  void aRemovedRoadIsNoGain() {
    assertThat(TripTiles.isGain(ROADS, RUBBLE)).isFalse();
  }

  @Test
  void aNewStationIsAGain() {
    assertThat(TripTiles.isGain(RUBBLE, TRAIN_STATION)).isTrue();
  }

  /** A road for cars there, which a rail is not. */
  @Test
  void aRailTurnedIntoALevelCrossingIsAGain() {
    assertThat(TripTiles.isGain(LHRAIL, HRAILROAD)).isTrue();
  }

  @Test
  void aNewDestinationIsAGain() {
    assertThat(TripTiles.isGain(RUBBLE, COMBASE)).isTrue();
  }
}
