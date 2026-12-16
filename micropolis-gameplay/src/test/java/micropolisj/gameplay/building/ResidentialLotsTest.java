package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.ZoneTown;
import org.junit.jupiter.api.Test;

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

    new ResidentialLots(parts.getMap(), parts.getRandom()).buildHouse(X, Y, 2);

    assertThat(TownFixture.countTiles(parts.getMap().getTiles(), HOUSE + 6, HOUSE + 8))
        .isEqualTo(1);
  }

  @Test
  void prefersTheLotWithTheMostRoadsAround() {
    CityParts parts = emptyZone(2);
    parts.getMap().setTile(X + 2, Y + 1, ROADS);
    parts.getMap().setTile(X + 1, Y + 2, ROADS);

    new ResidentialLots(parts.getMap(), parts.getRandom()).buildHouse(X, Y, 0);

    assertThat((int) parts.getMap().getTile(X + 1, Y + 1)).isBetween(HOUSE + 0, HOUSE + 2);
  }

  @Test
  void splitsAFullZoneIntoEightHouses() {
    CityParts parts = TownFixture.flatParts(3);
    ZoneTown.set(parts.getMap(), X, Y, RZB);

    new ResidentialLots(parts.getMap(), parts.getRandom()).splitIntoHouses(X, Y, 0);

    assertThat(parts.getZones().countHouses(X, Y)).isEqualTo(8);
  }

  @Test
  void keepsThePowerOfASplitZone() {
    CityParts parts = TownFixture.flatParts(4);
    ZoneTown.set(parts.getMap(), X, Y, RZB);
    parts.getMap().setTilePower(X, Y, /* power= */ true);

    new ResidentialLots(parts.getMap(), parts.getRandom()).splitIntoHouses(X, Y, 0);

    assertThat(parts.getMap().isTilePowered(X, Y)).isTrue();
  }

  @Test
  void removesOneHouse() {
    CityParts parts = emptyZone(5);
    parts.getMap().setTile(X - 1, Y - 1, HOUSE);
    parts.getMap().setTile(X + 1, Y + 1, HOUSE);

    new ResidentialLots(parts.getMap(), parts.getRandom()).removeHouse(X, Y);

    assertThat(parts.getZones().countHouses(X, Y)).isEqualTo(1);
  }
}
