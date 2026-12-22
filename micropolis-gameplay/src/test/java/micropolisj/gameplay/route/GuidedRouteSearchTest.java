package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** The search guided by a distance field takes exactly the routes of the search without one. */
class GuidedRouteSearchTest {

  private static final int WIDTH = 17;
  private static final int HEIGHT = 13;
  private static final int GRIDS = 400;
  private static final int SEARCHES = 8;
  private static final int MOST_STARTS = 4;
  private static final int LONGEST_WALK = 6;

  private final RouteSearch search = new RouteSearch(WIDTH, HEIGHT);
  private final DistanceFields fields = new DistanceFields(WIDTH, HEIGHT);

  private String routeOf(int length) {
    return IntStream.range(0, length)
        .mapToObj(step -> search.routeX(step) + "," + search.routeY(step))
        .toList()
        .toString();
  }

  /** Some passable cells of one row, as the starts of a trip are. */
  private static RouteStarts randomStarts(Random random, RouteGrid grid) {
    RouteStarts starts = new RouteStarts(MOST_STARTS);
    int count = 1 + random.nextInt(MOST_STARTS);
    int row = random.nextInt(HEIGHT);
    int column = random.nextInt(WIDTH - MOST_STARTS);
    for (int x = column; x < column + count; x++) {
      if (grid.costOf(x, row) > 0) {
        starts.add(x, row, random.nextInt(LONGEST_WALK + 1));
      }
    }
    return starts;
  }

  /**
   * The routes of many searches over many grids, with the field of each grid before it worsened.
   */
  private List<String> routes(boolean guided, int maxSteps, boolean worsened) {
    List<String> routes = new ArrayList<>();
    for (int seed = 0; seed < GRIDS; seed++) {
      addRoutes(routes, seed, guided, maxSteps, worsened);
    }
    return routes;
  }

  private void addRoutes(
      List<String> routes, int seed, boolean guided, int maxSteps, boolean worsened) {
    Random random = new Random(seed);
    MutableRouteGrid grid = new MutableRouteGrid(WIDTH, HEIGHT, random);
    int[] field = new int[WIDTH * HEIGHT];
    fields.fill(field, grid);
    if (worsened) {
      grid.worsen(random);
    }
    RemainingCosts remaining = guided ? cell -> field[cell] : RemainingCosts.NONE;
    for (int run = 0; run < SEARCHES; run++) {
      RouteStarts starts = randomStarts(random, grid);
      routes.add(routeOf(search.search(starts, grid, maxSteps, remaining)));
    }
  }

  @Test
  void takesTheSameRoutes() {
    assertThat(routes(/* guided= */ true, 100, /* worsened= */ false))
        .isEqualTo(routes(/* guided= */ false, 100, /* worsened= */ false));
  }

  @Test
  void takesTheSameRoutesWithFewSteps() {
    assertThat(routes(/* guided= */ true, 6, /* worsened= */ false))
        .isEqualTo(routes(/* guided= */ false, 6, /* worsened= */ false));
  }

  @Test
  void takesTheSameRoutesAfterCellsGotDearerAndGoalsVanished() {
    assertThat(routes(/* guided= */ true, 100, /* worsened= */ true))
        .isEqualTo(routes(/* guided= */ false, 100, /* worsened= */ true));
  }

  @Test
  void takesTheSameRoutesAfterWorseningWithFewSteps() {
    assertThat(routes(/* guided= */ true, 6, /* worsened= */ true))
        .isEqualTo(routes(/* guided= */ false, 6, /* worsened= */ true));
  }
}
