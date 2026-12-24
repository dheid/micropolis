package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.FOUNTAIN;
import static micropolisj.foundation.map.TileConstants.WOODS;
import static micropolisj.foundation.map.TileConstants.WOODS2;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The rule GREEN_FILTERS_POLLUTION: woods and parks take pollution out of the air (#1302). */
class GreenPollutionFilterScanTest {

  /** The fire of the source, the belt east of it and the place behind the belt. */
  private static final int SOURCE_X = 20;

  private static final int BELT_LEFT = 22;
  private static final int BELT_RIGHT = 24;
  private static final int BEHIND_X = 24;
  private static final int TOP = 20;
  private static final int BOTTOM = 40;
  private static final int MIDDLE = 30;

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

  private void modernWithTheRule(boolean rule) {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.GREEN_FILTERS_POLLUTION, /* on= */ rule);
  }

  private void fill(int left, int right, char tile) {
    for (int x = left; x < right; x++) {
      for (int y = TOP; y < BOTTOM; y++) {
        parts.getMap().setTile(x, y, tile);
      }
    }
  }

  /** The pollution behind a belt of the tile between it and a row of fires. */
  private int pollutionBehind(char belt) {
    fill(SOURCE_X, BELT_LEFT, FIRE);
    fill(BELT_LEFT, BELT_RIGHT, belt);
    scan.scan(city.getMapSource().overlays().crime(), 0);
    return scan.getPollution().valueAt(BEHIND_X, MIDDLE);
  }

  @Test
  void woodsLowerThePollutionBehindThem() {
    modernWithTheRule(/* rule= */ true);
    int behindBareLand = pollutionBehind(DIRT);

    assertThat(pollutionBehind(WOODS)).isLessThan(behindBareLand);
  }

  @Test
  void aLawnFiltersMoreThanWoods() {
    modernWithTheRule(/* rule= */ true);
    int behindWoods = pollutionBehind(WOODS);

    assertThat(pollutionBehind(WOODS2)).isLessThan(behindWoods);
  }

  @Test
  void aFountainFiltersLikeALawnEvenWhereFountainsAreNotGreen() {
    modernWithTheRule(/* rule= */ true);
    city.getSettings().switchRule(CityRule.FOUNTAINS_ARE_GREEN, /* on= */ false);
    int behindLawn = pollutionBehind(WOODS2);

    assertThat(pollutionBehind(FOUNTAIN)).isEqualTo(behindLawn);
  }

  @Test
  void woodsAloneLeaveNoPollutionAndNoneBelowZero() {
    modernWithTheRule(/* rule= */ true);
    fill(BELT_LEFT, BELT_RIGHT, WOODS);

    scan.scan(city.getMapSource().overlays().crime(), 0);

    assertThat(scan.getPollution().valueAt(BELT_LEFT, MIDDLE)).isZero();
  }

  @Test
  void filtersWithTheClassicSmoothingToo() {
    modernWithTheRule(/* rule= */ true);
    city.getSettings().switchRule(CityRule.GAUSSIAN_POLLUTION, /* on= */ false);
    int behindBareLand = pollutionBehind(DIRT);

    assertThat(pollutionBehind(WOODS2)).isLessThan(behindBareLand);
  }

  @Test
  void filtersNothingWithTheRuleOff() {
    modernWithTheRule(/* rule= */ false);
    int behindBareLand = pollutionBehind(DIRT);

    assertThat(pollutionBehind(WOODS2)).isEqualTo(behindBareLand);
  }

  @Test
  void filtersNothingInTheClassicMode() {
    city.getSettings().setMode(GameMode.CLASSIC);
    int behindBareLand = pollutionBehind(DIRT);

    assertThat(pollutionBehind(WOODS2)).isEqualTo(behindBareLand);
  }
}
