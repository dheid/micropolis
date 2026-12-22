package micropolisj.gameplay.route;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.management.ThreadMXBean;
import java.lang.management.ManagementFactory;
import org.junit.jupiter.api.Test;

class RouteSearchAllocationTest {

  private static final int RUNS = 200;

  @Test
  void searchingARouteAllocatesNothing() {
    RouteSearch search = new RouteSearch(4, 2);
    RouteGrid grid = new ArrayRouteGrid(new int[] {1, 9, 1, -1}, new int[] {1, 1, 1, 1});
    RouteStarts starts = OneStart.startAt(0, 0);
    ThreadMXBean threads = (ThreadMXBean) ManagementFactory.getThreadMXBean();
    for (int i = 0; i < RUNS; i++) {
      search.search(starts, grid, 100);
    }
    long before = threads.getCurrentThreadAllocatedBytes();
    for (int i = 0; i < RUNS; i++) {
      search.search(starts, grid, 100);
    }

    assertThat((threads.getCurrentThreadAllocatedBytes() - before) / RUNS).isLessThan(100);
  }
}
