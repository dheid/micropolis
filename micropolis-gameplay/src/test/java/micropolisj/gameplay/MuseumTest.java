package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.building.MapScan;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A museum raises the land value around it (#396). */
class MuseumTest {

  /** The residential block beside the museum. */
  private static final int BLOCK_X = 14;

  private static final int BLOCK_Y = 10;

  /** A residential block far from the museum. */
  private static final int FAR = 60;

  /**
   * The city after a few weeks. A fire station in the place of the museum has the same size and
   * moves the center of the city alike, but has no effect on the land value.
   */
  private static CityParts town(MicropolisTool neighbor, boolean power, boolean culture) {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    parts.getSettings().setMode(GameMode.MODERN);
    if (power) {
      TownFixture.buildOk(city, MicropolisTool.SOLAR, 10, BLOCK_Y);
      TownFixture.buildOk(city, MicropolisTool.WIRE, 12, BLOCK_Y);
    }
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, BLOCK_X, BLOCK_Y);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, FAR, FAR);
    TownFixture.buildOk(city, neighbor, BLOCK_X, BLOCK_Y + 3);
    parts.getSettings().switchRule(CityRule.CULTURE, culture);
    TownFixture.tick(city, 64);
    return parts;
  }

  private static int value(CityParts parts) {
    return parts.getScans().getLandValue(BLOCK_X, BLOCK_Y);
  }

  @Test
  void raisesTheLandValueBesideIt() {
    assertThat(value(town(MicropolisTool.MUSEUM, /* power= */ true, /* culture= */ true)))
        .isGreaterThan(value(town(MicropolisTool.FIRE, /* power= */ true, /* culture= */ true)));
  }

  @Test
  void isWorthAboutTwentyFivePointsBesideIt() {
    int with = value(town(MicropolisTool.MUSEUM, /* power= */ true, /* culture= */ true));
    int without = value(town(MicropolisTool.FIRE, /* power= */ true, /* culture= */ true));

    assertThat(with - without).isBetween(20, 30);
  }

  @Test
  void leavesADistantBlockAlone() {
    assertThat(
            town(MicropolisTool.MUSEUM, /* power= */ true, /* culture= */ true)
                .getScans()
                .getLandValue(FAR, FAR))
        .isEqualTo(
            town(MicropolisTool.FIRE, /* power= */ true, /* culture= */ true)
                .getScans()
                .getLandValue(FAR, FAR));
  }

  @Test
  void raisesNothingWithoutPower() {
    assertThat(value(town(MicropolisTool.MUSEUM, /* power= */ false, /* culture= */ true)))
        .isEqualTo(value(town(MicropolisTool.FIRE, /* power= */ false, /* culture= */ true)));
  }

  @Test
  void raisesNothingWhileTheRuleIsOff() {
    assertThat(value(town(MicropolisTool.MUSEUM, /* power= */ true, /* culture= */ false)))
        .isEqualTo(value(town(MicropolisTool.FIRE, /* power= */ true, /* culture= */ false)));
  }

  @Test
  void isCountedByTheCensus() {
    CityParts parts = town(MicropolisTool.MUSEUM, /* power= */ true, /* culture= */ true);
    parts.getCensus().clear();
    new MapScan(parts, ModernBuildings.behaviors(parts)).scan(0, parts.getMap().getWidth());

    assertThat(parts.getCensus().get(CensusCounter.MUSEUM)).isEqualTo(1);
  }
}
