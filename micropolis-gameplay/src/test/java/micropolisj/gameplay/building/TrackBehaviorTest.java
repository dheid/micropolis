package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.HBRIDGE;
import static micropolisj.foundation.map.TileConstants.HTRFBASE;
import static micropolisj.foundation.map.TileConstants.ROADBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** Characterization tests for the road, bridge and rail tiles. */
class TrackBehaviorTest {

  private static final int X = 50;
  private static final int Y = 50;

  private static void process(CityParts parts, TerrainKind kind) {
    new TerrainBehavior(parts, kind).processTile(X, Y);
  }

  @Test
  void roadsAreCountedInTheRoadTotal() {
    CityParts parts = TownFixture.flatParts(7);
    parts.getMap().setTile(X, Y, ROADS);
    parts.getCensus().clear(CensusCounter.ROAD);

    process(parts, TerrainKind.ROAD);

    assertThat(parts.getCensus().get(CensusCounter.ROAD)).isEqualTo(1);
  }

  @Test
  void closedBridgeWithoutBoatCountsExtraInTheRoadTotal() {
    CityParts parts = TownFixture.flatParts(10);
    parts.getMap().setTile(X, Y, HBRIDGE);
    parts.getCensus().clear(CensusCounter.ROAD);

    process(parts, TerrainKind.ROAD);

    assertThat(parts.getCensus().get(CensusCounter.ROAD)).isEqualTo(5);
  }

  @Test
  void closedBridgeWithoutBoatStaysClosed() {
    CityParts parts = TownFixture.flatParts(11);
    parts.getMap().setTile(X, Y, HBRIDGE);

    process(parts, TerrainKind.ROAD);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(HBRIDGE);
  }

  @Test
  void roadWithoutTrafficDropsFromHeavyToLightDensityTile() {
    CityParts parts = TownFixture.flatParts(8);
    parts.getMap().setTile(X, Y, HTRFBASE);

    process(parts, TerrainKind.ROAD);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(ROADBASE);
  }

  @Test
  void railsAreCountedInTheRailTotal() {
    CityParts parts = TownFixture.flatParts(9);
    parts.getMap().setTile(X, Y, TileConstants.RAILBASE);
    parts.getCensus().clear(CensusCounter.RAIL);

    process(parts, TerrainKind.RAIL);

    assertThat(parts.getCensus().get(CensusCounter.RAIL)).isEqualTo(1);
  }
}
