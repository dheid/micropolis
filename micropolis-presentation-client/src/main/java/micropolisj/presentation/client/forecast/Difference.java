package micropolisj.presentation.client.forecast;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.Arrays;

/**
 * How much a value differs with the tool from without it, over an odd number of pairs of copies.
 *
 * @param median the middle one of the differences of the pairs
 * @param clear whether all pairs differ in the same direction; what is not clear is luck and must
 *     not be shown as an effect
 */
public record Difference(int median, boolean clear) {

  /** The difference of a value that nothing could change. */
  static final Difference NONE = new Difference(0, /* clear= */ false);

  static Difference among(int... values) {
    checkArgument(values.length % 2 == 1, "a median needs an odd number of values");
    int[] sorted = values.clone();
    Arrays.sort(sorted);
    boolean clear = sorted[0] > 0 || sorted[sorted.length - 1] < 0;
    return new Difference(sorted[sorted.length / 2], clear);
  }
}
