package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** A cell dearer than the buckets of a field, as the traffic of a damaged file can make one. */
class DearCellSearchTest {

  private static final RouteGrid DETOUR =
      new ArrayRouteGrid(new int[] {10, 200, -10}, new int[] {10, 10, 10});

  private static final RouteGrid NO_DETOUR = new ArrayRouteGrid(new int[] {10, 200, -10});

  private static List<String> guidedRoute(RouteGrid grid, int height) {
    RouteSearch routes = new RouteSearch(3, height);
    GuidedGrid guided =
        new GuidedGrid(grid, new DistanceFields(3, height), () -> 0, /* size= */ 3 * height);
    // the first search expands enough for the second one to follow a field
    guided.search(routes, OneStart.startAt(0, 0), 100);
    return route(routes, guided.search(routes, OneStart.startAt(0, 0), 100));
  }

  private static List<String> plainRoute(RouteGrid grid, int height) {
    RouteSearch routes = new RouteSearch(3, height);
    return route(routes, routes.search(OneStart.startAt(0, 0), grid, 100));
  }

  private static List<String> route(RouteSearch routes, int length) {
    return IntStream.range(0, length)
        .mapToObj(step -> routes.routeX(step) + "," + routes.routeY(step))
        .toList();
  }

  @Test
  void goesAroundADearCellAsThePlainSearchDoes() {
    assertThat(guidedRoute(DETOUR, 2)).isEqualTo(plainRoute(DETOUR, 2));
  }

  @Test
  void goesThroughADearCellWithoutADetourAsThePlainSearchDoes() {
    assertThat(guidedRoute(NO_DETOUR, 1)).isEqualTo(plainRoute(NO_DETOUR, 1));
  }
}
