package micropolisj.gameplay.move;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

/** The log of a saved run that goes on in a city whose frames are counted anew. */
class MoveLogContinuedTest {

  private final AtomicLong frames = new AtomicLong(40);
  private final LoggedMove earlier = new LoggedMove(5, new UndoMove());
  private final MoveLog log = new MoveLog(frames::get, List.of(earlier), 7);

  @Test
  void datesTheNextMoveWithTheFramesBeforeAndAfterTheSave() {
    frames.addAndGet(2);
    log.note(new RedoMove());

    assertThat(log.getMoves()).containsExactly(earlier, new LoggedMove(9, new RedoMove()));
  }

  @Test
  void countsTheFramesOfTheWholeRun() {
    frames.addAndGet(3);

    assertThat(log.getTotalFrames()).isEqualTo(15);
  }
}
