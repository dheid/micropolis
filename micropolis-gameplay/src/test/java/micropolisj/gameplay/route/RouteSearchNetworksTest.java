package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RouteSearchNetworksTest {

  private static final int MAX_STEPS = 10;

  private static int lengthOf(String row) {
    return new RouteSearch(row.length(), 1)
        .search(OneStart.startAt(0, 0), new TwoNetworkGrid(row), MAX_STEPS);
  }

  @Test
  void aStepTheGridForbidsIsNotTaken() {
    assertThat(lengthOf("abB")).isZero();
  }

  @Test
  void aRouteCannotChangeItsNetworkAtACrossing() {
    assertThat(lengthOf("a+B")).isZero();
  }

  @Test
  void aRoutePassesACrossingTheSecondWay() {
    assertThat(lengthOf("b+B")).isEqualTo(3);
  }

  @Test
  void theDistanceFieldCountsTheCheaperWayOfACrossing() {
    int[] field = new int[3];

    new DistanceFields(3, 1).fill(field, new TwoNetworkGrid("b+B"));

    assertThat(field).containsExactly(15, 10, 0);
  }
}
