package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Runs.YEAR;
import static micropolisj.presentation.playtest.verify.Runs.newMap;
import static micropolisj.presentation.playtest.verify.Submissions.FIRST;
import static micropolisj.presentation.playtest.verify.Submissions.board;
import static micropolisj.presentation.playtest.verify.Submissions.refusal;
import static micropolisj.presentation.playtest.verify.Submissions.submission;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.weekly.WeeklyMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Whether the board fits the start of the run. */
class VerifyRunsStartTest {

  private static final String NEW_YEAR = "2027-01-04";

  /** The check runs on 2027-01-10. */
  private static final String NEXT_WEEK = "2027-01-11";

  @TempDir private Path directory;

  private String verdictOf(String json, RunRecord record) throws IOException {
    Submissions folder = new Submissions(directory);
    folder.add(FIRST, json, record);
    folder.runCheck();
    return folder.verdict(FIRST);
  }

  private static RunRecord weekly(WeeklyMap week, Set<CityRule> rules) {
    return new RunRecord(
        RunStart.WEEKLY,
        /* scenario= */ null,
        week.seed(),
        /* id= */ 8,
        week.level(),
        GameMode.MODERN,
        rules,
        List.of(),
        11 * YEAR);
  }

  private static String weeklyBoard(WeeklyMap week, int value) {
    String level = List.of("EASY", "MEDIUM", "HARD").get(week.level());
    return submission(board("WEEKLY", week.week(), level, /* aided= */ false), value);
  }

  @Test
  void refusesAnotherLevel() throws IOException {
    String hard = board("AFTER_10_YEARS", "", "HARD", /* aided= */ false);

    assertThat(verdictOf(submission(hard, 0), newMap(11 * YEAR)))
        .isEqualTo(refusal(RefusalReason.WRONG_START));
  }

  @Test
  void refusesAnotherScenario() throws IOException {
    String dullsville = board("SCENARIO", "dullsville", "EASY", /* aided= */ false);
    RunRecord bern =
        new RunRecord(
            RunStart.SCENARIO,
            Scenario.BERN,
            /* seed= */ 3,
            /* id= */ 9,
            /* level= */ 0,
            GameMode.MODERN,
            Set.of(),
            List.of(),
            /* framesAfter= */ 100);

    assertThat(verdictOf(submission(dullsville, 0), bern))
        .isEqualTo(refusal(RefusalReason.WRONG_START));
  }

  @Test
  void acceptsTheMapOfTheWeek() throws IOException {
    WeeklyMap week = WeeklyMap.onDay(LocalDate.parse(NEW_YEAR));

    assertThat(verdictOf(weeklyBoard(week, 0), weekly(week, GameMode.MODERN.startingRules())))
        .startsWith("{\"accepted\":true,\"value\":0,");
  }

  @Test
  void refusesAWeekInTheFuture() throws IOException {
    WeeklyMap week = WeeklyMap.onDay(LocalDate.parse(NEXT_WEEK));

    assertThat(verdictOf(weeklyBoard(week, 0), weekly(week, GameMode.MODERN.startingRules())))
        .isEqualTo(refusal(RefusalReason.WRONG_START));
  }

  @Test
  void refusesAWeeklyRunWithOtherRulesAtTheFounding() throws IOException {
    WeeklyMap week = WeeklyMap.onDay(LocalDate.parse(NEW_YEAR));

    assertThat(verdictOf(weeklyBoard(week, 0), weekly(week, Set.of())))
        .isEqualTo(refusal(RefusalReason.WRONG_START));
  }

  @Test
  void refusesAWeeklyRunOnABoardOfAnOrdinaryMap() throws IOException {
    WeeklyMap week = WeeklyMap.onDay(LocalDate.parse(NEW_YEAR));
    String tenYears =
        board(
            "AFTER_10_YEARS",
            "",
            List.of("EASY", "MEDIUM", "HARD").get(week.level()),
            /* aided= */ false);

    assertThat(verdictOf(submission(tenYears, 0), weekly(week, GameMode.MODERN.startingRules())))
        .isEqualTo(refusal(RefusalReason.WRONG_START));
  }

  // the city would count as unaided, because nobody changed its rules while it was played
  @Test
  void refusesARunOnAnOrdinaryMapWithOtherRulesAtTheFounding() throws IOException {
    RunRecord easier =
        new RunRecord(
            RunStart.NEW_MAP,
            /* scenario= */ null,
            /* seed= */ 5,
            /* id= */ 7,
            /* level= */ 0,
            GameMode.MODERN,
            Set.of(),
            List.of(),
            11 * YEAR);

    assertThat(verdictOf(Submissions.tenYears(0), easier))
        .isEqualTo(refusal(RefusalReason.WRONG_START));
  }
}
