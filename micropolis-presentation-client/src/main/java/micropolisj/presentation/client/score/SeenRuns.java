package micropolisj.presentation.client.score;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * How far the last 200 runs had come when one of their cities was last written, so that an older
 * file of a run can be told from the latest one.
 */
public final class SeenRuns {

  private static final int MOST = 200;

  /** The years of each run, the run written longest ago first. */
  private final Map<Long, Integer> years = new LinkedHashMap<>();

  /**
   * Notes that a city of the run was written with the given number of years. The number of a run
   * never falls, and a run without a year yet needs no memory.
   *
   * @return whether the number of the run rose, so that it is worth writing down
   */
  public boolean keep(long runId, int closed) {
    if (closed <= 0) {
      return false;
    }
    Integer before = years.remove(runId);
    int most = before == null ? closed : Math.max(before, closed);
    years.put(runId, most);
    if (years.size() > MOST) {
      years.remove(years.keySet().iterator().next());
    }
    return before == null || most > before;
  }

  /** Whether a city of the run was written with more years than these. */
  public boolean isBehind(long runId, int closed) {
    return closed < years.getOrDefault(runId, 0);
  }

  /** The runs, the one written longest ago first. */
  List<SeenRun> all() {
    return years.entrySet().stream().map(run -> new SeenRun(run.getKey(), run.getValue())).toList();
  }
}
