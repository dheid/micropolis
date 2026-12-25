package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Runs.YEAR;
import static micropolisj.presentation.playtest.verify.Runs.newMap;
import static micropolisj.presentation.playtest.verify.Runs.pointsAfter;
import static micropolisj.presentation.playtest.verify.Runs.town;
import static micropolisj.presentation.playtest.verify.Submissions.FIRST;
import static micropolisj.presentation.playtest.verify.Submissions.board;
import static micropolisj.presentation.playtest.verify.Submissions.refusal;
import static micropolisj.presentation.playtest.verify.Submissions.submission;
import static micropolisj.presentation.playtest.verify.Submissions.tenYears;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.move.DisasterCaptureMove;
import micropolisj.gameplay.move.KeywordMove;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.gameplay.replay.MoveCodec;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.gameplay.replay.SimulationVersion;
import micropolisj.presentation.client.score.online.RefusalReason;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the replay says about a run. */
class VerifyRunsVerdictTest {

  @TempDir private Path directory;

  private String verdictOf(String json, RunRecord record) throws IOException {
    Submissions folder = new Submissions(directory);
    folder.add(FIRST, json, record);
    folder.runCheck();
    return folder.verdict(FIRST);
  }

  private static RunRecord taxRaisedAfterTenYears() {
    List<LoggedMove> moves = new ArrayList<>(List.of(town()));
    moves.add(new LoggedMove(11 * YEAR, new RatesMove(/* taxRate= */ 19, 1, 1, 1)));
    return newMap(YEAR, moves.toArray(LoggedMove[]::new));
  }

  @Test
  void takesTheFactsOfTheMomentOfTheResult() throws IOException {
    RunRecord record = taxRaisedAfterTenYears();

    assertThat(verdictOf(tenYears(pointsAfter(record, 10)), record))
        .contains("\"accepted\":true", "\"taxRate\":7,")
        .doesNotContain("gameVersion");
  }

  @Test
  void refusesAnAidedResult() throws IOException {
    RunRecord record = newMap(11 * YEAR, new LoggedMove(0, new KeywordMove()));

    assertThat(verdictOf(tenYears(pointsAfter(record, 10)), record))
        .isEqualTo(refusal(RefusalReason.AIDED));
  }

  @Test
  void refusesABoardOfAidedResults() throws IOException {
    String aided = board("AFTER_10_YEARS", "", "EASY", /* aided= */ true);

    assertThat(verdictOf(submission(aided, 0), newMap(11 * YEAR)))
        .isEqualTo(refusal(RefusalReason.AIDED));
  }

  @Test
  void refusesAResultThatTheRunNeverReached() throws IOException {
    assertThat(verdictOf(tenYears(0), newMap(2 * YEAR)))
        .isEqualTo(refusal(RefusalReason.VALUE_DIFFERS));
  }

  @Test
  void refusesMovesThatDoNotLeadToWhatTheyTell() throws IOException {
    RunRecord record = newMap(YEAR, new LoggedMove(5, new DisasterCaptureMove()));

    assertThat(verdictOf(tenYears(0), record)).isEqualTo(refusal(RefusalReason.IMPOSSIBLE_MOVE));
  }

  @Test
  void refusesAnotherSimulation() throws IOException {
    Submissions folder = new Submissions(directory);
    folder.add(
        FIRST,
        tenYears(0),
        MoveCodec.encode(new SavedRun(SimulationVersion.CURRENT + 1, newMap(YEAR))));

    folder.runCheck();

    assertThat(folder.verdict(FIRST)).isEqualTo(refusal(RefusalReason.OTHER_VERSION));
  }

  @Test
  void refusesMovesThatAreTooLarge() throws IOException {
    Submissions folder = new Submissions(directory);
    folder.add(FIRST, tenYears(0), new byte[MoveCodec.MAX_BYTES + 1]);

    folder.runCheck();

    assertThat(folder.verdict(FIRST)).isEqualTo(refusal(RefusalReason.TOO_LONG));
  }
}
