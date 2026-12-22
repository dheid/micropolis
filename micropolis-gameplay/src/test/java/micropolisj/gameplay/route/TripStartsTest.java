package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The places around a zone where its trips may start. */
class TripStartsTest {

  private static final int ZONE_X = 30;
  private static final int ZONE_Y = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final TripStarts starts =
      new TripStarts(new TripRoads(parts.getMap()), parts.getSettings());

  /** One tile of road in the north and one in the east of the zone. */
  TripStartsTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getMap().setTile(ZONE_X, ZONE_Y - 2, ROADS);
    parts.getMap().setTile(ZONE_X + 2, ZONE_Y, ROADS);
  }

  private List<String> startsAround(int x, int y) {
    RouteStarts around = starts.around(x, y);
    return IntStream.range(0, around.getCount())
        .mapToObj(start -> around.columnOf(start) + "," + around.rowOf(start))
        .toList();
  }

  @Test
  void aTripMayStartOnEveryRoadAroundTheZone() {
    assertThat(startsAround(ZONE_X, ZONE_Y)).containsExactly("30,28", "32,30");
  }

  @Test
  void withoutTheRuleItStartsOnTheFirstRoad() {
    parts.getSettings().switchRule(CityRule.TRIPS_USE_ALL_ROADS, /* on= */ false);

    assertThat(startsAround(ZONE_X, ZONE_Y)).containsExactly("30,28");
  }

  @Test
  void aZoneWithoutARoadHasNoStart() {
    startsAround(ZONE_X, ZONE_Y);

    assertThat(startsAround(ZONE_X + 20, ZONE_Y)).isEmpty();
  }
}
