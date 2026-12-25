package micropolisj.presentation.client.score.listing;

import java.util.List;
import java.util.Optional;

/**
 * The story behind one result.
 *
 * @param city the name of the city
 * @param rows what is known about the city and the conditions, in a fixed order
 * @param aids the aids in words, or that there were none
 * @param chart the course of the points, empty for a result without one
 * @param challenge the text that challenges a friend to beat the result, empty if none can
 */
public record ResultDetails(
    String city,
    List<DetailRow> rows,
    List<String> aids,
    Optional<CourseChart> chart,
    Optional<String> challenge) {

  /** Keeps copies of the lists. */
  public ResultDetails {
    rows = List.copyOf(rows);
    aids = List.copyOf(aids);
  }
}
