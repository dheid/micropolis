package micropolisj.presentation.client.score.keeping;

import java.util.Collections;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.setting.GameMode;

/** Runs for the tests of this package: each year is worth 1000 points. */
final class FakeRuns {

  private FakeRuns() {}

  static RunState state(RunStart start, int years, Set<RunAid> aids) {
    return new RunState(
        5,
        start,
        99,
        10,
        1,
        GameMode.MODERN,
        Set.of(),
        Collections.nCopies(years, new RunYear(2000, 500)),
        aids,
        0);
  }
}
