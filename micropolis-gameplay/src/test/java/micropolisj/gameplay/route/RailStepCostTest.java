package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.HRAILROAD;
import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.ZoneType;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The cost of a tile of rail with {@link CityRule#TRAIN_STATIONS} (#400). */
class RailStepCostTest {

  private final CityParts parts = TownFixture.flatParts(1);

  RailStepCostTest() {
    parts.getSettings().setMode(GameMode.MODERN);
  }

  private RouteGrid grid() {
    return new CongestedRoads(
        TripRoads.forCity(parts.getMap(), parts.getSettings()).gridFor(ZoneType.RESIDENTIAL),
        parts.getMap(),
        parts.getScans(),
        parts.getSettings());
  }

  @Test
  void aRailStepCostsHalfARoadStep() {
    parts.getMap().setTile(30, 30, LHRAIL);

    assertThat(grid().costOf(30, 30)).isEqualTo(5);
  }

  @Test
  void aRailStepCostsAsMuchAsARoadStepWithoutTheStationRule() {
    parts.getSettings().switchRule(CityRule.TRAIN_STATIONS, /* on= */ false);
    parts.getMap().setTile(30, 30, LHRAIL);

    assertThat(grid().costOf(30, 30)).isEqualTo(TripRoads.STEP_COST);
  }

  @Test
  void aTrainPassesALevelCrossingForARailStep() {
    parts.getMap().setTile(30, 30, HRAILROAD);

    assertThat(grid().secondCostOf(30, 30)).isEqualTo(5);
  }
}
