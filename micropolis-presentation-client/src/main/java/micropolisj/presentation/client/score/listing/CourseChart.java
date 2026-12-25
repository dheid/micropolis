package micropolisj.presentation.client.score.listing;

import java.util.List;

/**
 * The course of the points of a result beside that of the best of its board.
 *
 * @param title what the chart shows
 * @param own the points of every year of the result, the oldest first
 * @param best those of the best result, none if the chart has one line
 * @param ownName the label of the line of the result
 * @param bestName the label of the line of the best
 * @param top the largest number of points of both, written out
 * @param firstYear the label of the first year
 * @param lastYear the label of the last year
 * @param sentences the same in words, one sentence for each line
 */
public record CourseChart(
    String title,
    List<Integer> own,
    List<Integer> best,
    String ownName,
    String bestName,
    String top,
    String firstYear,
    String lastYear,
    List<String> sentences) {

  /** Keeps copies of the lists. */
  public CourseChart {
    own = List.copyOf(own);
    best = List.copyOf(best);
    sentences = List.copyOf(sentences);
  }
}
