package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

/** The pollution and the land value beside a busy rail line. */
class RailNoiseScanTest {

  private static final int X = 30;
  private static final int Y = 30;
  private static final int BESIDE = 33;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final TrafficMap traffic =
      new TrafficMap(parts.getMap().getWidth(), parts.getMap().getHeight());
  private final PollutionLandValueScan scan =
      new PollutionLandValueScan(
          parts.getMap(),
          new PopulationDensityScan(parts.getMap(), parts.getZones(), parts.getSettings()),
          traffic.getRails(),
          traffic.getDensity(),
          city.getRandom(),
          city.getSettings());
  private final OverlayGrid crime =
      new OverlayGrid(parts.getMap().getWidth(), parts.getMap().getHeight(), OverlayGrid.HALF);

  RailNoiseScanTest() {
    city.getSettings().setMode(GameMode.MODERN);
    for (int x = X - 4; x <= X + 4; x++) {
      parts.getMap().setTile(x, Y, LHRAIL);
      traffic.getRails().setValue(x, Y, 200);
    }
  }

  private void scanTwice() {
    scan.scan(crime, 0);
    scan.scan(crime, 0);
  }

  @Test
  void aBusyLinePollutesItsPlace() {
    scanTwice();

    assertThat(scan.getPollution().valueAt(X, Y)).isPositive();
  }

  @Test
  void aBusyLinePollutesMoreThanWithTheRuleOff() {
    scan.scan(crime, 0);
    int with = scan.getPollution().valueAt(X, Y);
    city.getSettings().switchRule(CityRule.RAIL_NOISE, /* on= */ false);
    scan.scan(crime, 0);

    assertThat(with).isGreaterThan(scan.getPollution().valueAt(X, Y));
  }

  @Test
  void aBusyLineLowersTheLandValueOfItsPlace() {
    scanTwice();
    int with = scan.getLandValue().valueAt(X, Y);
    city.getSettings().switchRule(CityRule.RAIL_NOISE, /* on= */ false);
    scanTwice();

    assertThat(with).isLessThan(scan.getLandValue().valueAt(X, Y));
  }

  @Test
  void anIdleLineLeavesTheAirClean() {
    for (int x = X - 4; x <= X + 4; x++) {
      traffic.getRails().setValue(x, Y, 0);
    }
    scanTwice();

    assertThat(scan.getPollution().valueAt(X, Y)).isZero();
  }

  @Test
  void theQueryNamesTheBusyRailAsTheMainSource() {
    PollutionSources sources =
        new PollutionSources(
            parts.getMap(),
            new RailNoise(traffic.getRails(), city.getSettings()),
            new WideRoadFumes(traffic.getDensity()));

    assertThat(sources.mainSourceNear(BESIDE, Y + 1)).contains(ZoneCause.BUSY_RAILS_NEARBY);
  }

  @Test
  void theQueryNamesNoSourceWithTheRuleOff() {
    city.getSettings().switchRule(CityRule.RAIL_NOISE, /* on= */ false);
    PollutionSources sources =
        new PollutionSources(
            parts.getMap(),
            new RailNoise(traffic.getRails(), city.getSettings()),
            new WideRoadFumes(traffic.getDensity()));

    assertThat(sources.mainSourceNear(BESIDE, Y + 1)).isEmpty();
  }
}
