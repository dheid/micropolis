package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** An open-air stage and a large park raise the land value, less than a museum (#1141). */
class CultureBuildingValueTest {

  /** The residential block beside the building. */
  private static final int BLOCK_X = 14;

  private static final int BLOCK_Y = 10;

  /**
   * The land value beside the neighbor after a few weeks. A fire station has the same size as the
   * culture buildings and no effect on the land value.
   */
  private static int value(MicropolisTool neighbor, boolean power, boolean culture) {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getSettings().setMode(GameMode.MODERN);
    if (power) {
      TownFixture.buildOk(city, MicropolisTool.SOLAR, 10, BLOCK_Y);
      TownFixture.buildOk(city, MicropolisTool.WIRE, 12, BLOCK_Y);
    }
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, BLOCK_X, BLOCK_Y);
    TownFixture.buildOk(city, neighbor, BLOCK_X, BLOCK_Y + 3);
    parts.getSettings().switchRule(CityRule.CULTURE, culture);
    TownFixture.tick(city, 64);
    return parts.getScans().getLandValue(BLOCK_X, BLOCK_Y);
  }

  private static int gain(MicropolisTool building, boolean power) {
    return value(building, power, /* culture= */ true)
        - value(MicropolisTool.FIRE, power, /* culture= */ true);
  }

  @Test
  void aMuseumIsWorthMoreThanAStage() {
    assertThat(gain(MicropolisTool.MUSEUM, /* power= */ true))
        .isGreaterThan(gain(MicropolisTool.STAGE, /* power= */ true));
  }

  @Test
  void aStageIsWorthMoreThanALargePark() {
    assertThat(gain(MicropolisTool.STAGE, /* power= */ true))
        .isGreaterThan(gain(MicropolisTool.LARGE_PARK, /* power= */ true));
  }

  @Test
  void aStageIsWorthAboutNineteenPointsBesideIt() {
    assertThat(gain(MicropolisTool.STAGE, /* power= */ true)).isBetween(14, 24);
  }

  @Test
  void aLargeParkIsWorthAboutThirteenPointsBesideIt() {
    assertThat(gain(MicropolisTool.LARGE_PARK, /* power= */ true)).isBetween(9, 17);
  }

  @Test
  void aStageRaisesNothingWithoutPower() {
    assertThat(gain(MicropolisTool.STAGE, /* power= */ false)).isZero();
  }

  @Test
  void aLargeParkNeedsNoPower() {
    assertThat(gain(MicropolisTool.LARGE_PARK, /* power= */ false)).isBetween(9, 17);
  }

  @Test
  void aStageRaisesNothingWhileTheRuleIsOff() {
    assertThat(value(MicropolisTool.STAGE, /* power= */ true, /* culture= */ false))
        .isEqualTo(value(MicropolisTool.FIRE, /* power= */ true, /* culture= */ false));
  }

  @Test
  void aLargeParkRaisesNothingWhileTheRuleIsOff() {
    assertThat(value(MicropolisTool.LARGE_PARK, /* power= */ true, /* culture= */ false))
        .isEqualTo(value(MicropolisTool.FIRE, /* power= */ true, /* culture= */ false));
  }
}
