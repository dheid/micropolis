package micropolisj.engine;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.engine.map.TileConstants.BRWH;
import static micropolisj.engine.map.TileConstants.CHANNEL;
import static micropolisj.engine.map.TileConstants.DIRT;
import static micropolisj.engine.map.TileConstants.FLOOD;
import static micropolisj.engine.map.TileConstants.HBRIDGE;
import static micropolisj.engine.map.TileConstants.RIVER;
import static micropolisj.engine.map.TileConstants.ROADS;
import static micropolisj.engine.map.TileConstants.RUBBLE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;

class TerrainDecayAndBridgeTest {

  private static final int TRIES = 50_000;

  private static void process(Micropolis city, TerrainKind kind, int x, int y, int times) {
    TerrainBehavior behavior = new TerrainBehavior(city, kind);
    for (int i = 0; i < times; i++) {
      behavior.processTile(x, y);
    }
  }

  /** A town whose road budget is cut to zero and then collected, so roads are unfunded. */
  private static Micropolis townWithUnfundedRoads(long seed) {
    Micropolis city = TestTown.town(seed);
    city.getBudget().setRoadPercent(0.0);
    TestTown.tick(city, 3000);
    assertThat(city.getBudget().getRoadEffect()).isLessThan(30);
    return city;
  }

  private static boolean isRubble(int tile) {
    return tile >= RUBBLE && tile < RUBBLE + 4;
  }

  @Test
  void unfundedRoadsCrumbleToRubble() {
    Micropolis city = townWithUnfundedRoads(1);
    city.setTile(70, 70, ROADS);

    process(city, TerrainKind.ROAD, 70, 70, TRIES);

    assertThat(isRubble(city.getTile(70, 70))).isTrue();
  }

  @Test
  void unfundedRailsCrumbleToRubble() {
    Micropolis city = townWithUnfundedRoads(3);
    city.setTile(70, 70, (char) (TileConstants.RAILBASE + 2));

    process(city, TerrainKind.RAIL, 70, 70, TRIES);

    assertThat(isRubble(city.getTile(70, 70)) || city.getTile(70, 70) == RIVER).isTrue();
  }

  @Test
  void floodSpreadsToNeighbouringTilesWhileTheFloodLasts() {
    Micropolis city = TestTown.flatCity(4);
    city.setTile(60, 50, (char) 5); // first river edge tile, from which makeFlood starts
    for (int i = 0; i < 20_000 && city.getFloodCnt() == 0; i++) {
      city.makeFlood();
    }
    assertThat(city.getFloodCnt()).isPositive();
    city.setTile(50, 50, FLOOD);
    city.setTile(51, 50, DIRT);

    process(city, TerrainKind.FLOOD, 50, 50, 2000);

    assertThat(TestTown.countTiles(city, FLOOD, FLOOD + 2)).isGreaterThan(1);
  }

  @Test
  void closedBridgeOpensForANearbyShip() {
    Micropolis city = TestTown.flatCity(5);
    for (int x = 5; x < 100; x++) {
      city.setTile(x, 0, CHANNEL);
    }
    for (int i = 0; i < 100 && !city.hasSprite(SpriteKind.SHI); i++) {
      city.generateShip();
    }
    assertThat(city.hasSprite(SpriteKind.SHI)).isTrue();
    int x = checkNotNull(city.getSprite(SpriteKind.SHI)).getX() / 16;
    city.setTile(x, 4, CHANNEL);
    city.setTile(x, 5, HBRIDGE);

    process(city, TerrainKind.ROAD, x, 5, 2000);

    assertThat(city.getTile(x, 5)).isEqualTo(BRWH);
  }

  @Test
  void openBridgeClosesAgainWhenNoShipIsNear() {
    Micropolis city = TestTown.flatCity(6);
    city.setTile(50, 50, BRWH);
    city.setTile(50, 49, CHANNEL);

    process(city, TerrainKind.ROAD, 50, 50, 2000);

    assertThat(city.getTile(50, 50)).isEqualTo(HBRIDGE);
  }
}
