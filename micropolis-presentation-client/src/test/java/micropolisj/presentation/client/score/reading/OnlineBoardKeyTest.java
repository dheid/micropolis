package micropolisj.presentation.client.score.reading;

import static micropolisj.presentation.client.score.reading.Boards.falling;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OnlineBoardKeyTest {

  @TempDir private Path folder;

  private Boards boards;

  @BeforeEach
  void publish() {
    boards = new Boards(folder);
    boards.getServer().publish(falling(5));
  }

  @Test
  void showsNothingThatAnotherKeySigned() {
    boards.open(FakeEntries.pair().getPublic()).show(Boards.request(null), boards.getViews()::add);

    assertThat(boards.getViews().getLast())
        .isEqualTo(BoardView.unknown(/* loading= */ false, ListProblem.DAMAGED));
  }

  @Test
  void showsAListThatTheSpareKeySigned() {
    boards
        .open(FakeEntries.pair().getPublic(), boards.getServer().getKeys().getPublic())
        .show(Boards.request(null), boards.getViews()::add);

    assertThat(boards.getViews().getLast().count()).isEqualTo(5);
  }

  @Test
  void isNoPartOfAGameWithoutAKey() {
    assertThat(
            OnlineBoard.create(
                List.of(),
                boards.getServer(),
                new ListCache(folder, boards.getClock(), 1),
                () -> true,
                boards.getClock(),
                Runnable::run,
                Runnable::run))
        .isEmpty();
  }
}
