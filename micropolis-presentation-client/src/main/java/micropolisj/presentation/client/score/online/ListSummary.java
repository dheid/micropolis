package micropolisj.presentation.client.score.online;

import java.time.Instant;
import java.util.List;

/**
 * The {@code summary.json} of a list.
 *
 * @param count the entries of the list
 * @param percentiles the values at 0, 1, … 100 % of the list, the best value first
 * @param pages the first and the last value of each page
 */
public record ListSummary(
    String path, Instant updated, int count, List<Integer> percentiles, List<PageRange> pages)
    implements ListContent {

  /** Keeps copies of the values. */
  public ListSummary {
    percentiles = List.copyOf(percentiles);
    pages = List.copyOf(pages);
  }
}
