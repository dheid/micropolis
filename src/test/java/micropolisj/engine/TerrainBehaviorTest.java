package micropolisj.engine;

import static micropolisj.engine.TileConstants.DIRT;
import static micropolisj.engine.TileConstants.FIRE;
import static micropolisj.engine.TileConstants.FLOOD;
import static micropolisj.engine.TileConstants.HBRIDGE;
import static micropolisj.engine.TileConstants.HTRFBASE;
import static micropolisj.engine.TileConstants.RADTILE;
import static micropolisj.engine.TileConstants.ROADBASE;
import static micropolisj.engine.TileConstants.ROADS;
import static micropolisj.engine.TileConstants.RUBBLE;
import static micropolisj.engine.TileConstants.WOODS;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Characterization tests for the per-tile terrain behaviors (fire, flood, road, ...). */
class TerrainBehaviorTest {

  private static final int X = 50;
  private static final int Y = 50;
  private static final int MANY_TRIES = 20_000;

  private static void process(Micropolis city, TerrainBehavior.B kind, int times) {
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
    city.setTile(X, Y, (char) FIRE);

    process(city, TerrainBehavior.B.FIRE, 3);

    assertThat(city.getFirePop()).isEqualTo(3);
  }

  @Test
  void fireEventuallyBurnsOutToRubble() {
    Micropolis city = TestTown.flatCity(2);
    city.setTile(X, Y, (char) FIRE);

    process(city, TerrainBehavior.B.FIRE, MANY_TRIES);

    assertThat(isRubble(city.getTile(X, Y))).isTrue();
  }

  @Test
  void fireSpreadsToCombustibleNeighbours() {
    Micropolis city = TestTown.flatCity(3);
    city.setTile(X, Y, (char) FIRE);
    city.setTile(X + 1, Y, (char) WOODS);
    city.setTile(X - 1, Y, (char) WOODS);
    city.setTile(X, Y + 1, (char) WOODS);
    city.setTile(X, Y - 1, (char) WOODS);

    TerrainBehavior behavior = new TerrainBehavior(city, TerrainBehavior.B.FIRE);
    for (int i = 0; i < MANY_TRIES; i++) {
      city.setTile(X, Y, (char) FIRE);
      behavior.processTile(X, Y);
    }

    assertThat(TestTown.countTiles(city, FIRE, FIRE + 3)).isGreaterThan(1);
  }

  @Test
  void floodWithoutRemainingFloodCountDriesUpToDirt() {
    Micropolis city = TestTown.flatCity(4);
    city.setTile(X, Y, (char) FLOOD);

    process(city, TerrainBehavior.B.FLOOD, MANY_TRIES);

    assertThat(city.getTile(X, Y)).isEqualTo((char) DIRT);
  }

  @Test
  void radioactiveTileEventuallyDecaysToDirt() {
    Micropolis city = TestTown.flatCity(5);
    city.setTile(X, Y, RADTILE);

    process(city, TerrainBehavior.B.RADIOACTIVE, 200_000);

    assertThat(city.getTile(X, Y)).isEqualTo((char) DIRT);
  }

  @Test
  void explosionTileBecomesRubble() {
    Micropolis city = TestTown.flatCity(6);

    process(city, TerrainBehavior.B.EXPLOSION, 1);

    assertThat(isRubble(city.getTile(X, Y))).isTrue();
  }

  @Test
  void roadsAreCountedInTheRoadTotal() {
    Micropolis city = TestTown.flatCity(7);
    city.setTile(X, Y, ROADS);
    city.setRoadTotal(0);

    process(city, TerrainBehavior.B.ROAD, 1);

    assertThat(city.getRoadTotal()).isEqualTo(1);
  }

  @Test
  void closedBridgeWithoutBoatCountsExtraInTheRoadTotal() {
    Micropolis city = TestTown.flatCity(10);
    city.setTile(X, Y, HBRIDGE);
    city.setRoadTotal(0);

    process(city, TerrainBehavior.B.ROAD, 1);

    assertThat(city.getRoadTotal()).isEqualTo(5);
  }

  @Test
  void closedBridgeWithoutBoatStaysClosed() {
    Micropolis city = TestTown.flatCity(11);
    city.setTile(X, Y, HBRIDGE);

    process(city, TerrainBehavior.B.ROAD, 1);

    assertThat(city.getTile(X, Y)).isEqualTo(HBRIDGE);
  }

  @Test
  void roadWithoutTrafficDropsFromHeavyToLightDensityTile() {
    Micropolis city = TestTown.flatCity(8);
    city.setTile(X, Y, (char) HTRFBASE);

    process(city, TerrainBehavior.B.ROAD, 1);

    assertThat(city.getTile(X, Y)).isEqualTo((char) ROADBASE);
  }

  @Test
  void railsAreCountedInTheRailTotal() {
    Micropolis city = TestTown.flatCity(9);
    city.setTile(X, Y, (char) TileConstants.RAILBASE);
    city.setRailTotal(0);

    process(city, TerrainBehavior.B.RAIL, 1);

    assertThat(city.getRailTotal()).isEqualTo(1);
  }
}
