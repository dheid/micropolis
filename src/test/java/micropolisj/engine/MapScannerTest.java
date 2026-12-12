package micropolisj.engine;

import static micropolisj.engine.TileConstants.AIRPORT;
import static micropolisj.engine.TileConstants.CHURCH;
import static micropolisj.engine.TileConstants.COMCLR;
import static micropolisj.engine.TileConstants.CZB;
import static micropolisj.engine.TileConstants.FIRESTATION;
import static micropolisj.engine.TileConstants.HOSPITAL;
import static micropolisj.engine.TileConstants.INDCLR;
import static micropolisj.engine.TileConstants.IZB;
import static micropolisj.engine.TileConstants.NUCLEAR;
import static micropolisj.engine.TileConstants.POLICESTATION;
import static micropolisj.engine.TileConstants.PORT;
import static micropolisj.engine.TileConstants.POWERPLANT;
import static micropolisj.engine.TileConstants.RESCLR;
import static micropolisj.engine.TileConstants.RZB;
import static micropolisj.engine.TileConstants.STADIUM;
import static org.assertj.core.api.Assertions.assertThat;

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
  void coalPlantIsCountedAndRegisteredAsPowerSource() {
    Micropolis city = cityWith(1, POWERPLANT);

    scan(city, Behavior.COAL);

    assertThat(city.getCoalCount()).isEqualTo(1);
    assertThat(city.getPowerPlants()).hasSize(1);
    assertThat(city.getPoweredZoneCount()).isEqualTo(1);
    assertThat(city.isTilePowered(X, Y)).isTrue();
  }

  @Test
  void nuclearPlantIsCountedAndRegisteredAsPowerSource() {
    Micropolis city = cityWith(2, NUCLEAR);

    scan(city, Behavior.NUCLEAR);

    assertThat(city.getNuclearCount()).isEqualTo(1);
    assertThat(city.getPowerPlants()).hasSize(1);
  }

  @Test
  void unpoweredFireStationIsCountedAsUnpoweredZone() {
    Micropolis city = cityWith(3, FIRESTATION);

    scan(city, Behavior.FIRESTATION);

    assertThat(city.getFireStationCount()).isEqualTo(1);
    assertThat(city.getUnpoweredZoneCount()).isEqualTo(1);
    assertThat(city.getPoweredZoneCount()).isZero();
  }

  @Test
  void unpoweredPoliceStationIsCountedAsUnpoweredZone() {
    Micropolis city = cityWith(4, POLICESTATION);

    scan(city, Behavior.POLICESTATION);

    assertThat(city.getPoliceCount()).isEqualTo(1);
    assertThat(city.getUnpoweredZoneCount()).isEqualTo(1);
  }

  @Test
  void emptyStadiumIsCountedAndStaysEmptyWithoutPower() {
    Micropolis city = cityWith(5, STADIUM);

    scan(city, Behavior.STADIUM_EMPTY);

    assertThat(city.getStadiumCount()).isEqualTo(1);
    assertThat(city.getTile(X, Y)).isEqualTo(STADIUM);
  }

  @Test
  void fullStadiumEmptiesAgainWhenTheGameEnds() {
    Micropolis city = cityWith(6, TileConstants.FULLSTADIUM);

    scan(city, Behavior.STADIUM_FULL);

    assertThat(city.getStadiumCount()).isEqualTo(1);
    assertThat(city.getTile(X, Y)).isEqualTo(STADIUM);
  }

  @Test
  void airportIsCounted() {
    Micropolis city = cityWith(7, AIRPORT);

    scan(city, Behavior.AIRPORT);

    assertThat(city.getAirportCount()).isEqualTo(1);
  }

  @Test
  void seaportIsCountedAndSpawnsNoShipWithoutPower() {
    Micropolis city = cityWith(8, PORT);

    scan(city, Behavior.SEAPORT);

    assertThat(city.getSeaportCount()).isEqualTo(1);
    assertThat(city.hasSprite(SpriteKind.SHI)).isFalse();
  }

  @Test
  void hospitalIsCounted() {
    Micropolis city = cityWith(9, HOSPITAL);

    scan(city, Behavior.HOSPITAL_CHURCH);

    assertThat(city.getHospitalCount()).isEqualTo(1);
    assertThat(city.getChurchCount()).isZero();
  }

  @Test
  void churchIsCounted() {
    Micropolis city = cityWith(10, CHURCH);

    scan(city, Behavior.HOSPITAL_CHURCH);

    assertThat(city.getChurchCount()).isEqualTo(1);
    assertThat(city.getHospitalCount()).isZero();
  }

  @Test
  void surplusHospitalIsEventuallyReplacedByHouses() {
    Micropolis city = cityWith(11, HOSPITAL);
    city.setNeedHospital(-1);

    scanRepeatedly(city, Behavior.HOSPITAL_CHURCH, MANY_SCANS);

    assertThat(city.getTile(X, Y)).isEqualTo(RESCLR);
  }

  @Test
  void surplusChurchIsEventuallyReplacedByHouses() {
    Micropolis city = cityWith(12, CHURCH);
    city.setNeedChurch(-1);

    scanRepeatedly(city, Behavior.HOSPITAL_CHURCH, MANY_SCANS);

    assertThat(city.getTile(X, Y)).isEqualTo(RESCLR);
  }

  @Test
  void commercialZoneIsCountedAndDecaysWithoutPowerAndRoads() {
    Micropolis city = cityWith(13, CZB);

    scan(city, Behavior.COMMERCIAL);
    assertThat(city.getComZoneCount()).isEqualTo(1);

    scanRepeatedly(city, Behavior.COMMERCIAL, MANY_SCANS);
    assertThat(city.getTile(X, Y)).isEqualTo(COMCLR);
  }

  @Test
  void industrialZoneIsCountedAndDecaysWithoutPowerAndRoads() {
    Micropolis city = cityWith(14, IZB);

    scan(city, Behavior.INDUSTRIAL);
    assertThat(city.getIndZoneCount()).isEqualTo(1);

    scanRepeatedly(city, Behavior.INDUSTRIAL, MANY_SCANS);
    assertThat(city.getTile(X, Y)).isEqualTo(INDCLR);
  }

  @Test
  void residentialZoneIsCountedAndShrinksWithoutPowerAndRoads() {
    Micropolis city = cityWith(15, RZB);

    scan(city, Behavior.RESIDENTIAL);
    assertThat(city.getResZoneCount()).isEqualTo(1);

    scanRepeatedly(city, Behavior.RESIDENTIAL, MANY_SCANS);
    assertThat(city.getTile(X, Y)).isNotEqualTo(RZB);
  }
}
