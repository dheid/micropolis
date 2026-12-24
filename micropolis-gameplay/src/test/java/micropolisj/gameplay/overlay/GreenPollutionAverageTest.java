package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.WOODS;
import static micropolisj.foundation.map.TileConstants.WOODS2;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/**
 * The average pollution while woods and parks filter: blocks they clean completely still count, so
 * that a cleaner city never gets a higher average (#1302).
 */
class GreenPollutionAverageTest {

  private static final int TOP = 20;
  private static final int BOTTOM = 40;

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

  GreenPollutionAverageTest() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private void fill(int left, int right, char tile) {
    for (int x = left; x < right; x++) {
      for (int y = TOP; y < BOTTOM; y++) {
        parts.getMap().setTile(x, y, tile);
      }
    }
  }

  /** A row of fires between two belts of the tile, which clean the thin smoke at the edges. */
  private void burnBetween(char belt) {
    fill(14, 20, belt);
    fill(20, 22, FIRE);
    fill(22, 28, belt);
  }

  private int averageWithTheRule(boolean rule) {
    city.getSettings().switchRule(CityRule.GREEN_FILTERS_POLLUTION, /* on= */ rule);
    scan.scan(city.getMapSource().overlays().crime(), 0);
    return scan.getPollutionAverage();
  }

  private int sum() {
    OverlayGrid pollution = scan.getPollution();
    int sum = 0;
    for (int column = 0; column < pollution.getColumns(); column++) {
      for (int row = 0; row < pollution.getRows(); row++) {
        sum += pollution.cellAt(column, row);
      }
    }
    return sum;
  }

  private int pollutedBlocks() {
    OverlayGrid pollution = scan.getPollution();
    int blocks = 0;
    for (int column = 0; column < pollution.getColumns(); column++) {
      for (int row = 0; row < pollution.getRows(); row++) {
        blocks += pollution.cellAt(column, row) == 0 ? 0 : 1;
      }
    }
    return blocks;
  }

  @Test
  void parksLowerTheAverage() {
    burnBetween(WOODS2);
    int without = averageWithTheRule(/* rule= */ false);

    assertThat(averageWithTheRule(/* rule= */ true)).isLessThan(without);
  }

  @Test
  void parksLowerTheAverageWithTheClassicSmoothingToo() {
    city.getSettings().switchRule(CityRule.GAUSSIAN_POLLUTION, /* on= */ false);
    burnBetween(WOODS2);
    int without = averageWithTheRule(/* rule= */ false);

    assertThat(averageWithTheRule(/* rule= */ true)).isLessThan(without);
  }

  @Test
  void countsTheBlocksThatWouldBePollutedWithoutTheGreenery() {
    burnBetween(WOODS2);
    averageWithTheRule(/* rule= */ false);
    int pollutedWithout = pollutedBlocks();

    int average = averageWithTheRule(/* rule= */ true);

    assertThat(average).isEqualTo(sum() / pollutedWithout);
  }

  @Test
  void countsOnlyPollutedBlocksWithTheRuleOff() {
    burnBetween(WOODS2);

    int average = averageWithTheRule(/* rule= */ false);

    assertThat(average).isEqualTo(sum() / pollutedBlocks());
  }

  @Test
  void aCityOfWoodsAloneHasNoAverage() {
    fill(14, 28, WOODS);

    assertThat(averageWithTheRule(/* rule= */ true)).isZero();
  }
}
