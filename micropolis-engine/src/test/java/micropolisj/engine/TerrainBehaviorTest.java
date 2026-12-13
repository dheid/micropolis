package micropolisj.engine;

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

import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;

/** Characterization tests for the per-tile terrain behaviors (fire, flood, road, ...). */
class TerrainBehaviorTest {

  private static final int X = 50;
  private static final int Y = 50;
  private static final int MANY_TRIES = 20_000;

  private static void process(Micropolis city, TerrainKind kind, int times) {
    TerrainBehavior behavior = new TerrainBehavior(city, kind);
    for (int i = 0; i < times; i++) {
      behavior.processTile(X, Y);
    }
  }

  private static boolean isRubble(int tile) {
    return tile >= RUBBLE && tile < RUBBLE + 4;
  }

  @Test
  void fireIncrementsFirePopulationOncePerProcessedTile() {
    Micropolis city = TestTown.flatCity(1);
    city.setTile(X, Y, FIRE);

    process(city, TerrainKind.FIRE, 3);

    assertThat(city.getCensus().get(CensusCounter.FIRE)).isEqualTo(3);
  }

  @Test
  void fireEventuallyBurnsOutToRubble() {
    Micropolis city = TestTown.flatCity(2);
    city.setTile(X, Y, FIRE);

    process(city, TerrainKind.FIRE, MANY_TRIES);

    assertThat(isRubble(city.getTile(X, Y))).isTrue();
  }

  @Test
  void fireSpreadsToCombustibleNeighbours() {
    Micropolis city = TestTown.flatCity(3);
    city.setTile(X, Y, FIRE);
    city.setTile(X + 1, Y, WOODS);
    city.setTile(X - 1, Y, WOODS);
    city.setTile(X, Y + 1, WOODS);
    city.setTile(X, Y - 1, WOODS);

    TerrainBehavior behavior = new TerrainBehavior(city, TerrainKind.FIRE);
    for (int i = 0; i < MANY_TRIES; i++) {
      city.setTile(X, Y, FIRE);
      behavior.processTile(X, Y);
    }

    assertThat(TestTown.countTiles(city, FIRE, FIRE + 3)).isGreaterThan(1);
  }

  @Test
  void floodWithoutRemainingFloodCountDriesUpToDirt() {
    Micropolis city = TestTown.flatCity(4);
    city.setTile(X, Y, FLOOD);

    process(city, TerrainKind.FLOOD, MANY_TRIES);

    assertThat(city.getTile(X, Y)).isEqualTo(DIRT);
  }

  @Test
  void radioactiveTileEventuallyDecaysToDirt() {
    Micropolis city = TestTown.flatCity(5);
    city.setTile(X, Y, RADTILE);

    process(city, TerrainKind.RADIOACTIVE, 200_000);

    assertThat(city.getTile(X, Y)).isEqualTo(DIRT);
  }

  @Test
  void explosionTileBecomesRubble() {
    Micropolis city = TestTown.flatCity(6);

    process(city, TerrainKind.EXPLOSION, 1);

    assertThat(isRubble(city.getTile(X, Y))).isTrue();
  }

  @Test
  void roadsAreCountedInTheRoadTotal() {
    Micropolis city = TestTown.flatCity(7);
    city.setTile(X, Y, ROADS);
    city.getCounting().clear(CensusCounter.ROAD);

    process(city, TerrainKind.ROAD, 1);

    assertThat(city.getCensus().get(CensusCounter.ROAD)).isEqualTo(1);
  }

  @Test
  void closedBridgeWithoutBoatCountsExtraInTheRoadTotal() {
    Micropolis city = TestTown.flatCity(10);
    city.setTile(X, Y, HBRIDGE);
    city.getCounting().clear(CensusCounter.ROAD);

    process(city, TerrainKind.ROAD, 1);

    assertThat(city.getCensus().get(CensusCounter.ROAD)).isEqualTo(5);
  }

  @Test
  void closedBridgeWithoutBoatStaysClosed() {
    Micropolis city = TestTown.flatCity(11);
    city.setTile(X, Y, HBRIDGE);

    process(city, TerrainKind.ROAD, 1);

    assertThat(city.getTile(X, Y)).isEqualTo(HBRIDGE);
  }

  @Test
  void roadWithoutTrafficDropsFromHeavyToLightDensityTile() {
    Micropolis city = TestTown.flatCity(8);
    city.setTile(X, Y, HTRFBASE);

    process(city, TerrainKind.ROAD, 1);

    assertThat(city.getTile(X, Y)).isEqualTo(ROADBASE);
  }

  @Test
  void railsAreCountedInTheRailTotal() {
    Micropolis city = TestTown.flatCity(9);
    city.setTile(X, Y, TileConstants.RAILBASE);
    city.getCounting().clear(CensusCounter.RAIL);

    process(city, TerrainKind.RAIL, 1);

    assertThat(city.getCensus().get(CensusCounter.RAIL)).isEqualTo(1);
  }
}
