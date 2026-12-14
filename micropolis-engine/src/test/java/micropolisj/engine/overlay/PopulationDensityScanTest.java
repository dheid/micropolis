package micropolisj.engine.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.CityParts;
import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import micropolisj.engine.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PopulationDensityScanTest {

  private final CityParts parts = TestTown.flatParts(1);

  private final Micropolis city = new Micropolis(parts);
  private final PopulationDensityScan scan =
      new PopulationDensityScan(parts.getMap(), parts.getZones());

  private void zone() {
    TestTown.buildOk(city, MicropolisTool.COMMERCIAL, 40, 30);
    city.getCityMap().setTile(40, 30, (char) 436);
  }

  @Test
  void putsTheCenterOfTheCityOnItsOnlyZone() {
    zone();

    scan.scan();

    assertThat(scan)
        .extracting(PopulationDensityScan::getCenterX, PopulationDensityScan::getCenterY)
        .containsExactly(40, 30);
  }

  @Test
  void findsPeopleAroundAZone() {
    zone();

    scan.scan();

    assertThat(scan.getDensity().valueAt(40, 30)).isPositive();
  }

  @Test
  void repeatingTheScanGivesTheSameDensity() {
    zone();
    scan.scan();
    int first = scan.getDensity().valueAt(40, 30);

    scan.scan();

    assertThat(scan.getDensity().valueAt(40, 30)).isEqualTo(first);
  }

  @Test
  void ratesCommerceFromTheCenterOfThePreviousScan() {
    zone();
    scan.scan();
    int first = scan.getCommercialRate().valueAt(40, 30);

    scan.scan();

    assertThat(scan.getCommercialRate().valueAt(40, 30)).isGreaterThan(first);
  }
}
