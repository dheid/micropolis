package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Which cells the last search of a {@link RouteSearch} reached. */
class RouteSearchReachedTest {

  private final RouteSearch search = new RouteSearch(5, 1);

  private void searchFrom(int column) {
    search.search(column, 0, new ArrayRouteGrid(new int[] {1, 1, 0, 1, 1}), 100);
  }

  @Test
  void reachesTheCellsOfItsRoad() {
    searchFrom(0);

    assertThat(search.hasReached(1, 0)).isTrue();
  }

  @Test
  void forgetsTheCellsOfTheSearchBefore() {
    searchFrom(0);
    searchFrom(3);

    assertThat(search.hasReached(1, 0)).isFalse();
  }

  @Test
  void hasReachedNothingBeforeTheFirstSearch() {
    assertThat(search.hasReached(0, 0)).isFalse();
  }
}
