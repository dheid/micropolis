package micropolisj.presentation.client.map;

import java.util.Arrays;
import java.util.function.IntConsumer;

/** A set of the places 0 until {@code size} of a map, which allocates nothing to change or walk. */
public final class PlaceSet {
  private final int[] places;

  /** Where each place stands in {@link #places}, -1 if it is not held. */
  private final int[] indices;

  private int count;

  public PlaceSet(int size) {
    places = new int[size];
    indices = new int[size];
    Arrays.fill(indices, -1);
  }

  /** Adds the place, or removes it if it is not {@code held}. */
  public void set(int place, boolean held) {
    int index = indices[place];
    if (held && index < 0) {
      indices[place] = count;
      places[count] = place;
      count++;
    } else if (!held && index >= 0) {
      // the last place takes the free index
      count--;
      int last = places[count];
      places[index] = last;
      indices[last] = index;
      indices[place] = -1;
    }
  }

  /** Calls the action with every place held; the action must not change the set. */
  public void forEach(IntConsumer action) {
    for (int index = 0; index < count; index++) {
      action.accept(places[index]);
    }
  }
}
