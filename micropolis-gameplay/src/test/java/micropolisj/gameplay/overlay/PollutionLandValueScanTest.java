package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PollutionLandValueScanTest {

  private final CityParts parts = TownFixture.flatParts(1);

  private final City city = new City(parts);
  private final PollutionLandValueScan scan =
      new PollutionLandValueScan(
          parts.getMap(),
          new PopulationDensityScan(parts.getMap(), parts.getZones(), parts.getSettings()),
          new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
          new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight()).getDensity(),
          city.getRandom(),
          city.getSettings());
  private final OverlayGrid crime =
      new OverlayGrid(
          city.getCityMap().getWidth(), city.getCityMap().getHeight(), OverlayGrid.HALF);

  private void powerPlant() {
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, 20, 20);
  }

  @Test
  void findsThePollutionOfAPowerPlant() {
    powerPlant();

    scan.scan(crime, 0);

    assertThat(scan.getPollution().valueAt(20, 20)).isPositive();
  }

  @Test
  void valuesBuiltLand() {
    powerPlant();

    scan.scan(crime, 0);

    assertThat(scan.getLandValue().valueAt(20, 20)).isPositive();
  }

  @Test
  void givesEmptyLandNoValue() {
    scan.scan(crime, 0);

    assertThat(scan.getLandValueAverage()).isZero();
  }

  @Test
  void pointsToTheWorstPollution() {
    powerPlant();

    scan.scan(crime, 0);

    assertThat(
            scan.getPollution()
                .valueAt(
                    scan.locationOfMaxPollution().getX(), scan.locationOfMaxPollution().getY()))
        .isPositive();
  }

  @Test
  void repeatingTheScanGivesTheSamePollution() {
    powerPlant();
    scan.scan(crime, 0);
    int first = scan.getPollution().valueAt(20, 20);

    scan.scan(crime, 0);

    assertThat(scan.getPollution().valueAt(20, 20)).isEqualTo(first);
  }
}
