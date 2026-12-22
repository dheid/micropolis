package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A city with a police and a fire station, whose demand is updated in its second week. */
class ServicesAttractTest {

  private static int residentialDemand(boolean rule) {
    CityParts parts = TownFixture.flatParts(1);
    City city = new City(parts);
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.SERVICES_ATTRACT, rule);
    TownFixture.buildOk(city, MicropolisTool.POLICE, 20, 20);
    TownFixture.buildOk(city, MicropolisTool.FIRE, 30, 20);
    while (parts.getClock().getCityTime() < 2) {
      city.getSimulation().step().animate();
    }
    return city.getDemand().getResValve();
  }

  @Test
  void theDemandFeelsOnePercentLessTax() {
    // one percent less tax is worth 30 points of demand at a tax effect of 7 on the easy level
    assertThat(residentialDemand(true) - residentialDemand(false)).isEqualTo(30);
  }
}
