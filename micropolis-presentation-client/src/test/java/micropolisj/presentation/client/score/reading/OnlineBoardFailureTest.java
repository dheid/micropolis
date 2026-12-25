package micropolisj.presentation.client.score.reading;

import static micropolisj.presentation.client.score.reading.Boards.falling;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OnlineBoardFailureTest {

  private static final String SUMMARY = FakeLists.FOLDER + "/summary.json";

  @TempDir private Path folder;

  private Boards boards;

  @BeforeEach
  void readOnce() {
    boards = new Boards(folder);
    boards.getServer().publish(falling(5));
    boards.show(null);
    boards.later();
  }

  @Test
  void showsTheCopyWithItsDateAndTheReasonWithoutAConnection() {
    boards.getServer().setProblem(ListProblem.OFFLINE);

    assertThat(boards.show(null))
        .extracting(BoardView::count, BoardView::readAt, BoardView::problem, BoardView::loading)
        .containsExactly(5, SteppingClock.START, ListProblem.OFFLINE, false);
  }

  @Test
  void takesNoFileThatIsDamaged() {
    boards.getServer().damage(SUMMARY);

    assertThat(boards.show(null))
        .extracting(BoardView::count, BoardView::problem)
        .containsExactly(5, ListProblem.DAMAGED);
  }

  @Test
  void takesNoListThatIsOlderThanTheCopy() {
    boards.getServer().setUpdated(SteppingClock.START.minusSeconds(1));
    boards.getServer().publish(falling(3));

    assertThat(boards.show(null))
        .extracting(BoardView::count, BoardView::problem)
        .containsExactly(5, ListProblem.OUTDATED);
  }

  @Test
  void takesAListThatIsAsOldAsTheCopy() {
    boards.getServer().publish(falling(3));

    assertThat(boards.show(null).count()).isEqualTo(3);
  }

  @Test
  void deletesTheCopyOfAListThatTheServerHasNoLonger() {
    boards.getServer().remove(SUMMARY);
    boards.show(null);

    assertThat(folder.resolve(SUMMARY).resolveSibling("").toFile().list()).isNullOrEmpty();
  }

  @Test
  void showsAnEmptyListWhereTheServerHasNone() {
    boards.getServer().remove(SUMMARY);

    assertThat(boards.show(null))
        .extracting(BoardView::known, BoardView::count, BoardView::problem)
        .containsExactly(true, 0, null);
  }

  @Test
  void showsTheCopyAtOnceAndTheAnswerAfterwards() {
    boards.getViews().clear();
    boards.getServer().publish(falling(3));
    boards.show(null);

    assertThat(boards.getViews())
        .extracting(BoardView::count, BoardView::loading)
        .containsExactly(tuple(5, true), tuple(3, false));
  }

  @Test
  void forgetsACopyAfterFourteenDays() {
    boards.getClock().pass(Duration.ofDays(14));
    boards.getServer().setProblem(ListProblem.OFFLINE);

    assertThat(boards.show(null).known()).isFalse();
  }
}
