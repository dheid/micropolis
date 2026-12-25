package micropolisj.presentation.client.score.weekly;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Which week a run belongs to, told by its seed. */
class WeeklyRunsTest {

  /** A day of the week 2027-W03, whose level is 0. */
  private static final LocalDate LATER = LocalDate.of(2027, 1, 20);

  private static final LocalDate IN_FIRST_WEEK = LocalDate.of(2026, 12, 25);

  private static final long FIRST_WEEK_SEED = WeekSeeds.seedOf("2026-W52", 3);

  @Test
  void findsTheWeekOfTheMapWeeksLater() {
    RunState run = run(RunStart.WEEKLY, FIRST_WEEK_SEED, 1, GameMode.MODERN);

    assertThat(WeeklyRuns.weekOf(run, LATER)).contains("2026-W52");
  }

  @ParameterizedTest
  @CsvSource({"NEW_MAP,1,MODERN", "WEEKLY,0,MODERN", "WEEKLY,1,CLASSIC"})
  void findsNoWeekForAnotherStartLevelOrMode(RunStart start, int level, GameMode mode) {
    RunState run = run(start, FIRST_WEEK_SEED, level, mode);

    assertThat(WeeklyRuns.weekOf(run, IN_FIRST_WEEK)).isEmpty();
  }

  // the week before the first one and the week after the current one
  @ParameterizedTest
  @CsvSource({"2026-W51,0", "2026-W53,2"})
  void findsNoWeekBeforeTheFirstOrAfterToday(String week, int level) {
    RunState run = run(RunStart.WEEKLY, WeekSeeds.seedOf(week, 0), level, GameMode.MODERN);

    assertThat(WeeklyRuns.weekOf(run, IN_FIRST_WEEK)).isEmpty();
  }

  private static RunState run(RunStart start, long seed, int level, GameMode mode) {
    return new RunState(1, start, seed, 0, level, mode, Set.of(), List.of());
  }
}
