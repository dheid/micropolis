package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.CHURCH;
import static micropolisj.engine.map.TileConstants.HOUSE;
import static micropolisj.engine.map.TileConstants.RESCLR;
import static micropolisj.engine.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ResidentialZoneTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;
  private static final int MANY_SCANS = 5_000;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
  }

  private static void scanRepeatedly(ResidentialZone zone, int times) {
    for (int i = 0; i < times; i++) {
      zone.processTile(X, Y);
    }
  }

  private static int houses(Micropolis city) {
    return city.doFreePop(ZoneTown.X, ZoneTown.Y);
  }

  @Test
  void residentialZoneIsCounted() {
    Micropolis city = cityWith(27, RZB);

    new ResidentialZone(city).processTile(X, Y);

    assertThat(city.getCensus().get(CensusCounter.RESIDENTIAL_ZONE)).isEqualTo(1);
  }

  @Test
  void residentialZoneShrinksWithoutPowerAndRoads() {
    Micropolis city = cityWith(28, RZB);

    scanRepeatedly(new ResidentialZone(city), MANY_SCANS);

    assertThat(city.getTile(X, Y)).isNotEqualTo(RZB);
  }

  @Test
  void emptyResidentialZoneWithPowerBuildsHouses() {
    Micropolis city = ZoneTown.with(29, RESCLR);

    ResidentialZone zone = new ResidentialZone(city);
    for (int i = 0; i < MANY_SCANS && houses(city) == 0; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }

    assertThat(houses(city)).isPositive();
  }

  @Test
  void fullResidentialZoneShrinksToEightHouses() {
    Micropolis city = cityWith(32, RZB);

    ResidentialZone zone = new ResidentialZone(city);
    for (int i = 0; i < MANY_SCANS && city.getTile(X, Y) == RZB; i++) {
      zone.processTile(X, Y);
    }

    assertThat(city.doFreePop(X, Y)).isEqualTo(8);
  }

  @Test
  void denseResidentialZoneShrinksToALowerDensity() {
    char dense = RZB + 2 * 9;
    Micropolis city = cityWith(33, dense);

    ResidentialZone zone = new ResidentialZone(city);
    for (int i = 0; i < MANY_SCANS && city.getTile(X, Y) == dense; i++) {
      zone.processTile(X, Y);
    }

    assertThat(city.getTile(X, Y)).isEqualTo((char) (RZB + 9));
  }

  @Test
  void lastLittleHouseOfAShrinkingZoneIsRemoved() {
    Micropolis city = cityWith(34, RESCLR);
    city.setTile(X - 1, Y - 1, HOUSE);

    scanRepeatedly(new ResidentialZone(city), MANY_SCANS);

    assertThat(city.doFreePop(X, Y)).isZero();
  }

  @Test
  void neededHospitalAndChurchArePlacedInTheSameStep() {
    Micropolis city = ZoneTown.with(35, RESCLR);
    city.getCounting().add(CensusCounter.RESIDENTIAL_POPULATION, 512);
    city.getCounting().assessNeeds();

    ResidentialZone zone = new ResidentialZone(city);
    for (int i = 0; i < MANY_SCANS && city.getCounting().getNeedHospital() > 0; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }

    assertThat(city.getTile(ZoneTown.X, ZoneTown.Y)).isEqualTo(CHURCH);
  }
}
