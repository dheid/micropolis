package micropolisj.presentation.client.score.reading;

import static micropolisj.presentation.client.score.reading.Boards.falling;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What is taken after the server had no longer a list that was read before. */
class OnlineBoardDroppedCopyTest {

  private static final String SUMMARY = FakeLists.FOLDER + "/summary.json";

  @TempDir private Path folder;

  private Boards boards;

  @BeforeEach
  void readOnceAndLoseIt() {
    boards = new Boards(folder);
    boards.getServer().publish(falling(5));
    boards.show(null);
    boards.later();
    boards.getServer().remove(SUMMARY);
    boards.show(null);
  }

  private void publishOlder() {
    boards.getServer().setUpdated(SteppingClock.START.minusSeconds(1));
    boards.getServer().publish(falling(3));
  }

  @Test
  void takesNoOlderListAfterTheServerHadNone() {
    publishOlder();

    assertThat(boards.show(null).problem()).isEqualTo(ListProblem.OUTDATED);
  }

  @Test
  void remembersThatThroughASecondAnswerWithoutAList() {
    boards.show(null);
    publishOlder();

    assertThat(boards.show(null).problem()).isEqualTo(ListProblem.OUTDATED);
  }

  @Test
  void takesALaterListAfterTheServerHadNone() {
    boards.getServer().publish(falling(3));

    assertThat(boards.show(null).count()).isEqualTo(3);
  }
}
