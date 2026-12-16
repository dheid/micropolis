package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.CHURCH;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.ZoneTown;
import org.junit.jupiter.api.Test;

class ResidentialZoneTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;
  private static final int MANY_SCANS = 5_000;

  private static CityParts cityWith(long seed, char centerTile) {
    CityParts parts = TownFixture.flatParts(seed);
    parts.getMap().setTile(X, Y, centerTile);
    return parts;
  }

  private static void scanRepeatedly(ResidentialZone zone, int times) {
    for (int i = 0; i < times; i++) {
      zone.processTile(X, Y);
    }
  }

  private static int houses(CityParts parts) {
    return parts.getZones().countHouses(ZoneTown.X, ZoneTown.Y);
  }

  @Test
  void residentialZoneIsCounted() {
    CityParts parts = cityWith(27, RZB);

    new ResidentialZone(parts).processTile(X, Y);

    assertThat(parts.getCensus().get(CensusCounter.RESIDENTIAL_ZONE)).isEqualTo(1);
  }

  @Test
  void residentialZoneShrinksWithoutPowerAndRoads() {
    CityParts parts = cityWith(28, RZB);

    scanRepeatedly(new ResidentialZone(parts), MANY_SCANS);

    assertThat(parts.getMap().getTile(X, Y)).isNotEqualTo(RZB);
  }

  @Test
  void emptyResidentialZoneWithPowerBuildsHouses() {
    CityParts parts = ZoneTown.with(29, RESCLR);

    ResidentialZone zone = new ResidentialZone(parts);
    for (int i = 0; i < MANY_SCANS && houses(parts) == 0; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }

    assertThat(houses(parts)).isPositive();
  }

  @Test
  void fullResidentialZoneShrinksToEightHouses() {
    CityParts parts = cityWith(32, RZB);

    ResidentialZone zone = new ResidentialZone(parts);
    for (int i = 0; i < MANY_SCANS && parts.getMap().getTile(X, Y) == RZB; i++) {
      zone.processTile(X, Y);
    }

    assertThat(parts.getZones().countHouses(X, Y)).isEqualTo(8);
  }

  @Test
  void denseResidentialZoneShrinksToALowerDensity() {
    char dense = RZB + 2 * 9;
    CityParts parts = cityWith(33, dense);

    ResidentialZone zone = new ResidentialZone(parts);
    for (int i = 0; i < MANY_SCANS && parts.getMap().getTile(X, Y) == dense; i++) {
      zone.processTile(X, Y);
    }

    assertThat(parts.getMap().getTile(X, Y)).isEqualTo((char) (RZB + 9));
  }

  @Test
  void lastLittleHouseOfAShrinkingZoneIsRemoved() {
    CityParts parts = cityWith(34, RESCLR);
    parts.getMap().setTile(X - 1, Y - 1, HOUSE);

    scanRepeatedly(new ResidentialZone(parts), MANY_SCANS);

    assertThat(parts.getZones().countHouses(X, Y)).isZero();
  }

  @Test
  void neededHospitalAndChurchArePlacedInTheSameStep() {
    CityParts parts = ZoneTown.with(35, RESCLR);
    parts.getCensus().add(CensusCounter.RESIDENTIAL_POPULATION, 512);
    parts.getCensus().assessNeeds();

    ResidentialZone zone = new ResidentialZone(parts);
    for (int i = 0; i < MANY_SCANS && parts.getCensus().getNeedHospital() > 0; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }

    assertThat(parts.getMap().getTile(ZoneTown.X, ZoneTown.Y)).isEqualTo(CHURCH);
  }
}
