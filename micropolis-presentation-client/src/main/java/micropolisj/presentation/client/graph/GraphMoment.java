package micropolisj.presentation.client.graph;

import micropolisj.gameplay.statistics.ChronicleEvent;

/**
 * A moment of the chronicle on the time axis.
 *
 * @param event what happened
 * @param cityTime the city time in weeks when it happened
 * @param position the share of the width of the plot, 0 at the oldest end and 1 at the newest
 */
public record GraphMoment(ChronicleEvent event, int cityTime, double position) {
  /**
   * The place of the moment among the 120 points of the curves, so that it stands over the point of
   * its time; the oldest share of a range lies before the first point and stays in the plot.
   */
  public double step() {
    return Math.max(0, position * PlotArea.STEPS - 1);
  }

  /** What the moment is. */
  public MomentSort sort() {
    return MomentSort.ofEvent(event);
  }
}
