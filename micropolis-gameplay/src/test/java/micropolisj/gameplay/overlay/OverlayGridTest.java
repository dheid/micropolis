package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OverlayGridTest {

  private final OverlayGrid grid = new OverlayGrid(20, 12, OverlayGrid.EIGHTH);

  @Test
  void roundsUpTheSectionsAtTheBorder() {
    assertThat(grid)
        .extracting(OverlayGrid::getColumns, OverlayGrid::getRows)
        .containsExactly(3, 2);
  }

  @Test
  void readsTheSectionThatContainsATile() {
    grid.setCell(2, 1, 5);

    assertThat(grid.valueAt(19, 11)).isEqualTo(5);
  }

  @Test
  void addsToTheSectionOfATile() {
    grid.add(8, 0, 3);
    grid.add(15, 7, 4);

    assertThat(grid.cellAt(1, 0)).isEqualTo(7);
  }

  @Test
  void swapsItsValuesWithAnotherGrid() {
    OverlayGrid other = new OverlayGrid(20, 12, OverlayGrid.EIGHTH);
    other.setCell(0, 0, 9);

    grid.swap(other);

    assertThat(grid.cellAt(0, 0)).isEqualTo(9);
  }

  @Test
  void shiftsTheValuesOfAnotherGridByCells() {
    OverlayGrid source = new OverlayGrid(20, 12, OverlayGrid.EIGHTH);
    source.setCell(1, 1, 9);

    grid.shiftFrom(source, 1, -1);

    assertThat(grid.cellAt(2, 0)).isEqualTo(9);
  }

  @Test
  void clearsTheCellsThatTheShiftLeavesWithoutSource() {
    OverlayGrid source = new OverlayGrid(20, 12, OverlayGrid.EIGHTH);
    source.setCell(0, 0, 9);
    grid.setCell(0, 0, 7);

    grid.shiftFrom(source, 1, 0);

    assertThat(grid.cellAt(0, 0)).isZero();
  }
}
