package micropolisj.presentation.client.score.listing;

import java.util.List;
import java.util.Optional;

/**
 * The story behind one result.
 *
 * @param city the name of the city
 * @param rows what is known about the city, in a fixed order
 * @param version the version of the game it was reached with, empty if it is not known
 * @param aids the aids in words, as far as they are known
 * @param chart the course of the points, empty for a result without one
 * @param challenge the text that challenges a friend to beat the result, empty if none can
 */
public record ResultDetails(
    String city,
    List<DetailRow> rows,
    String version,
    List<String> aids,
    Optional<CourseChart> chart,
    Optional<String> challenge) {

  /** Keeps copies of the lists. */
  public ResultDetails {
    rows = List.copyOf(rows);
    aids = List.copyOf(aids);
  }
}
