package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The cheaper step on a rail between stations (#400). */
class StationRouteChoiceTest {

  private static final int LINE_X = 33;

  private final CityParts parts = TownFixture.flatParts(1);
  private final RoadBuilder roads = new RoadBuilder(parts);
  private final StationTown town = new StationTown(parts, roads);

  /** A straight road, and beside it a line that is longer in tiles but cheaper. */
  StationRouteChoiceTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.CONGESTION_COSTS, /* on= */ false);
    roads.column(StationTown.ZONE, 4, 28);
    roads.row(28, 31, 31);
    town.station(LINE_X, 27);
    roads.railColumn(LINE_X, 8, 25);
    town.station(LINE_X, 6);
    roads.row(5, 31, 31);
    parts.getMap().setTile(StationTown.ZONE, StationTown.END_Y, COMBASE);
  }

  @Test
  void aTripRidesTheLongerLineBecauseARailStepIsCheaper() {
    town.makeTraffic();

    assertThat(parts.getScans().getRailDensity().valueAt(LINE_X, 16)).isPositive();
  }
}
