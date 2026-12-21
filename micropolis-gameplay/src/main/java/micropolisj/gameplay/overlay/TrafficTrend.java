package micropolisj.gameplay.overlay;

import java.util.Arrays;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.view.TrafficCourse;

/**
 * Whether the traffic of each part of the city rises or eases (#1273): a quick and a slow average
 * of its density, which differ only while the traffic changes. A single trip is no trend, because
 * it moves the quick average by less than {@link #MARGIN}. The averages are not saved in a city
 * file; a loaded city starts steady and finds its trend within a year.
 */
public final class TrafficTrend implements Checkpointed {

  /** How many updates the quick average takes to follow the density. */
  static final int RECENT_INERTIA = 4;

  /** How many updates the slow average takes to follow the density. */
  static final int USUAL_INERTIA = 32;

  /** The difference of the averages, in density units, from which the traffic rises or eases. */
  static final int MARGIN = 24;

  /**
   * The averages count in 256ths of the density, so that the integer division does not stop them
   * short of the density, which would make a constant density look like a trend.
   */
  private static final int PRECISION = 256;

  private final int cellSize;
  private final int[][] recent;
  private final int[][] usual;

  TrafficTrend(OverlayGrid density) {
    cellSize = density.getCellSize();
    recent = new int[density.getRows()][density.getColumns()];
    usual = new int[density.getRows()][density.getColumns()];
  }

  /** Moves both averages towards the density, which the traffic map has just decayed. */
  void update(OverlayGrid density) {
    for (int row = 0; row < recent.length; row++) {
      for (int column = 0; column < recent[row].length; column++) {
        int target = density.cellAt(column, row) * PRECISION;
        recent[row][column] += (target - recent[row][column]) / RECENT_INERTIA;
        usual[row][column] += (target - usual[row][column]) / USUAL_INERTIA;
      }
    }
  }

  /** Starts every part steady, as a city that was just loaded. */
  void clear() {
    for (int row = 0; row < recent.length; row++) {
      Arrays.fill(recent[row], 0);
      Arrays.fill(usual[row], 0);
    }
  }

  public TrafficCourse trendAt(int xpos, int ypos) {
    int row = ypos / cellSize;
    int column = xpos / cellSize;
    int difference = recent[row][column] - usual[row][column];
    if (difference > MARGIN * PRECISION) {
      return TrafficCourse.RISING;
    }
    return difference < -MARGIN * PRECISION ? TrafficCourse.EASING : TrafficCourse.STEADY;
  }

  @Override
  public void sync(StateCursor state) {
    for (int row = 0; row < recent.length; row++) {
      state.syncAll(recent[row]);
      state.syncAll(usual[row]);
    }
  }
}
