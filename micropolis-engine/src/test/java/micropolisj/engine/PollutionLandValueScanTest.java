package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PollutionLandValueScanTest {

  private final Micropolis city = TestTown.flatCity(1);
  private final PollutionLandValueScan scan =
      new PollutionLandValueScan(city, new PopulationDensityScan(city));
  private final OverlayGrid crime =
      new OverlayGrid(city.getWidth(), city.getHeight(), OverlayGrid.HALF);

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
