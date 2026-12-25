package micropolisj.presentation.client.bestcity;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * How far the city is ahead of the best one at the same age, in points; negative if it is behind.
 *
 * @param points the difference
 */
public record Lead(int points) implements RowText {

  /**
   * The lead of a course over the best one of the others in its last year. The best course is one
   * city, the same in every year: the one that reached the most points at any time, and of two with
   * the same peak the longer one, so that the entries of one run at several marks count as its
   * longest. There is no lead if that course does not reach the year, and none before the first
   * year.
   *
   * @param own the points of every year, the oldest first
   * @param others the courses to compare with
   */
  public static Optional<Lead> over(List<Integer> own, Collection<List<Integer>> others) {
    int years = own.size();
    if (years == 0) {
      return Optional.empty();
    }
    return others.stream()
        .filter(course -> !course.isEmpty())
        .max(
            Comparator.comparingInt((List<Integer> course) -> Collections.max(course))
                .thenComparingInt(List::size))
        .filter(course -> course.size() >= years)
        .map(course -> new Lead(own.get(years - 1) - course.get(years - 1)));
  }

  /** The difference in words, so that ahead and behind need no color. */
  @Override
  public String text() {
    if (points == 0) {
      return GuiStrings.STRINGS.getString("highscore.lead.level");
    }
    String distance =
        MessageFormat.format(GuiStrings.STRINGS.getString("highscore.points"), Math.abs(points));
    String key = points > 0 ? "highscore.lead.ahead" : "highscore.lead.behind";
    return MessageFormat.format(GuiStrings.STRINGS.getString(key), distance);
  }
}
