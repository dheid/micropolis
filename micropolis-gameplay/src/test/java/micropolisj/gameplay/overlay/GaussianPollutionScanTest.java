package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class GaussianPollutionScanTest {

  /** Three cells beyond the plant: out of reach of the classic smoothing. */
  private static final int FAR_X = 28;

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

  private int pollutionFarFromAPowerPlant() {
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, 20, 20);
    scan.scan(city.getMapSource().overlays().crime(), 0);
    return scan.getPollution().valueAt(FAR_X, 20);
  }

  @Test
  void spreadsFartherWithTheRule() {
    city.getSettings().setMode(GameMode.MODERN);

    assertThat(pollutionFarFromAPowerPlant()).isPositive();
  }

  @Test
  void keepsTheClassicReachWithTheRuleOff() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.GAUSSIAN_POLLUTION, /* on= */ false);
    // the wind would carry the smoke a block farther east
    city.getSettings().switchRule(CityRule.WIND_DRIFTS_POLLUTION, /* on= */ false);

    assertThat(pollutionFarFromAPowerPlant()).isZero();
  }
}
