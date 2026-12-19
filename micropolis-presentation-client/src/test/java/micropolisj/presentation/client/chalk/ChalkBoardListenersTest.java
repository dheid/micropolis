package micropolisj.presentation.client.chalk;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChalkBoardListenersTest {
  private final ChalkBoard board = new ChalkBoard();
  private final List<Integer> counts = new ArrayList<>();

  private void draw() {
    board.begin(new ChalkPoint(40, 40));
    board.extend(new ChalkPoint(200, 40));
  }

  @Test
  void tellsItsListenersOfEveryChange() {
    board.subscribe(() -> counts.add(board.lines().size()));

    draw();
    board.wipe();

    assertThat(counts).containsExactly(1, 1, 0);
  }

  @Test
  void tellsAStoppedListenerNothing() {
    board.subscribe(() -> counts.add(1)).run();

    draw();

    assertThat(counts).isEmpty();
  }
}
