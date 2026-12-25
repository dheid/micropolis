package micropolisj.gameplay.run;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.setting.GameMode;

/** Runs for tests. */
public final class RunStates {

  private RunStates() {}

  /** A run on a new map that has closed no year yet. */
  public static RunState fresh() {
    return withYears(List.of());
  }

  /** A run on a new map that began at the given level and has closed no year yet. */
  public static RunState atLevel(int level) {
    return new RunState(1, RunStart.NEW_MAP, 5, 0, level, GameMode.CLASSIC, Set.of(), List.of());
  }

  /** A run on a new map that has closed the given number of equal years. */
  static RunState after(int years) {
    return withYears(Collections.nCopies(years, new RunYear(100, 500)));
  }

  private static RunState withYears(List<RunYear> years) {
    return new RunState(1, RunStart.NEW_MAP, 5, 0, 0, GameMode.CLASSIC, Set.of(), years);
  }
}
