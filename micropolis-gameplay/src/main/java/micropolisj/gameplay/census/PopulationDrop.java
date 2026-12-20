package micropolisj.gameplay.census;

import java.util.Optional;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import org.jspecify.annotations.Nullable;

/**
 * Notices when the population falls sharply and names the problem that most likely caused it, so
 * that the player knows what to do instead of watching the city shrink.
 */
final class PopulationDrop implements Checkpointed {

  /** Below this population a town loses people all the time, so that no drop is worth a notice. */
  private static final int MIN_POPULATION = 500;

  /** The share of the population that must be lost between two checks to count as a drop. */
  private static final int MIN_LOSS_PERCENT = 10;

  /** The same explanation is not repeated within a year while the population keeps falling. */
  private static final int WEEKS_BEFORE_REPEAT = 52;

  private @Nullable MicropolisMessage lastExplanation;
  private int lastExplanationWeek;

  /** The explanation of the change from one population to the next, if it is a sharp drop. */
  Optional<MicropolisMessage> explain(int before, int now, Situation situation) {
    if (!isSharpDrop(before, now)) {
      return Optional.empty();
    }
    MicropolisMessage explanation = causeIn(situation);
    int week = situation.city().cityTime();
    if (explanation == lastExplanation && !isRepeatDue(week)) {
      return Optional.empty();
    }
    lastExplanation = explanation;
    lastExplanationWeek = week;
    return Optional.of(explanation);
  }

  private static boolean isSharpDrop(int before, int now) {
    return before >= MIN_POPULATION && (before - now) * 100L >= (long) before * MIN_LOSS_PERCENT;
  }

  /** Whether a year has passed, or the clock was set back by another city. */
  private boolean isRepeatDue(int week) {
    return week < lastExplanationWeek || week - lastExplanationWeek >= WEEKS_BEFORE_REPEAT;
  }

  /** The problems in the order in which they hurt a city. */
  private static MicropolisMessage causeIn(Situation situation) {
    if (situation.isBlackout()) {
      return MicropolisMessage.POPULATION_DROP_BLACKOUT;
    }
    if (situation.lacksJobs()) {
      return MicropolisMessage.POPULATION_DROP_JOBS;
    }
    if (situation.isPolluted()) {
      return MicropolisMessage.POPULATION_DROP_POLLUTION;
    }
    if (situation.isCrimeRidden()) {
      return MicropolisMessage.POPULATION_DROP_CRIME;
    }
    if (situation.isCongested()) {
      return MicropolisMessage.POPULATION_DROP_TRAFFIC;
    }
    if (situation.isOvertaxed()) {
      return MicropolisMessage.POPULATION_DROP_TAXES;
    }
    return MicropolisMessage.POPULATION_DROP;
  }

  @Override
  public void sync(StateCursor state) {
    lastExplanation = state.sync(lastExplanation, MicropolisMessage.class);
    lastExplanationWeek = state.sync(lastExplanationWeek);
  }
}
