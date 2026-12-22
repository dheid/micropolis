package micropolisj.presentation.compose.map

/** A set of the places 0 until [size] of a map, that allocates nothing to change or walk. */
internal class PlaceSet(size: Int) {
  private val places = IntArray(size)
  private var count = 0

  /** Where each place stands in [places], -1 if it is not held. */
  private val at = IntArray(size) { -1 }

  /** Adds the place, or removes it if it is not [held]. */
  fun set(place: Int, held: Boolean) {
    val index = at[place]
    if (held && index < 0) {
      at[place] = count
      places[count++] = place
    } else if (!held && index >= 0) {
      // the last place takes the free index
      val last = places[--count]
      places[index] = last
      at[last] = index
      at[place] = -1
    }
  }

  /** Calls [action] with every place held; [action] must not change the set. */
  fun forEach(action: (Int) -> Unit) {
    for (index in 0 until count) {
      action(places[index])
    }
  }
}
