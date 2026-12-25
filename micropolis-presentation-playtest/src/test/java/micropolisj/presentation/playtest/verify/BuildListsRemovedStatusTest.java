package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Arrival.SECRET;
import static micropolisj.presentation.playtest.verify.Arrival.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.score.online.RunStatus;
import micropolisj.presentation.client.score.online.StatusState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the status of a run says once a request for its removal is dealt with. */
class BuildListsRemovedStatusTest {

  @TempDir private Path directory;

  private Checker listed() {
    Checker checker = new Checker(directory);
    checker.accept(Arrival.of10Years(1, 500));
    checker.build();
    checker.clear();
    return checker;
  }

  @Test
  void saysOfARemovedEntryThatItIsRemoved() {
    Checker checker = listed();
    checker.remove(idOf(1), SECRET);

    assertThat(checker.build().statusOf(idOf(1)))
        .map(RunStatus::state)
        .contains(StatusState.REMOVED);
  }

  @Test
  void saysTheSameOfARunItNeverHeld() {
    Checker checker = new Checker(directory);
    checker.remove(idOf(3), SECRET);

    assertThat(checker.build().statusOf(idOf(3)))
        .map(RunStatus::state)
        .contains(StatusState.REMOVED);
  }

  @Test
  void leavesTheStatusOfAnEntryThatTheRequestDoesNotFit() {
    Checker checker = listed();
    checker.remove(idOf(1), "b".repeat(64));

    assertThat(checker.build().written()).isEmpty();
  }

  @Test
  void saysNothingOfAWaitingRunThatTheRequestDoesNotFit() {
    Checker checker = new Checker(directory);
    checker.arrive(Arrival.of10Years(1, 500));
    checker.remove(idOf(1), "b".repeat(64));

    assertThat(checker.build().statusOf(idOf(1))).isEmpty();
  }
}
