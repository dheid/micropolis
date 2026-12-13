package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.AIRPORT;
import static micropolisj.engine.map.TileConstants.CHURCH;
import static micropolisj.engine.map.TileConstants.COMCLR;
import static micropolisj.engine.map.TileConstants.CZB;
import static micropolisj.engine.map.TileConstants.FIRESTATION;
import static micropolisj.engine.map.TileConstants.HOSPITAL;
import static micropolisj.engine.map.TileConstants.INDCLR;
import static micropolisj.engine.map.TileConstants.IZB;
import static micropolisj.engine.map.TileConstants.NUCLEAR;
import static micropolisj.engine.map.TileConstants.POLICESTATION;
import static micropolisj.engine.map.TileConstants.PORT;
import static micropolisj.engine.map.TileConstants.POWERPLANT;
import static micropolisj.engine.map.TileConstants.RESCLR;
import static micropolisj.engine.map.TileConstants.RZB;
import static micropolisj.engine.map.TileConstants.STADIUM;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;

/** Characterization tests for the per-zone behavior of the special buildings. */
class MapScannerTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;
  private static final int MANY_SCANS = 5_000;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
  }

  private static void scanRepeatedly(Micropolis city, Behavior behavior, int times) {
    MapScanner scanner = new MapScanner(city, behavior);
    for (int i = 0; i < times; i++) {
      scanner.processTile(X, Y);
    }
  }

  private static void scan(Micropolis city, Behavior behavior) {
    new MapScanner(city, behavior).processTile(X, Y);
  }

  @Test
  void coalPlantIsCounted() {
    Micropolis city = cityWith(1, POWERPLANT);

    scan(city, Behavior.COAL);

    assertThat(city.getCensus().get(CensusCounter.COAL_PLANT)).isEqualTo(1);
  }

  @Test
  void coalPlantIsRegisteredAsPowerSource() {
    Micropolis city = cityWith(2, POWERPLANT);

    scan(city, Behavior.COAL);

    assertThat(city.getPowerPlants()).hasSize(1);
  }

  @Test
  void coalPlantPowersItsOwnZone() {
    Micropolis city = cityWith(3, POWERPLANT);

    scan(city, Behavior.COAL);

    assertThat(city.isTilePowered(X, Y)).isTrue();
  }

  @Test
  void nuclearPlantIsCounted() {
    Micropolis city = cityWith(4, NUCLEAR);

    scan(city, Behavior.NUCLEAR);

    assertThat(city.getCensus().get(CensusCounter.NUCLEAR_PLANT)).isEqualTo(1);
  }

  @Test
  void nuclearPlantIsRegisteredAsPowerSource() {
    Micropolis city = cityWith(5, NUCLEAR);

    scan(city, Behavior.NUCLEAR);

    assertThat(city.getPowerPlants()).hasSize(1);
  }

  @Test
  void fireStationIsCounted() {
    Micropolis city = cityWith(6, FIRESTATION);

    scan(city, Behavior.FIRESTATION);

    assertThat(city.getCensus().get(CensusCounter.FIRE_STATION)).isEqualTo(1);
  }

  @Test
  void unpoweredFireStationIsCountedAsUnpoweredZone() {
    Micropolis city = cityWith(7, FIRESTATION);

    scan(city, Behavior.FIRESTATION);

    assertThat(city.getCensus().get(CensusCounter.UNPOWERED_ZONE)).isEqualTo(1);
  }

  @Test
  void policeStationIsCounted() {
    Micropolis city = cityWith(8, POLICESTATION);

    scan(city, Behavior.POLICESTATION);

    assertThat(city.getCensus().get(CensusCounter.POLICE_STATION)).isEqualTo(1);
  }

  @Test
  void unpoweredPoliceStationIsCountedAsUnpoweredZone() {
    Micropolis city = cityWith(9, POLICESTATION);

    scan(city, Behavior.POLICESTATION);

    assertThat(city.getCensus().get(CensusCounter.UNPOWERED_ZONE)).isEqualTo(1);
  }

  @Test
  void emptyStadiumIsCounted() {
    Micropolis city = cityWith(10, STADIUM);

    scan(city, Behavior.STADIUM_EMPTY);

    assertThat(city.getCensus().get(CensusCounter.STADIUM)).isEqualTo(1);
  }

  @Test
  void emptyStadiumStaysEmptyWithoutPower() {
    Micropolis city = cityWith(11, STADIUM);

    scan(city, Behavior.STADIUM_EMPTY);

    assertThat(city.getTile(X, Y)).isEqualTo(STADIUM);
  }

  @Test
  void fullStadiumIsCounted() {
    Micropolis city = cityWith(12, TileConstants.FULLSTADIUM);

    scan(city, Behavior.STADIUM_FULL);

    assertThat(city.getCensus().get(CensusCounter.STADIUM)).isEqualTo(1);
  }

  @Test
  void fullStadiumEmptiesAgainWhenTheGameEnds() {
    Micropolis city = cityWith(13, TileConstants.FULLSTADIUM);

    scan(city, Behavior.STADIUM_FULL);

    assertThat(city.getTile(X, Y)).isEqualTo(STADIUM);
  }

  @Test
  void airportIsCounted() {
    Micropolis city = cityWith(14, AIRPORT);

    scan(city, Behavior.AIRPORT);

    assertThat(city.getCensus().get(CensusCounter.AIRPORT)).isEqualTo(1);
  }

  @Test
  void seaportIsCounted() {
    Micropolis city = cityWith(15, PORT);

    scan(city, Behavior.SEAPORT);

    assertThat(city.getCensus().get(CensusCounter.SEAPORT)).isEqualTo(1);
  }

  @Test
  void seaportSpawnsNoShipWithoutPower() {
    Micropolis city = cityWith(16, PORT);

    scan(city, Behavior.SEAPORT);

    assertThat(city.hasSprite(SpriteKind.SHI)).isFalse();
  }

  @Test
  void hospitalIsCounted() {
    Micropolis city = cityWith(17, HOSPITAL);

    scan(city, Behavior.HOSPITAL_CHURCH);

    assertThat(city.getCensus().get(CensusCounter.HOSPITAL)).isEqualTo(1);
  }

  @Test
  void hospitalIsNotCountedAsChurch() {
    Micropolis city = cityWith(18, HOSPITAL);

    scan(city, Behavior.HOSPITAL_CHURCH);

    assertThat(city.getCensus().get(CensusCounter.CHURCH)).isZero();
  }

  @Test
  void churchIsCounted() {
    Micropolis city = cityWith(19, CHURCH);

    scan(city, Behavior.HOSPITAL_CHURCH);

    assertThat(city.getCensus().get(CensusCounter.CHURCH)).isEqualTo(1);
  }

  @Test
  void churchIsNotCountedAsHospital() {
    Micropolis city = cityWith(20, CHURCH);

    scan(city, Behavior.HOSPITAL_CHURCH);

    assertThat(city.getCensus().get(CensusCounter.HOSPITAL)).isZero();
  }

  @Test
  void surplusHospitalIsEventuallyReplacedByHouses() {
    Micropolis city = cityWith(21, HOSPITAL);

    city.getCounting().count(CensusCounter.HOSPITAL);
    city.getCounting().assessNeeds();

    scanRepeatedly(city, Behavior.HOSPITAL_CHURCH, MANY_SCANS);

    assertThat(city.getTile(X, Y)).isEqualTo(RESCLR);
  }

  @Test
  void surplusChurchIsEventuallyReplacedByHouses() {
    Micropolis city = cityWith(22, CHURCH);

    city.getCounting().count(CensusCounter.CHURCH);
    city.getCounting().assessNeeds();

    scanRepeatedly(city, Behavior.HOSPITAL_CHURCH, MANY_SCANS);

    assertThat(city.getTile(X, Y)).isEqualTo(RESCLR);
  }

  @Test
  void commercialZoneIsCounted() {
    Micropolis city = cityWith(23, CZB);

    scan(city, Behavior.COMMERCIAL);

    assertThat(city.getCensus().get(CensusCounter.COMMERCIAL_ZONE)).isEqualTo(1);
  }

  @Test
  void commercialZoneDecaysWithoutPowerAndRoads() {
    Micropolis city = cityWith(24, CZB);

    scanRepeatedly(city, Behavior.COMMERCIAL, MANY_SCANS);

    assertThat(city.getTile(X, Y)).isEqualTo(COMCLR);
  }

  @Test
  void industrialZoneIsCounted() {
    Micropolis city = cityWith(25, IZB);

    scan(city, Behavior.INDUSTRIAL);

    assertThat(city.getCensus().get(CensusCounter.INDUSTRIAL_ZONE)).isEqualTo(1);
  }

  @Test
  void industrialZoneDecaysWithoutPowerAndRoads() {
    Micropolis city = cityWith(26, IZB);

    scanRepeatedly(city, Behavior.INDUSTRIAL, MANY_SCANS);

    assertThat(city.getTile(X, Y)).isEqualTo(INDCLR);
  }

  @Test
  void residentialZoneIsCounted() {
    Micropolis city = cityWith(27, RZB);

    scan(city, Behavior.RESIDENTIAL);

    assertThat(city.getCensus().get(CensusCounter.RESIDENTIAL_ZONE)).isEqualTo(1);
  }

  @Test
  void residentialZoneShrinksWithoutPowerAndRoads() {
    Micropolis city = cityWith(28, RZB);

    scanRepeatedly(city, Behavior.RESIDENTIAL, MANY_SCANS);

    assertThat(city.getTile(X, Y)).isNotEqualTo(RZB);
  }
}
