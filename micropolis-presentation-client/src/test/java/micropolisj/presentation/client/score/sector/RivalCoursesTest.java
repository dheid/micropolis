package micropolisj.presentation.client.score.sector;

import static micropolisj.presentation.client.score.sector.RivalFixtures.RUN_ID;
import static micropolisj.presentation.client.score.sector.RivalFixtures.SEED;
import static micropolisj.presentation.client.score.sector.RivalFixtures.board;
import static micropolisj.presentation.client.score.sector.RivalFixtures.entry;
import static micropolisj.presentation.client.score.sector.RivalFixtures.rival;
import static micropolisj.presentation.client.score.sector.RivalFixtures.run;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Which results a run is compared with. */
class RivalCoursesTest {

  private final LocalScores scores = new LocalScores();

  private List<List<Integer>> rivalsOf(RunStart start, String scenario) {
    return RivalCourses.among(
        scores, run(start, List.of(), Set.of()), Optional.of(scenario).filter(s -> !s.isEmpty()));
  }

  @Test
  void takesTheCourseOfAnotherRunOfTheSameKind() {
    scores.add(rival(1, 10, 20));

    assertThat(rivalsOf(RunStart.NEW_MAP, "")).containsExactly(List.of(10, 20));
  }

  @Test
  void leavesOutTheRunsOwnResults() {
    scores.add(rival(RUN_ID, 10, 20));

    assertThat(rivalsOf(RunStart.NEW_MAP, "")).isEmpty();
  }

  @ParameterizedTest
  @CsvSource({"CLASSIC,1,false", "MODERN,2,false", "MODERN,1,true"})
  void leavesOutOtherModesLevelsAndAids(GameMode mode, int level, boolean aided) {
    ScoreBoard other = new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", mode, level, aided);
    scores.add(entry(1, other, RunStart.NEW_MAP, SEED, 10));

    assertThat(rivalsOf(RunStart.NEW_MAP, "")).isEmpty();
  }

  @Test
  void comparesARunThatUsedAidsWithAidedResults() {
    ScoreBoard aided =
        new ScoreBoard(ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 1, /* aided= */ true);
    scores.add(entry(1, aided, RunStart.NEW_MAP, SEED, 10));

    assertThat(
            RivalCourses.among(
                scores,
                run(RunStart.NEW_MAP, List.of(), Set.of(RunAid.WENT_BACK)),
                Optional.empty()))
        .hasSize(1);
  }

  @Test
  void leavesOutOtherStarts() {
    scores.add(rival(1, 10));

    assertThat(rivalsOf(RunStart.CHALLENGE, "")).isEmpty();
  }

  @Test
  void leavesOutResultsOfWhichNobodyKnowsTheStart() {
    scores.add(
        new ScoreEntry(
            1,
            board(ScoreCategory.AFTER_10_YEARS, ""),
            1,
            LocalDate.of(2026, 1, 1),
            "Old",
            List.of(10)));

    assertThat(rivalsOf(RunStart.NEW_MAP, "")).isEmpty();
  }

  @Test
  void takesOnlyTheSameScenario() {
    scores.add(entry(1, board(ScoreCategory.SCENARIO, "BERN"), RunStart.SCENARIO, 1, 10));
    scores.add(entry(2, board(ScoreCategory.SCENARIO, "TOKYO"), RunStart.SCENARIO, 1, 20));

    assertThat(rivalsOf(RunStart.SCENARIO, "TOKYO")).containsExactly(List.of(20));
  }

  @Test
  void takesOnlyTheSameMapOfTheWeek() {
    scores.add(entry(1, board(ScoreCategory.WEEKLY, "2026-W51"), RunStart.WEEKLY, 7, 10));
    scores.add(entry(2, board(ScoreCategory.WEEKLY, "2026-W52"), RunStart.WEEKLY, SEED, 20));

    assertThat(rivalsOf(RunStart.WEEKLY, "")).containsExactly(List.of(20));
  }
}
