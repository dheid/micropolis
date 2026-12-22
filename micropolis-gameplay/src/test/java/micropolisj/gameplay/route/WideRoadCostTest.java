package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The cost of a step onto a wide road (#399). */
class WideRoadCostTest {

  private final CityParts parts = TownFixture.flatParts(1);

  WideRoadCostTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getMap().setTile(3, 3, WIDE_ROADS);
    parts.getMap().setTile(4, 3, ROADS);
  }

  private int costAt(int x) {
    return new CongestedRoads(
            new TripRoads(parts.getMap()).gridFor(ZoneType.RESIDENTIAL),
            parts.getMap(),
            parts.getScans(),
            parts.getSettings())
        .costOf(x, 3);
  }

  @Test
  void aStepOntoAWideRoadCosts7() {
    assertThat(costAt(3)).isEqualTo(7);
  }

  @Test
  void aStepOntoANormalRoadCosts10() {
    assertThat(costAt(4)).isEqualTo(10);
  }

  @Test
  void withoutCheapestRoutesAWideRoadCosts10() {
    parts.getSettings().switchRule(CityRule.CHEAPEST_ROUTES, /* on= */ false);

    assertThat(costAt(3)).isEqualTo(10);
  }

  @Test
  void bareGroundStaysImpassable() {
    assertThat(costAt(5)).isZero();
  }
}
