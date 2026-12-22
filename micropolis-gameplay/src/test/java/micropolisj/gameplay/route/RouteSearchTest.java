package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class RouteSearchTest {

  private static List<String> route(
      RouteSearch search, int startX, int startY, RouteGrid grid, int maxSteps) {
    int length = search.search(OneStart.startAt(startX, startY), grid, maxSteps);
    return IntStream.range(0, length)
        .mapToObj(step -> search.routeX(step) + "," + search.routeY(step))
        .toList();
  }

  @Test
  void followsACorridorToTheGoal() {
    RouteGrid corridor = new ArrayRouteGrid(new int[] {1, 1, 1, 1, 1, -1});

    assertThat(route(new RouteSearch(6, 1), 0, 0, corridor, 100))
        .containsExactly("0,0", "1,0", "2,0", "3,0", "4,0", "5,0");
  }

  @Test
  void takesTheCheaperWayAlthoughItHasMoreCells() {
    RouteGrid grid = new ArrayRouteGrid(new int[] {1, 9, -1}, new int[] {1, 1, 1});

    assertThat(route(new RouteSearch(3, 2), 0, 0, grid, 100))
        .containsExactly("0,0", "0,1", "1,1", "2,1", "2,0");
  }

  @Test
  void reachesTheGoalWithTheSmallerYOfTwoAtTheSameCost() {
    RouteGrid grid =
        new ArrayRouteGrid(new int[] {0, 0, -1}, new int[] {1, 1, 1}, new int[] {-1, 0, 0});

    assertThat(route(new RouteSearch(3, 3), 1, 1, grid, 100)).last().isEqualTo("2,0");
  }

  @Test
  void reachesTheGoalWithTheSmallerXOfTwoInTheSameRow() {
    RouteGrid grid = new ArrayRouteGrid(new int[] {-1, 1, 1, 1, -1});

    assertThat(route(new RouteSearch(5, 1), 2, 0, grid, 100)).last().isEqualTo("0,0");
  }

  @Test
  void startsOnAGoalWithARouteOfOneCell() {
    RouteGrid grid = new ArrayRouteGrid(new int[] {-1, -1});

    assertThat(route(new RouteSearch(2, 1), 1, 0, grid, 0)).containsExactly("1,0");
  }

  @Test
  void findsNoGoalBehindACellThatIsNotPassable() {
    RouteGrid grid = new ArrayRouteGrid(new int[] {1, 0, -1});

    assertThat(new RouteSearch(3, 1).search(OneStart.startAt(0, 0), grid, 100)).isZero();
  }

  @Test
  void findsTheSameRouteAgainAfterAnotherSearch() {
    RouteGrid grid = new ArrayRouteGrid(new int[] {1, 9, -1}, new int[] {1, 1, 1});
    RouteSearch used = new RouteSearch(3, 2);
    used.search(OneStart.startAt(2, 1), grid, 100);

    assertThat(route(used, 0, 0, grid, 100))
        .isEqualTo(route(new RouteSearch(3, 2), 0, 0, grid, 100));
  }

  @Test
  void rejectsAStepOutsideTheRoute() {
    RouteSearch search = new RouteSearch(2, 1);
    search.search(OneStart.startAt(0, 0), new ArrayRouteGrid(new int[] {1, -1}), 100);

    assertThatThrownBy(() -> search.routeX(2)).isInstanceOf(IndexOutOfBoundsException.class);
  }
}
