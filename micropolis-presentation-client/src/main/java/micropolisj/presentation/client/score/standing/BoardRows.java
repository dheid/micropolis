package micropolisj.presentation.client.score.standing;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.List;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** The rows of a board that show where a chosen result stands. */
public final class BoardRows {

  private static final int SHOWN_WHOLE = 10;
  private static final int TOP = 3;
  private static final int NEIGHBORS = 2;

  private BoardRows() {}

  /**
   * The positions to show, the first being 1: the first three and the chosen one with its
   * neighbors, or all of a short board. An empty element is a gap that hides rows.
   *
   * @param count how many rows the board has
   * @param chosen the position of the chosen result
   */
  public static List<OptionalInt> around(int count, int chosen) {
    checkArgument(chosen >= 1 && chosen <= count, "no position %s of %s", chosen, count);
    if (count <= SHOWN_WHOLE) {
      return rows(1, count).toList();
    }
    int from = chosen - NEIGHBORS;
    int to = Math.min(count, chosen + NEIGHBORS);
    if (from <= TOP + 1) {
      return rows(1, Math.max(TOP, to)).toList();
    }
    Stream<OptionalInt> gap = Stream.of(OptionalInt.empty());
    return Stream.concat(Stream.concat(rows(1, TOP), gap), rows(from, to)).toList();
  }

  private static Stream<OptionalInt> rows(int from, int to) {
    return IntStream.rangeClosed(from, to).mapToObj(OptionalInt::of);
  }
}
