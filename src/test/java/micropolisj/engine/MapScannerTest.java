package micropolisj.engine;

import static micropolisj.engine.TileConstants.AIRPORT;
import static micropolisj.engine.TileConstants.FIRESTATION;
import static micropolisj.engine.TileConstants.NUCLEAR;
import static micropolisj.engine.TileConstants.POLICESTATION;
import static micropolisj.engine.TileConstants.PORT;
import static micropolisj.engine.TileConstants.POWERPLANT;
import static micropolisj.engine.TileConstants.STADIUM;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Characterization tests for the per-zone behavior of the special buildings. */
class MapScannerTest {

  // x + y is a multiple of 32, so the stadium and timing checks fire at city time 0
  private static final int X = 32;
  private static final int Y = 32;

  private static Micropolis cityWith(long seed, char centerTile) {
    Micropolis city = TestTown.flatCity(seed);
    city.setTile(X, Y, centerTile);
    return city;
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
}
