package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.FLOOD;
import static micropolisj.foundation.map.TileConstants.RADTILE;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.WOODS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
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
    CityParts parts = TownFixture.flatParts(1);
    parts.getMap().setTile(X, Y, FIRE);

    process(parts, TerrainKind.FIRE, 3);

    assertThat(parts.getCensus().get(CensusCounter.FIRE)).isEqualTo(3);
  }

  @Test
  void fireEventuallyBurnsOutToRubble() {
    CityParts parts = TownFixture.flatParts(2);
    parts.getMap().setTile(X, Y, FIRE);

    process(parts, TerrainKind.FIRE, MANY_TRIES);

    assertThat(isRubble(parts.getMap().getTile(X, Y))).isTrue();
  }

  @Test
  void fireSpreadsToCombustibleNeighbours() {
    CityParts parts = TownFixture.flatParts(3);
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

    assertThat(TownFixture.countTiles(parts.getMap().getTiles(), FIRE, FIRE + 3)).isGreaterThan(1);
  }

  @Test
  void floodWithoutRemainingFloodCountDriesUpToDirt() {
    CityParts parts = TownFixture.flatParts(4);
    parts.getMap().setTile(X, Y, FLOOD);

    process(parts, TerrainKind.FLOOD, MANY_TRIES);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(DIRT);
  }

  @Test
  void radioactiveTileEventuallyDecaysToDirt() {
    CityParts parts = TownFixture.flatParts(5);
    parts.getMap().setTile(X, Y, RADTILE);

    process(parts, TerrainKind.RADIOACTIVE, 200_000);

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo(DIRT);
  }

  @Test
  void explosionTileBecomesRubble() {
    CityParts parts = TownFixture.flatParts(6);

    process(parts, TerrainKind.EXPLOSION, 1);

    assertThat(isRubble(parts.getMap().getTile(X, Y))).isTrue();
  }
}
