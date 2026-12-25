package micropolisj.presentation.client.score.sector;

import java.util.Collection;
import java.util.List;
import java.util.OptionalInt;

/**
 * The sectors of five years of a run: years 1 to 5, 6 to 10 and so on. The value of a sector is the
 * points gained in it, the first one from nothing.
 */
final class Sectors {

  static final int YEARS = 5;

  private Sectors() {}

  /**
   * Whether the own course gained more in the sector ending with this year than every other course
   * that reaches that year. A sector that gained nothing is no record, and without another course
   * there is nothing to be better than.
   *
   * @param own the points of every year, the oldest first, which reaches {@code endYear}
   * @param others the courses to compare with
   * @param endYear a multiple of {@link #YEARS}
   */
  static boolean isNewRecord(List<Integer> own, Collection<List<Integer>> others, int endYear) {
    int gained = gain(own, endYear);
    OptionalInt best =
        others.stream()
            .filter(course -> course.size() >= endYear)
            .mapToInt(course -> gain(course, endYear))
            .max();
    return gained > 0 && best.isPresent() && gained > best.getAsInt();
  }

  private static int gain(List<Integer> course, int endYear) {
    int start = endYear == YEARS ? 0 : course.get(endYear - YEARS - 1);
    return course.get(endYear - 1) - start;
  }
}
