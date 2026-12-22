package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** A search from both ends of a street with a goal in the middle. */
class SeveralStartsTest {

  private final RouteSearch search = new RouteSearch(5, 1);
  private final RouteStarts bothEnds = new RouteStarts(2);

  SeveralStartsTest() {
    bothEnds.add(0, 0);
    bothEnds.add(4, 0);
  }

  private int startOfTheRouteOver(int... costs) {
    search.search(bothEnds, new ArrayRouteGrid(costs), 10);
    return search.routeX(0);
  }

  @Test
  void theRouteBeginsAtTheStartWithTheCheaperWay() {
    assertThat(startOfTheRouteOver(1, 9, -1, 1, 1)).isEqualTo(4);
  }

  @Test
  void aDearStartIsLeftForACheapOne() {
    assertThat(startOfTheRouteOver(9, 1, -1, 1, 1)).isEqualTo(4);
  }

  @Test
  void ofTwoEqualStartsTheOneWithTheSmallerXIsTaken() {
    assertThat(startOfTheRouteOver(1, 1, -1, 1, 1)).isZero();
  }

  @Test
  void theOtherStartIsTakenWhereTheFirstIsCutOff() {
    assertThat(startOfTheRouteOver(1, 0, -1, 1, 1)).isEqualTo(4);
  }

  @Test
  void noStartFindsNoRoute() {
    bothEnds.clear();

    assertThat(search.search(bothEnds, new ArrayRouteGrid(new int[] {1, 1, -1, 1, 1}), 10))
        .isZero();
  }
}
