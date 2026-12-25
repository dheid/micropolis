package micropolisj.gameplay.move;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MoveLogTest {

  private long frames = 100;

  private final MoveLog log = new MoveLog(() -> frames);

  @Test
  void datesTheFirstMoveFromTheStartOfTheLog() {
    frames += 7;

    log.note(new UndoMove());

    assertThat(log.getMoves()).containsExactly(new LoggedMove(7, new UndoMove()));
  }

  @Test
  void datesAMoveFromTheMoveBefore() {
    frames += 7;
    log.note(new UndoMove());
    frames += 1093;

    log.note(new RedoMove());

    assertThat(log.getMoves()).element(1).isEqualTo(new LoggedMove(1093, new RedoMove()));
  }

  @Test
  void movesOfOneFrameKeepTheirOrder() {
    log.note(new KeywordMove());
    log.note(new CaptureMove());

    assertThat(log.getMoves())
        .containsExactly(
            new LoggedMove(0, new KeywordMove()), new LoggedMove(0, new CaptureMove()));
  }

  @Test
  void tellsTheFramesThatPassedSinceTheLastMove() {
    frames += 7;
    log.note(new UndoMove());
    frames += 43;

    assertThat(log.getFramesSinceLastMove()).isEqualTo(43);
  }
}
