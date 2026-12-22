package micropolisj.presentation.client.graph;

import java.util.Comparator;
import java.util.List;
import micropolisj.gameplay.statistics.ChronicleEntry;

/** Places the moments of a chronicle on the time axis of a graph. */
final class GraphMoments {

  private GraphMoments() {}

  /**
   * The moments of the last {@code span} weeks before {@code end}, oldest first. The chronicle can
   * be ahead of the curves until the next entry of the history, so a later moment stands at the
   * right end.
   */
  static List<GraphMoment> place(List<ChronicleEntry> entries, int end, int span) {
    return entries.stream()
        .filter(entry -> end - entry.cityTime() <= span)
        .sorted(Comparator.comparingInt(ChronicleEntry::cityTime))
        .map(entry ->
            new GraphMoment(
                entry.event(),
                entry.cityTime(),
                Math.min(1.0, 1.0 - (double) (end - entry.cityTime()) / span)))
        .toList();
  }
}
