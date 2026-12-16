package micropolisj.gameplay;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;
import static micropolisj.foundation.map.TileConstants.BRWH;
import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FLOOD;
import static micropolisj.foundation.map.TileConstants.HBRIDGE;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.building.TerrainBehavior;
import micropolisj.gameplay.building.TerrainKind;
import org.junit.jupiter.api.Test;

class TerrainDecayAndBridgeTest {

  private static final int TRIES = 50_000;

  private static void process(CityParts parts, TerrainKind kind, int x, int y, int times) {
    TerrainBehavior behavior = new TerrainBehavior(parts, kind);
    for (int i = 0; i < times; i++) {
      behavior.processTile(x, y);
    }
  }

  /** A town whose road budget is cut to zero and then collected, so roads are unfunded. */
  private static CityParts townWithUnfundedRoads(long seed) {
    CityParts parts = TownFixture.flatParts(seed);
    City city = TownFixture.buildTown(new City(parts));
    city.getBudget().setRoadPercent(0.0);
    TownFixture.tick(city, 3000);
    checkState(city.getBudget().getRoadEffect() < 30, "the roads are still funded");
    return parts;
  }

  private static void startFlood(CityParts parts) {
    City city = new City(parts);
    for (int i = 0; i < 20_000 && parts.getDisasters().getFloodCnt() == 0; i++) {
      city.getDisasters().flood();
    }
    checkState(parts.getDisasters().getFloodCnt() > 0, "no flood started");
  }

  /** Lets a ship appear and returns the column it is in. */
  private static int generateShipColumn(CityParts parts) {
    for (int i = 0; i < 100 && !parts.getSprites().has(SpriteKind.SHI); i++) {
      parts.getSpawner().generateShip();
    }
    return checkNotNull(parts.getSprites().find(SpriteKind.SHI)).getX() / 16;
  }

  private static boolean isRubble(int tile) {
    return tile >= RUBBLE && tile < RUBBLE + 4;
  }

  @Test
  void unfundedRoadsCrumbleToRubble() {
    CityParts parts = townWithUnfundedRoads(1);
    parts.getMap().setTile(70, 70, ROADS);

    process(parts, TerrainKind.ROAD, 70, 70, TRIES);

    assertThat(isRubble(parts.getMap().getTile(70, 70))).isTrue();
  }

  @Test
  void unfundedRailsCrumbleToRubble() {
    CityParts parts = townWithUnfundedRoads(3);
    parts.getMap().setTile(70, 70, (char) (TileConstants.RAILBASE + 2));

    process(parts, TerrainKind.RAIL, 70, 70, TRIES);

    assertThat(isRubble(parts.getMap().getTile(70, 70)) || parts.getMap().getTile(70, 70) == RIVER)
        .isTrue();
  }

  @Test
  void floodSpreadsToNeighbouringTilesWhileTheFloodLasts() {
    CityParts parts = TownFixture.flatParts(4);
    City city = new City(parts);
    city.getCityMap()
        .setTile(60, 50, (char) 5); // first river edge tile, from which makeFlood starts
    startFlood(parts);
    city.getCityMap().setTile(50, 50, FLOOD);
    city.getCityMap().setTile(51, 50, DIRT);

    process(parts, TerrainKind.FLOOD, 50, 50, 2000);

    assertThat(TownFixture.countTiles(city, FLOOD, FLOOD + 2)).isGreaterThan(1);
  }

  @Test
  void closedBridgeOpensForANearbyShip() {
    CityParts parts = TownFixture.flatParts(5);
    City city = new City(parts);
    for (int x = 5; x < 100; x++) {
      city.getCityMap().setTile(x, 0, CHANNEL);
    }
    int x = generateShipColumn(parts);
    city.getCityMap().setTile(x, 4, CHANNEL);
    city.getCityMap().setTile(x, 5, HBRIDGE);

    process(parts, TerrainKind.ROAD, x, 5, 2000);

    assertThat(city.getCityMap().getTile(x, 5)).isEqualTo(BRWH);
  }

  @Test
  void openBridgeClosesAgainWhenNoShipIsNear() {
    CityParts parts = TownFixture.flatParts(6);
    City city = new City(parts);
    city.getCityMap().setTile(50, 50, BRWH);
    city.getCityMap().setTile(50, 49, CHANNEL);

    process(parts, TerrainKind.ROAD, 50, 50, 2000);

    assertThat(city.getCityMap().getTile(50, 50)).isEqualTo(HBRIDGE);
  }
}
