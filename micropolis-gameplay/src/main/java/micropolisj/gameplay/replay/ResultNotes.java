package micropolisj.gameplay.replay;

import com.google.common.collect.Sets;
import com.google.common.primitives.Ints;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import org.jspecify.annotations.Nullable;

/** Notes the results of a run while it is replayed, as the game does while it is played. */
final class ResultNotes {

  private static final Set<MicropolisMessage> RACES =
      Sets.immutableEnumSet(
          MicropolisMessage.POP_10K_REACHED,
          MicropolisMessage.POP_50K_REACHED,
          MicropolisMessage.POP_100K_REACHED);

  private final Map<MicropolisMessage, ReplayedValue> weeksToPopulation =
      new EnumMap<>(MicropolisMessage.class);

  private @Nullable ReplayedValue scenarioWin;

  private int unaidedYears;

  /** The simulation or the player changed the city, and the run is now this. */
  void ranOn(RunState run) {
    if (!run.hasAids()) {
      unaidedYears = run.years().size();
    }
  }

  /**
   * The city reported something.
   *
   * @param week the city time
   * @param points the points of the last evaluation
   */
  void heard(MicropolisMessage message, RunState run, int week, long points) {
    if (RACES.contains(message) && isOnAnOrdinaryMap(run)) {
      int weeks = Math.max(0, week - run.startWeek());
      weeksToPopulation.putIfAbsent(message, new ReplayedValue(weeks, run.hasAids()));
    } else if (message == MicropolisMessage.SCENARIO_WON
        && run.start() == RunStart.SCENARIO
        && scenarioWin == null) {
      scenarioWin = new ReplayedValue(Ints.saturatedCast(points), run.hasAids());
    }
  }

  ReplayResult result(RunState run, String citySha256) {
    return new ReplayResult(run, unaidedYears, weeksToPopulation, scenarioWin, citySha256);
  }

  private static boolean isOnAnOrdinaryMap(RunState run) {
    return run.start() == RunStart.NEW_MAP || run.start() == RunStart.CHALLENGE;
  }
}
