package micropolisj.presentation.client.sidepanel;

import com.google.common.primitives.Ints;
import lombok.Getter;

/** Where a divider stands, which stays between its smallest place and the end of its panel. */
final class DividerPlace {
  private final int smallest;
  @Getter private int place;

  DividerPlace(int smallest) {
    this.smallest = smallest;
    this.place = smallest;
  }

  void move(int delta, int available) {
    place = fitted(place + delta, available);
  }

  /** Where the divider stands in a panel of {@code available} length. */
  int within(int available) {
    return fitted(place, available);
  }

  private int fitted(int wanted, int available) {
    // the range must not be empty in a panel shorter than the smallest place
    return Ints.constrainToRange(wanted, smallest, Math.max(smallest, available));
  }
}
