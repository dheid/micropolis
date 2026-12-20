package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GaussianSmoothingTest {

  private static final int SIZE = 22;
  private static final int CENTER = 5;

  private final OverlayGrid source = new OverlayGrid(SIZE, SIZE, OverlayGrid.HALF);
  private final OverlayGrid spare = new OverlayGrid(SIZE, SIZE, OverlayGrid.HALF);
  private final OverlayGrid target = new OverlayGrid(SIZE, SIZE, OverlayGrid.HALF);

  private void spread(int column, int row) {
    source.setCell(column, row, 255);
    Smoothing.gaussian(source, spare, target);
  }

  private List<Integer> fromCenter(int columnStep, int rowStep) {
    List<Integer> values = new ArrayList<>();
    for (int distance = 0; distance <= CENTER; distance++) {
      values.add(target.cellAt(CENTER + distance * columnStep, CENTER + distance * rowStep));
    }
    return values;
  }

  @Test
  void spreadsTheSourceWithTheBinomialWeights() {
    spread(CENTER, CENTER);

    assertThat(fromCenter(1, 0)).containsExactly(35, 23, 5, 0, 0, 0);
  }

  @Test
  void spreadsTheSameInAllDirections() {
    spread(CENTER, CENTER);

    assertThat(List.of(fromCenter(-1, 0), fromCenter(0, 1), fromCenter(0, -1)))
        .containsOnly(fromCenter(1, 0));
  }

  @Test
  void losesWhatWouldFallOutsideTheMap() {
    spread(0, 0);

    assertThat(List.of(target.cellAt(0, 0), target.cellAt(1, 0))).containsExactly(35, 23);
  }

  @Test
  void ignoresWhatTheGridsHeld() {
    spare.setCell(2, 2, 999);
    target.setCell(3, 3, 999);

    Smoothing.gaussian(source, spare, target);

    assertThat(List.of(spare.cellAt(2, 2), target.cellAt(3, 3))).containsOnly(0);
  }

  @Test
  void capsAtTheMaximum() {
    for (int column = 0; column < source.getColumns(); column++) {
      for (int row = 0; row < source.getRows(); row++) {
        source.setCell(column, row, 4000);
      }
    }

    Smoothing.gaussian(source, spare, target);

    assertThat(target.cellAt(CENTER, CENTER)).isEqualTo(255);
  }
}
