package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The visits of a city with {@link CityRule#VISITS_DRIVE_GROWTH}. */
class VisitTrafficTest {

  private static final int ZONE = 30;
  private static final int ROAD_X = 29;
  private static final int START_Y = 28;
  private static final int END_Y = 20;

  private final CityParts parts = TownFixture.flatParts(1);

  VisitTrafficTest() {
    parts.getSettings().setMode(GameMode.MODERN);
  }

  private void driveToTheShop() {
    for (int y = END_Y; y <= START_Y; y++) {
      parts.getMap().setTile(ROAD_X, y, ROADS);
    }
    parts.getMap().setTile(ROAD_X, END_Y - 1, COMBASE);
    new TrafficGen(parts).makeTraffic(ZoneType.RESIDENTIAL, ZONE, ZONE);
  }

  private int visitsAtTheEnd() {
    return parts.getScans().getVisits().valueAt(ROAD_X, END_Y);
  }

  @Test
  void aTripCountsAsAVisitWhereItEnds() {
    driveToTheShop();

    assertThat(visitsAtTheEnd()).isEqualTo(16);
  }

  @Test
  void withoutTheRuleNoVisitIsCounted() {
    parts.getSettings().switchRule(CityRule.VISITS_DRIVE_GROWTH, /* on= */ false);

    driveToTheShop();

    assertThat(visitsAtTheEnd()).isZero();
  }

  @Test
  void theClassicModeCountsNoVisit() {
    parts.getSettings().setMode(GameMode.CLASSIC);

    driveToTheShop();

    assertThat(visitsAtTheEnd()).isZero();
  }
}
