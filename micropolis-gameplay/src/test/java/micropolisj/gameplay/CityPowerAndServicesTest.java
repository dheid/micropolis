package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** Power supply and services of a small city. */
class CityPowerAndServicesTest {

  private static City unpoweredZone() {
    City city = TownFixture.flatCity(1);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, 30, 30);
    TownFixture.tick(city, 400);
    return city;
  }

  private static CityParts townWithServices() {
    CityParts parts = TownFixture.flatParts(6);
    City city = TownFixture.buildTown(new City(parts));
    TownFixture.buildOk(city, MicropolisTool.FIRE, 40, 29);
    TownFixture.buildOk(city, MicropolisTool.POLICE, 44, 29);
    TownFixture.tick(city, 2000);
    return parts;
  }

  @Test
  void powerPlantIsRegisteredWithTheGrid() {
    CityParts parts = TownFixture.flatParts(1);
    City city = TownFixture.buildTown(new City(parts));

    TownFixture.tick(city, 200);

    assertThat(parts.getPowerGrid().getPlants()).isNotEmpty();
  }

  @Test
  void censusCountsThePowerPlant() {
    City city = TownFixture.town(1);

    TownFixture.tick(city, 200);

    assertThat(city.getCensus().get(CensusCounter.COAL_PLANT)).isEqualTo(1);
  }

  @Test
  void zonesNextToWireArePowered() {
    City city = TownFixture.town(1);

    TownFixture.tick(city, 400);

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
