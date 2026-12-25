package micropolisj.presentation.client.score.standing;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.collect.Comparators;
import java.util.List;
import micropolisj.presentation.client.score.ScoreCategory;

/** Tells where a value stands, from nothing but the values, so that any list of results can ask. */
public final class Standings {

  private static final int PERCENT = 100;

  private Standings() {}

  /**
   * The standing of a result.
   *
   * @param values all results of a board, the best first, the asked one included
   * @param own the value of the asked result
   */
  public static Standing among(List<Integer> values, int own, ScoreCategory category) {
    checkArgument(Comparators.isInOrder(values, category::compare), "not the best first");
    int first = values.indexOf(own);
    checkArgument(first >= 0, "not among the values: %s", own);
    int count = values.size();
    int worse = count - 1 - values.lastIndexOf(own);
    int share = count == 1 ? 0 : worse * PERCENT / (count - 1);
    if (first == 0) {
      return new Standing(1, count, 0, 0, share, /* best= */ true);
    }
    int above = values.get(first - 1);
    return new Standing(
        first + 1,
        count,
        values.indexOf(above) + 1,
        Math.abs(above - own) + 1,
        share,
        /* best= */ false);
  }
}
