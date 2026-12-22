package micropolisj.gameplay;

import static micropolisj.gameplay.RouteTown.LAST_X;
import static micropolisj.gameplay.RouteTown.ROAD_Y;
import static micropolisj.gameplay.RouteTown.X;
import static micropolisj.gameplay.RouteTown.Y;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** Where the route of a zone follows a jam, and where there is none (#1278). */
class ZoneRouteRulesTest {
  private static final int POLICE_X = X + 10;

  private final RouteTown town = new RouteTown();

  @Test
  void aJamMakesTheRouteTheDetour() {
    town.straightRoadToAShop();
    town.detour();
    town.jamStraightRoad();

    assertThat(town.route()).last().isEqualTo(new CityLocation(LAST_X + 1, ROAD_Y + 1));
  }

  @Test
  void theRouteHoldsOnToAJammedRoadWithoutTheRule() {
    town.getParts().getSettings().switchRule(CityRule.CONGESTION_COSTS, /* on= */ false);
    town.straightRoadToAShop();
    town.detour();
    town.jamStraightRoad();

    assertThat(town.route()).last().isEqualTo(new CityLocation(LAST_X, ROAD_Y));
  }

  @Test
  void withoutCheapestRoutesThereIsNoRoute() {
    town.getParts().getSettings().switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ false);
    town.straightRoadToAShop();

    assertThat(town.route()).isEmpty();
  }

  @Test
  void aRoadHasNoRoute() {
    town.straightRoadToAShop();

    assertThat(town.getCity().getZoneQuery().statusAt(X + 2, ROAD_Y).getRoute()).isEmpty();
  }

  @Test
  void aPoliceStationHasNoRoute() {
    TownFixture.buildOk(town.getCity(), MicropolisTool.POLICE, POLICE_X, Y);
    town.straightRoadToAShop();

    assertThat(town.getCity().getZoneQuery().statusAt(POLICE_X, Y).getRoute()).isEmpty();
  }

  @Test
  void theClassicModeHasNoRoute() {
    town.getParts().getSettings().setMode(GameMode.CLASSIC);
    town.straightRoadToAShop();

    assertThat(town.route()).isEmpty();
  }
}
