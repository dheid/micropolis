package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** A corridor of 40 cells, of which a field is built after more than 5 expanded cells. */
class GuidedGridTest {

  private static final int WIDTH = 40;
  private static final int MIDDLE = 20;

  private final int[] corridor = IntStream.range(0, WIDTH).map(x -> x == 39 ? -1 : 1).toArray();
  private final AtomicLong reliefs = new AtomicLong();
  private final RouteSearch routes = new RouteSearch(WIDTH, 1);
  private final GuidedGrid guided =
      new GuidedGrid(
          new ArrayRouteGrid(corridor), new DistanceFields(WIDTH, 1), reliefs::get, WIDTH);

  private int expandedCells(int startX) {
    guided.search(routes, OneStart.startAt(startX, 0), 100);
    return routes.getExpandedCells();
  }

  @Test
  void searchesPlainlyFirst() {
    assertThat(expandedCells(MIDDLE)).isEqualTo(39);
  }

  @Test
  void followsAFieldOnceItExpandedEnough() {
    expandedCells(MIDDLE);

    assertThat(expandedCells(MIDDLE)).isEqualTo(20);
  }

  @Test
  void buildsNoFieldBelowTheThreshold() {
    expandedCells(37);

    assertThat(expandedCells(37)).isEqualTo(5);
  }

  @Test
  void addsUpSmallSearchesToTheThreshold() {
    expandedCells(38);
    expandedCells(38);

    assertThat(expandedCells(MIDDLE)).isEqualTo(20);
  }

  @Test
  void searchesPlainlyAgainAfterARelief() {
    expandedCells(MIDDLE);
    expandedCells(MIDDLE);
    reliefs.incrementAndGet();

    assertThat(expandedCells(MIDDLE)).isEqualTo(39);
  }

  @Test
  void findsANearerGoalAfterARelief() {
    expandedCells(MIDDLE);
    expandedCells(MIDDLE);
    corridor[0] = -1;
    reliefs.incrementAndGet();
    expandedCells(1);
    expandedCells(MIDDLE);

    assertThat(guided.search(routes, OneStart.startAt(2, 0), 100)).isEqualTo(3);
  }
}
