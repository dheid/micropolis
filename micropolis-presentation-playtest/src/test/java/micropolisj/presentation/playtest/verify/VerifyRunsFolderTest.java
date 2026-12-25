package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Runs.YEAR;
import static micropolisj.presentation.playtest.verify.Runs.newMap;
import static micropolisj.presentation.playtest.verify.Runs.pointsAfter;
import static micropolisj.presentation.playtest.verify.Submissions.FIRST;
import static micropolisj.presentation.playtest.verify.Submissions.SECOND;
import static micropolisj.presentation.playtest.verify.Submissions.board;
import static micropolisj.presentation.playtest.verify.Submissions.refusal;
import static micropolisj.presentation.playtest.verify.Submissions.submission;
import static micropolisj.presentation.playtest.verify.Submissions.tenYears;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.weekly.WeeklyMap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * A good record, one with a changed value, one of another map, a damaged one and an endless one in
 * one folder.
 */
class VerifyRunsFolderTest {

  private static final String THIRD = "33333333-3333-3333-3333-333333333333";

  private static final String FOURTH = "44444444-4444-4444-4444-444444444444";

  private static final String FIFTH = "55555555-5555-5555-5555-555555555555";

  private static Submissions folder;

  private static int exitCode;

  private static int points;

  @BeforeAll
  static void verifyFive(@TempDir Path directory) throws IOException {
    folder = new Submissions(directory);
    RunRecord good = newMap(11 * YEAR);
    points = pointsAfter(good, 10);
    folder.add(FIRST, tenYears(points), good);
    folder.add(SECOND, tenYears(points + 1), good);
    WeeklyMap week = WeeklyMap.onDay(LocalDate.of(2027, 1, 4));
    folder.add(
        THIRD,
        submission(board("WEEKLY", week.week(), levelName(week.level()), /* aided= */ false), 0),
        new RunRecord(
            RunStart.WEEKLY,
            null,
            week.seed() + 1,
            8,
            week.level(),
            GameMode.MODERN,
            GameMode.MODERN.startingRules(),
            List.of(),
            11 * YEAR));
    folder.add(FOURTH, tenYears(0), new byte[] {1, 2, 3});
    folder.add(FIFTH, tenYears(0), newMap(60 * YEAR));
    exitCode = folder.runCheck();
  }

  private static String levelName(int level) {
    return List.of("EASY", "MEDIUM", "HARD").get(level);
  }

  @Test
  void acceptsTheGoodRecordWithTheValueOfTheReplay() throws IOException {
    assertThat(folder.verdict(FIRST))
        .startsWith("{\"accepted\":true,\"value\":" + points + ",\"facts\":{");
  }

  @Test
  void refusesTheChangedValue() throws IOException {
    assertThat(folder.verdict(SECOND)).isEqualTo(refusal(RefusalReason.VALUE_DIFFERS));
  }

  @Test
  void refusesAnotherMapThanTheOneOfTheWeek() throws IOException {
    assertThat(folder.verdict(THIRD)).isEqualTo(refusal(RefusalReason.WRONG_START));
  }

  @Test
  void refusesTheDamagedRecord() throws IOException {
    assertThat(folder.verdict(FOURTH)).isEqualTo(refusal(RefusalReason.DAMAGED));
  }

  @Test
  void refusesTheEndlessRecord() throws IOException {
    assertThat(folder.verdict(FIFTH)).isEqualTo(refusal(RefusalReason.TIMEOUT));
  }

  @Test
  void endsWithZeroAsEveryRecordHasAVerdict() {
    assertThat(exitCode).isZero();
  }
}
