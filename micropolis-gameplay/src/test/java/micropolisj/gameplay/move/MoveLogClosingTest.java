package micropolisj.gameplay.move;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** A log that can no longer be replayed. */
class MoveLogClosingTest {

  private final MoveLog log = new MoveLog(() -> 0);

  private void note(int moves) {
    IntStream.range(0, moves).forEach(i -> log.note(new UndoMove()));
  }

  @Test
  void keepsAsManyMovesAsTheLimitAllows() {
    note(MoveLog.MAX_MOVES);

    assertThat(log.getMoves()).hasSize(MoveLog.MAX_MOVES);
  }

  @Test
  void theMoveAboveTheLimitClosesTheLog() {
    note(MoveLog.MAX_MOVES + 1);

    assertThat(log.getCloseReason()).contains(CloseReason.TOO_LONG);
  }

  @Test
  void aClosedLogForgetsItsMoves() {
    note(3);

    log.close(CloseReason.WENT_BACK);

    assertThat(log.getMoves()).isEmpty();
  }

  @Test
  void aClosedLogIgnoresFurtherMoves() {
    log.close(CloseReason.WENT_BACK);

    note(1);

    assertThat(log.getMoves()).isEmpty();
  }

  @Test
  void theFirstReasonStays() {
    log.close(CloseReason.UNKNOWN_CHANGE);

    log.close(CloseReason.WENT_BACK);

    assertThat(log.getCloseReason()).contains(CloseReason.UNKNOWN_CHANGE);
  }
}
