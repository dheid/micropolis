package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.RUBBLE;
import static micropolisj.foundation.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.ZoneTown;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ResidentialLotsTest {

  private static final int X = 32;
  private static final int Y = 32;

  private static CityParts emptyZone(long seed) {
    CityParts parts = TownFixture.flatParts(seed);
    ZoneTown.set(parts.getMap(), X, Y, RESCLR);
    return parts;
  }

  @Test
  void buildsAHouseOfTheValueClass() {
    CityParts parts = emptyZone(1);

    new ResidentialLots(parts.getMap(), parts.getRandom(), parts.getSettings()).buildHouse(X, Y, 2);

    assertThat(TownFixture.countTiles(parts.getMap().getTiles(), HOUSE + 6, HOUSE + 8))
        .isEqualTo(1);
  }

  @Test
  void prefersTheLotWithTheMostRoadsAround() {
    CityParts parts = emptyZone(2);
    parts.getMap().setTile(X + 2, Y + 1, ROADS);
    parts.getMap().setTile(X + 1, Y + 2, ROADS);

    new ResidentialLots(parts.getMap(), parts.getRandom(), parts.getSettings()).buildHouse(X, Y, 0);

    assertThat((int) parts.getMap().getTile(X + 1, Y + 1)).isBetween(HOUSE + 0, HOUSE + 2);
  }

  @Test
  void splitsAFullZoneIntoEightHouses() {
    CityParts parts = TownFixture.flatParts(3);
    ZoneTown.set(parts.getMap(), X, Y, RZB);

    new ResidentialLots(parts.getMap(), parts.getRandom(), parts.getSettings())
        .splitIntoHouses(X, Y, 0);

    assertThat(parts.getZones().countHouses(X, Y)).isEqualTo(8);
  }

  @Test
  void keepsThePowerOfASplitZone() {
    CityParts parts = TownFixture.flatParts(4);
    ZoneTown.set(parts.getMap(), X, Y, RZB);
    parts.getMap().setTilePower(X, Y, /* power= */ true);

    new ResidentialLots(parts.getMap(), parts.getRandom(), parts.getSettings())
        .splitIntoHouses(X, Y, 0);

    assertThat(parts.getMap().isTilePowered(X, Y)).isTrue();
  }

  @Test
  void removesOneHouse() {
    CityParts parts = emptyZone(5);
    parts.getMap().setTile(X - 1, Y - 1, HOUSE);
    parts.getMap().setTile(X + 1, Y + 1, HOUSE);

    new ResidentialLots(parts.getMap(), parts.getRandom(), parts.getSettings()).removeHouse(X, Y);

    assertThat(parts.getZones().countHouses(X, Y)).isEqualTo(1);
  }

  private static int housesOnRubbleLots(boolean rule) {
    CityParts parts = emptyZone(6);
    RuinedTown.switchRegrowth(parts, rule);
    for (int y = Y - 1; y <= Y + 1; y++) {
      for (int x = X - 1; x <= X + 1; x++) {
        if (x != X || y != Y) {
          parts.getMap().setTile(x, y, RUBBLE);
        }
      }
    }
    new ResidentialLots(parts.getMap(), parts.getRandom(), parts.getSettings()).buildHouse(X, Y, 0);
    return parts.getZones().countHouses(X, Y);
  }

  @ParameterizedTest
  @CsvSource({"true, 1", "false, 0"})
  void takesRubbleForAFreeLotOnlyWithTheRule(boolean rule, int houses) {
    assertThat(housesOnRubbleLots(rule)).isEqualTo(houses);
  }
}
