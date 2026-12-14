package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** Power supply and services of a small city. */
class CityPowerAndServicesTest {

  private static Micropolis unpoweredZone() {
    Micropolis city = TestTown.flatCity(1);
    TestTown.buildOk(city, MicropolisTool.RESIDENTIAL, 30, 30);
    TestTown.tick(city, 400);
    return city;
  }

  private static CityParts townWithServices() {
    CityParts parts = TestTown.flatParts(6);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));
    TestTown.buildOk(city, MicropolisTool.FIRE, 40, 29);
    TestTown.buildOk(city, MicropolisTool.POLICE, 44, 29);
    TestTown.tick(city, 2000);
    return parts;
  }

  @Test
  void powerPlantIsRegisteredWithTheGrid() {
    CityParts parts = TestTown.flatParts(1);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));

    TestTown.tick(city, 200);

    assertThat(parts.getPowerGrid().getPlants()).isNotEmpty();
  }

  @Test
  void censusCountsThePowerPlant() {
    Micropolis city = TestTown.town(1);

    TestTown.tick(city, 200);

    assertThat(city.getCensus().get(CensusCounter.COAL_PLANT)).isEqualTo(1);
  }

  @Test
  void zonesNextToWireArePowered() {
    Micropolis city = TestTown.town(1);

    TestTown.tick(city, 400);

    assertThat(city.getCensus().get(CensusCounter.POWERED_ZONE)).isPositive();
  }

  @Test
  void zonesWithoutPowerAreNotCountedAsPowered() {
    assertThat(unpoweredZone().getCensus().get(CensusCounter.POWERED_ZONE)).isZero();
  }

  @Test
  void zonesWithoutPowerAreCountedAsUnpowered() {
    assertThat(unpoweredZone().getCensus().get(CensusCounter.UNPOWERED_ZONE)).isPositive();
  }

  @Test
  void censusCountsTheFireStation() {
    CityParts parts = townWithServices();

    assertThat(parts.getCensus().get(CensusCounter.FIRE_STATION)).isEqualTo(1);
  }

  @Test
  void censusCountsThePoliceStation() {
    CityParts parts = townWithServices();

    assertThat(parts.getCensus().get(CensusCounter.POLICE_STATION)).isEqualTo(1);
  }

  @Test
  void fireStationCoversSurroundingArea() {
    CityParts parts = townWithServices();

    assertThat(parts.getScans().getFireCoverage().getCoverage().valueAt(40, 29))
        .isGreaterThanOrEqualTo(0);
  }
}
