package micropolisj.presentation.client.score.weekly;

import java.time.LocalDate;
import java.util.Optional;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.GameMode;

/** Tells which week a run belongs to. */
public final class WeeklyRuns {

  private WeeklyRuns() {}

  /**
   * The week whose map the run plays. A city file keeps the start and the seed of a run but not the
   * week, so the week is found by comparing the seed with those of every week from the current one
   * back to the first, which takes only hashing. A run begun in one week and finished weeks later
   * so belongs to the week of its map. A run with a seed of no such week, or with another level or
   * mode than its week has, was not founded as the map of a week, was changed, or comes from a
   * computer whose clock was ahead, and belongs to none, because its result could not be compared
   * with the others.
   *
   * @param today the current date in UTC
   */
  public static Optional<String> weekOf(RunState run, LocalDate today) {
    if (run.start() != RunStart.WEEKLY || run.mode() != GameMode.MODERN) {
      return Optional.empty();
    }
    for (LocalDate day = today; !day.isBefore(WeekSeeds.FIRST_DAY); day = day.minusWeeks(1)) {
      String week = WeekSeeds.nameOf(day);
      if (WeekSeeds.isSeedOf(week, run.seed())) {
        return WeekSeeds.levelOf(day) == run.level() ? Optional.of(week) : Optional.empty();
      }
    }
    return Optional.empty();
  }
}
