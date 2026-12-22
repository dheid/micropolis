package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.building.MapScan;
import micropolisj.gameplay.modernbuilding.ModernBuildings;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.SiteCheck;
import micropolisj.gameplay.tool.SiteNeed;
import org.junit.jupiter.api.Test;

/** A wind plant in a running city (#398). */
class WindPlantTest {

  private static final int PLANT = 10;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  WindPlantTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.WIND, PLANT, PLANT);
    TownFixture.buildOk(city, MicropolisTool.WIRE, PLANT + 1, PLANT);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, PLANT + 3, PLANT);
  }

  @Test
  void powersAZoneThatIsWiredToItAlone() {
    TownFixture.tick(city, 64);

    assertThat(city.getCityMap().isTilePowered(PLANT + 3, PLANT)).isTrue();
  }

  @Test
  void isAlwaysPowered() {
    TownFixture.tick(city, 64);

    assertThat(city.getCityMap().isTilePowered(PLANT, PLANT)).isTrue();
  }

  @Test
  void isCountedByTheCensus() {
    parts.getCensus().clear();
    new MapScan(parts, ModernBuildings.behaviors(parts)).scan(0, parts.getMap().getWidth());

    assertThat(parts.getCensus().get(CensusCounter.WIND_PLANT)).isEqualTo(1);
  }

  @Test
  void pollutesNothing() {
    TownFixture.tick(city, 64);

    assertThat(city.getMapSource().overlays().pollution().valueAt(PLANT, PLANT)).isZero();
  }

  @Test
  void neverMeltsDown() {
    assertThat(parts.getDisasters().meltdown()).isFalse();
  }

  @Test
  void stillGivesPowerWhenTheRuleIsSwitchedOffLater() {
    parts.getSettings().switchRule(CityRule.WIND_POWER, /* on= */ false);
    TownFixture.tick(city, 64);

    assertThat(city.getCityMap().isTilePowered(PLANT + 3, PLANT)).isTrue();
  }

  @Test
  void isFoundByAZoneThatLooksForPower() {
    parts.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ true);

    assertThat(new SiteCheck(city.getToolTarget()).missingAt(PLANT + 3, PLANT))
        .containsExactly(SiteNeed.ROAD);
  }
}
