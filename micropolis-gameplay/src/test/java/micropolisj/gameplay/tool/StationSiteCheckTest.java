package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** A zone beside a rail only, at 30/30, with the station rule (#400). */
class StationSiteCheckTest {

  private final City city = TownFixture.flatCity(1);

  StationSiteCheckTest() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ true);
    TownFixture.buildOk(city, MicropolisTool.RAIL, 30, 28);
  }

  private SiteCheck site() {
    return new SiteCheck(city.getToolTarget());
  }

  /** Trips start on no rail, so the zone would have no way out. */
  @Test
  void missesARoadBesideARailOnly() {
    assertThat(site().missingAt(30, 30)).contains(SiteNeed.ROAD);
  }

  /** The random walk of the original cannot plan a change of network. */
  @Test
  void findsTheRailWithoutCheapestRoutes() {
    city.getSettings().switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ false);

    assertThat(site().missingAt(30, 30)).doesNotContain(SiteNeed.ROAD);
  }
}
