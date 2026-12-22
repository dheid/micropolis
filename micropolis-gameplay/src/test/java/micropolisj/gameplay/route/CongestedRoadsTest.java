package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.LHRAIL;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class CongestedRoadsTest {

  private static final int BASE_COST = 10;

  private final CityParts parts = TownFixture.flatParts(1);

  /** Every cell but the column 0 is passable. */
  private final RouteGrid roads =
      new RouteGrid() {
        @Override
        public int costOf(int x, int y) {
          return x == 0 ? 0 : BASE_COST;
        }

        @Override
        public boolean isGoal(int x, int y) {
          return x == 1;
        }
      };

  private final CongestedRoads congested =
      new CongestedRoads(roads, parts.getMap(), parts.getScans(), parts.getSettings());

  /**
   * The modern mode of this test without the cheaper rails, see {@link RailStepCostTest} for them.
   */
  private void modernWithoutStations() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.TRAIN_STATIONS, /* on= */ false);
  }

  private int costOfJammedTile(char tile, int x) {
    parts.getMap().setTile(x, 2, tile);
    for (int trip = 0; trip < 5; trip++) {
      parts.getScans().getTraffic().addTrip(x, 2, parts.getRandom());
    }
    return congested.costOf(x, 2);
  }

  @Test
  void aJammedRoadCostsFourTimesAnEmptyOne() {
    assertThat(costOfJammedTile(ROADS, 2)).isEqualTo(4 * BASE_COST);
  }

  @Test
  void anEmptyRoadCostsTheBaseCost() {
    parts.getMap().setTile(2, 2, ROADS);

    assertThat(congested.costOf(2, 2)).isEqualTo(BASE_COST);
  }

  @Test
  void aRailBesideAJamCostsTheBaseCost() {
    assertThat(costOfJammedTile(LHRAIL, 2)).isEqualTo(BASE_COST);
  }

  @Test
  void aRailWithACapacityBesideAJamCostsTheBaseCost() {
    modernWithoutStations();

    assertThat(costOfJammedTile(LHRAIL, 2)).isEqualTo(BASE_COST);
  }

  @Test
  void aJammedRailCostsFourTimesAnEmptyOneWithRailCapacity() {
    modernWithoutStations();
    parts.getMap().setTile(2, 2, LHRAIL);
    for (int train = 0; train < 20; train++) {
      parts.getScans().getTraffic().addRailTrip(2, 2);
    }

    assertThat(congested.costOf(2, 2)).isEqualTo(4 * BASE_COST);
  }

  @Test
  void anImpassableCellStaysImpassable() {
    assertThat(costOfJammedTile(ROADS, 0)).isZero();
  }

  @Test
  void theGoalsAreThoseOfTheRoads() {
    assertThat(congested.isGoal(1, 0)).isTrue();
  }
}
