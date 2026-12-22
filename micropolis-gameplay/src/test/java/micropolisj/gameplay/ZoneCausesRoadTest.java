package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

/**
 * The causes of a zone in a city with {@link CityRule#ZONES_NEED_ROADS} and without {@link
 * CityRule#CHEAPEST_ROUTES}.
 */
class ZoneCausesRoadTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  ZoneCausesRoadTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ true);
    parts.getSettings().switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ false);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);
  }

  private List<ZoneCause> causes() {
    return city.getZoneQuery().statusAt(X, Y).getCauses();
  }

  @Test
  void namesAMissingRoad() {
    assertThat(causes()).first().isEqualTo(ZoneCause.NO_ROAD);
  }

  @Test
  void namesOnlyTheRoadWhereNobodyWalksToStations() {
    parts.getSettings().switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ true);
    parts.getSettings().switchRule(CityRule.WALK_TO_STATIONS, /* on= */ false);

    assertThat(causes()).first().isEqualTo(ZoneCause.NO_ROAD);
  }

  @Test
  void namesNoMissingDestinationForADeadEndRoad() {
    for (int x = X - 1; x <= X + 3; x++) {
      parts.getMap().setTile(x, Y + 2, ROADS);
    }

    assertThat(causes()).doesNotContain(ZoneCause.NO_ROAD, ZoneCause.NO_DESTINATION_IN_REACH);
  }
}
