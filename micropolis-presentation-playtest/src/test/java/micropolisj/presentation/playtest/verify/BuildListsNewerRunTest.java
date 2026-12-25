package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.SECRET;
import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.online.RunStatus;
import micropolisj.presentation.client.score.online.StatusState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Runs that the builder of the lists cannot read, as those of a game newer than its own can be: the
 * replay, which is the game of the run, says what becomes of them.
 */
class BuildListsNewerRunTest {

  @TempDir private Path directory;

  private Checker withUnreadableRun() {
    Checker checker = new Checker(directory);
    Arrival run = Arrival.of10Years(1, 500).withGame("9.0.0");
    checker.put(idOf(1) + ".submission.json", run.json().replace("}", ",\"later\":1}"));
    return checker;
  }

  @Test
  void keepsARunThatTheReplayAccepted() {
    Checker checker = withUnreadableRun();
    checker.verdict(idOf(1), "{\"accepted\":true,\"value\":500}");

    assertThat(checker.build().done()).isEmpty();
  }

  @Test
  void waitsForTheReplayBeforeItCallsARunDamaged() {
    Checker checker = withUnreadableRun();

    assertThat(checker.build().done()).isEmpty();
  }

  @Test
  void refusesARunForTheReasonOfTheReplay() {
    Checker checker = withUnreadableRun();
    checker.verdict(idOf(1), "{\"accepted\":false,\"reason\":\"AIDED\"}");

    assertThat(checker.build().statusOf(idOf(1)))
        .map(RunStatus::reason)
        .contains(RefusalReason.AIDED);
  }

  @Test
  void removesAWaitingRunOnRequest() {
    Checker checker = withUnreadableRun();
    checker.remove(idOf(1), SECRET);

    assertThat(checker.build().statusOf(idOf(1)))
        .map(RunStatus::state)
        .contains(StatusState.REMOVED);
  }

  @Test
  void saysNothingOfAWaitingRunWhoseKeyItCannotRead() {
    Checker checker = new Checker(directory);
    checker.put(idOf(1) + ".submission.json", "{\"game\":\"9.0.0\"}");
    checker.remove(idOf(1), SECRET);

    assertThat(checker.build().statusOf(idOf(1))).isEmpty();
  }

  @Test
  void refusesASubmissionWithoutAGameAtOnce() {
    Checker checker = new Checker(directory);
    checker.put(idOf(1) + ".submission.json", "{}");

    assertThat(checker.build().statusOf(idOf(1)))
        .map(RunStatus::reason)
        .contains(RefusalReason.DAMAGED);
  }
}
