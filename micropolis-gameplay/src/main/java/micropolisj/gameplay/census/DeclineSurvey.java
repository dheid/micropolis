package micropolisj.gameplay.census;

import java.util.Optional;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.OverlayView;

/**
 * Looks for the largest district whose land value keeps falling: cells that share an edge and have
 * fallen for several years in a row. It runs once a year, so it may allocate its work arrays.
 */
final class DeclineSurvey {

  private static final int MIN_FALLING_YEARS = 3;

  /** A smaller district is a matter of a few lots, which the player need not hear about. */
  private static final int MIN_CELLS = 8;

  private final OverlayView fallingYears;
  private final int columns;
  private final boolean[] visited;

  /** The cells of all districts found so far, those of each district next to each other. */
  private final int[] cells;

  private int count;

  private DeclineSurvey(OverlayView fallingYears) {
    this.fallingYears = fallingYears;
    columns = fallingYears.getColumns();
    visited = new boolean[columns * fallingYears.getRows()];
    cells = new int[visited.length];
  }

  /**
   * The middle of the cell nearest to the center of the largest district, empty without a district
   * that is large enough. Of equally large districts the one with the upper, then left first cell
   * counts, of equally central cells the upper, then left one.
   */
  static Optional<CityLocation> centerOfLargestDistrict(OverlayView fallingYears) {
    return new DeclineSurvey(fallingYears).find();
  }

  private Optional<CityLocation> find() {
    int start = 0;
    int size = MIN_CELLS - 1;
    for (int cell = 0; cell < visited.length; cell++) {
      int first = count;
      visit(cell);
      for (int next = first; next < count; next++) {
        visitNeighbors(cells[next]);
      }
      if (count - first > size) {
        start = first;
        size = count - first;
      }
    }
    return size < MIN_CELLS ? Optional.empty() : Optional.of(centerOf(start, size));
  }

  private void visitNeighbors(int cell) {
    int column = cell % columns;
    if (column > 0) {
      visit(cell - 1);
    }
    if (column < columns - 1) {
      visit(cell + 1);
    }
    if (cell >= columns) {
      visit(cell - columns);
    }
    if (cell < visited.length - columns) {
      visit(cell + columns);
    }
  }

  private void visit(int cell) {
    if (!visited[cell]
        && fallingYears.cellAt(cell % columns, cell / columns) >= MIN_FALLING_YEARS) {
      visited[cell] = true;
      cells[count] = cell;
      count++;
    }
  }

  private CityLocation centerOf(int start, int size) {
    long sumColumns = 0;
    long sumRows = 0;
    for (int index = start; index < start + size; index++) {
      sumColumns += cells[index] % columns;
      sumRows += cells[index] / columns;
    }
    int nearest = 0;
    long nearestDistance = Long.MAX_VALUE;
    for (int index = start; index < start + size; index++) {
      int cell = cells[index];
      // scaled by the number of cells, so that the mean needs no fraction
      long dx = (long) (cell % columns) * size - sumColumns;
      long dy = (long) (cell / columns) * size - sumRows;
      long distance = dx * dx + dy * dy;
      if (distance < nearestDistance || (distance == nearestDistance && cell < nearest)) {
        nearest = cell;
        nearestDistance = distance;
      }
    }
    return middleOf(nearest);
  }

  /** The middle tile of a cell, rounded up and left, so that it always lies on the map. */
  private CityLocation middleOf(int cell) {
    int size = fallingYears.getCellSize();
    int offset = (size - 1) / 2;
    return new CityLocation(cell % columns * size + offset, cell / columns * size + offset);
  }
}
