package micropolisj.engine.building;

import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.FIRE;
import static micropolisj.engine.map.TileConstants.FLOOD;
import static micropolisj.engine.map.TileConstants.HBRIDGE;
import static micropolisj.engine.map.TileConstants.HTRFBASE;
import static micropolisj.engine.map.TileConstants.RADTILE;
import static micropolisj.engine.map.TileConstants.ROADBASE;
import static micropolisj.engine.map.TileConstants.ROADS;
import static micropolisj.engine.map.TileConstants.RUBBLE;
import static micropolisj.engine.map.TileConstants.WOODS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.CensusCounter;
import micropolisj.engine.CityParts;
import micropolisj.engine.TestTown;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;

/** Characterization tests for the per-tile terrain behaviors (fire, flood, road, ...). */
class TerrainBehaviorTest {

  private static final int X = 50;
  private static final int Y = 50;
  private static final int MANY_TRIES = 20_000;

  private static void process(CityParts parts, TerrainKind kind, int times) {
    TerrainBehavior behavior = new TerrainBehavior(parts, kind);
    for (int i = 0; i < times; i++) {
      behavior.processTile(X, Y);
    }
  }

  private static boolean isRubble(int tile) {
    return tile >= RUBBLE && tile < RUBBLE + 4;
  }

  @Test
  void fireIncrementsFirePopulationOncePerProcessedTile() {
    CityParts parts = TestTown.flatParts(1);
    parts.getMap().setTile(X, Y, FIRE);

    process(parts, TerrainKind.FIRE, 3);

    assertThat(parts.getCensus().get(CensusCounter.FIRE)).isEqualTo(3);
  }

  @Test
  void fireEventuallyBurnsOutToRubble() {
    CityParts parts = TestTown.flatParts(2);
    parts.getMap().setTile(X, Y, FIRE);

    process(parts, TerrainKind.FIRE, MANY_TRIES);

    assertThat(isRubble(parts.getMap().getTile(X, Y))).isTrue();
  }

  @Test
  void fireSpreadsToCombustibleNeighbours() {
    CityParts parts = TestTown.flatParts(3);
    parts.getMap().setTile(X, Y, FIRE);
    parts.getMap().setTile(X + 1, Y, WOODS);
    parts.getMap().setTile(X - 1, Y, WOODS);
    parts.getMap().setTile(X, Y + 1, WOODS);
    parts.getMap().setTile(X, Y - 1, WOODS);

    TerrainBehavior behavior = new TerrainBehavior(parts, TerrainKind.FIRE);
    for (int i = 0; i < MANY_TRIES; i++) {
      parts.getMap().setTile(X, Y, FIRE);
      behavior.processTile(X, Y);
    }

    assertThat(TestTown.countTiles(parts.getMap().getTiles(), FIRE, FIRE + 3)).isGreaterThan(1);
  }

  @Test
  void floodWithoutRemainingFloodCountDriesUpToDirt() {
    CityParts parts = TestTown.flatParts(4);
    parts.getMap().setTile(X, Y, FLOOD);

    process(parts, TerrainKind.FLOOD, MANY_TRIES);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(DIRT);
  }

  @Test
  void radioactiveTileEventuallyDecaysToDirt() {
    CityParts parts = TestTown.flatParts(5);
    parts.getMap().setTile(X, Y, RADTILE);

    process(parts, TerrainKind.RADIOACTIVE, 200_000);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(DIRT);
  }

  @Test
  void explosionTileBecomesRubble() {
    CityParts parts = TestTown.flatParts(6);

    process(parts, TerrainKind.EXPLOSION, 1);

    assertThat(isRubble(parts.getMap().getTile(X, Y))).isTrue();
  }

  @Test
  void roadsAreCountedInTheRoadTotal() {
    CityParts parts = TestTown.flatParts(7);
    parts.getMap().setTile(X, Y, ROADS);
    parts.getCensus().clear(CensusCounter.ROAD);

    process(parts, TerrainKind.ROAD, 1);

    assertThat(parts.getCensus().get(CensusCounter.ROAD)).isEqualTo(1);
  }

  @Test
  void closedBridgeWithoutBoatCountsExtraInTheRoadTotal() {
    CityParts parts = TestTown.flatParts(10);
    parts.getMap().setTile(X, Y, HBRIDGE);
    parts.getCensus().clear(CensusCounter.ROAD);

    process(parts, TerrainKind.ROAD, 1);

    assertThat(parts.getCensus().get(CensusCounter.ROAD)).isEqualTo(5);
  }

  @Test
  void closedBridgeWithoutBoatStaysClosed() {
    CityParts parts = TestTown.flatParts(11);
    parts.getMap().setTile(X, Y, HBRIDGE);

    process(parts, TerrainKind.ROAD, 1);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(HBRIDGE);
  }

  @Test
  void roadWithoutTrafficDropsFromHeavyToLightDensityTile() {
    CityParts parts = TestTown.flatParts(8);
    parts.getMap().setTile(X, Y, HTRFBASE);

    process(parts, TerrainKind.ROAD, 1);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(ROADBASE);
  }

  @Test
  void railsAreCountedInTheRailTotal() {
    CityParts parts = TestTown.flatParts(9);
    parts.getMap().setTile(X, Y, TileConstants.RAILBASE);
    parts.getCensus().clear(CensusCounter.RAIL);

    process(parts, TerrainKind.RAIL, 1);

    assertThat(parts.getCensus().get(CensusCounter.RAIL)).isEqualTo(1);
  }
}
