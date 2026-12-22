package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * A wind plant supplies 30 tiles, itself included, so a line of 29 tiles beside it is powered and
 * the 30th is not. Checked for the walk of the original and the walk from the nearest tiles, the
 * latter also with separate grids, which the walk of the original does not know.
 */
class WindPlantPowerTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  private void windAndLine(boolean nearestFirst, boolean separateGrids) {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.NEAREST_POWER_FIRST, nearestFirst);
    parts.getSettings().switchRule(CityRule.SEPARATE_POWER_GRIDS, separateGrids);
    TownFixture.buildOk(city, MicropolisTool.WIND, 10, 10);
    for (int x = 11; x <= 40; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, 10);
    }
    parts.getPowerGrid().restore();
  }

  @ParameterizedTest
  @CsvSource({"false, false", "true, false", "true, true"})
  void powersTheThirtiethTile(boolean nearestFirst, boolean separateGrids) {
    windAndLine(nearestFirst, separateGrids);

    assertThat(parts.getPowerGrid().isPowered(39, 10)).isTrue();
  }

  @ParameterizedTest
  @CsvSource({"false, false", "true, false", "true, true"})
  void powersNoMoreThanThirtyTiles(boolean nearestFirst, boolean separateGrids) {
    windAndLine(nearestFirst, separateGrids);

    assertThat(parts.getPowerGrid().isPowered(40, 10)).isFalse();
  }

  @ParameterizedTest
  @CsvSource({"false, false", "true, false", "true, true"})
  void suppliesACapacityOf30(boolean nearestFirst, boolean separateGrids) {
    windAndLine(nearestFirst, separateGrids);

    assertThat(parts.getPowerGrid().getPowerCapacity()).isEqualTo(30);
  }
}
