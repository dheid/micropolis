package micropolisj.engine.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.CityParts;
import micropolisj.engine.Micropolis;
import micropolisj.engine.TestTown;
import micropolisj.engine.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PollutionLandValueScanTest {

  private final CityParts parts = TestTown.flatParts(1);

  private final Micropolis city = new Micropolis(parts);
  private final PollutionLandValueScan scan =
      new PollutionLandValueScan(
          parts.getMap(),
          new PopulationDensityScan(parts.getMap(), parts.getZones()),
          city.getRandom());
  private final OverlayGrid crime =
      new OverlayGrid(
          city.getCityMap().getWidth(), city.getCityMap().getHeight(), OverlayGrid.HALF);

  private void powerPlant() {
    TestTown.buildOk(city, MicropolisTool.POWERPLANT, 20, 20);
  }

  @Test
  void findsThePollutionOfAPowerPlant() {
    powerPlant();

    scan.scan(crime);

    assertThat(scan.getPollution().valueAt(20, 20)).isPositive();
  }

  @Test
  void valuesBuiltLand() {
    powerPlant();

    scan.scan(crime);

    assertThat(scan.getLandValue().valueAt(20, 20)).isPositive();
  }

  @Test
  void givesEmptyLandNoValue() {
    scan.scan(crime);

    assertThat(scan.getLandValueAverage()).isZero();
  }

  @Test
  void pointsToTheWorstPollution() {
    powerPlant();

    scan.scan(crime);

    assertThat(
            scan.getPollution()
                .valueAt(
                    scan.locationOfMaxPollution().getX(), scan.locationOfMaxPollution().getY()))
        .isPositive();
  }

  @Test
  void repeatingTheScanGivesTheSamePollution() {
    powerPlant();
    scan.scan(crime);
    int first = scan.getPollution().valueAt(20, 20);

    scan.scan(crime);

    assertThat(scan.getPollution().valueAt(20, 20)).isEqualTo(first);
  }
}
