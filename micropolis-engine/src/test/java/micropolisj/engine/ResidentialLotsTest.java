package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.HOUSE;
import static micropolisj.engine.map.TileConstants.RESCLR;
import static micropolisj.engine.map.TileConstants.ROADS;
import static micropolisj.engine.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ResidentialLotsTest {

  private static final int X = 32;
  private static final int Y = 32;

  private static Micropolis emptyZone(long seed) {
    Micropolis city = TestTown.flatCity(seed);
    ZoneTown.set(city, X, Y, RESCLR);
    return city;
  }

  @Test
  void buildsAHouseOfTheValueClass() {
    Micropolis city = emptyZone(1);

    new ResidentialLots(city).buildHouse(X, Y, 2);

    assertThat(TestTown.countTiles(city, HOUSE + 6, HOUSE + 8)).isEqualTo(1);
  }

  @Test
  void prefersTheLotWithTheMostRoadsAround() {
    Micropolis city = emptyZone(2);
    city.setTile(X + 2, Y + 1, ROADS);
    city.setTile(X + 1, Y + 2, ROADS);

    new ResidentialLots(city).buildHouse(X, Y, 0);

    assertThat((int) city.getTile(X + 1, Y + 1)).isBetween(HOUSE + 0, HOUSE + 2);
  }

  @Test
  void splitsAFullZoneIntoEightHouses() {
    Micropolis city = TestTown.flatCity(3);
    ZoneTown.set(city, X, Y, RZB);

    new ResidentialLots(city).splitIntoHouses(X, Y, 0);

    assertThat(city.doFreePop(X, Y)).isEqualTo(8);
  }

  @Test
  void keepsThePowerOfASplitZone() {
    Micropolis city = TestTown.flatCity(4);
    ZoneTown.set(city, X, Y, RZB);
    city.setTilePower(X, Y, true);

    new ResidentialLots(city).splitIntoHouses(X, Y, 0);

    assertThat(city.isTilePowered(X, Y)).isTrue();
  }

  @Test
  void removesOneHouse() {
    Micropolis city = emptyZone(5);
    city.setTile(X - 1, Y - 1, HOUSE);
    city.setTile(X + 1, Y + 1, HOUSE);

    new ResidentialLots(city).removeHouse(X, Y);

    assertThat(city.doFreePop(X, Y)).isEqualTo(1);
  }
}
