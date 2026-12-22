package micropolisj.presentation.compose.map

import micropolisj.presentation.compose.map.layers.MapGroup
import micropolisj.presentation.compose.map.layers.MapProbe

/** Counts which groups of the large map are drawn. */
internal class MapDrawCounter : MapProbe {
  private val drawn = mutableListOf<MapGroup>()

  override fun drew(group: MapGroup) {
    drawn.add(group)
  }

  /** The groups drawn since the last call of [forget]. */
  val groups: Set<MapGroup>
    get() = drawn.toSet()

  fun forget() {
    drawn.clear()
  }
}
