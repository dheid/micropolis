package micropolisj.presentation.compose.map

import micropolisj.presentation.compose.map.layers.MapGroup
import micropolisj.presentation.compose.map.layers.MapProbe

/** Counts how often the large map is composed and which of its groups are drawn. */
internal class MapDrawCounter : MapProbe {
  var compositions = 0
    private set

  private val drawn = mutableListOf<MapGroup>()
  private val keptGroups = mutableListOf<MapGroup>()

  override fun composed() {
    compositions++
  }

  override fun drew(group: MapGroup) {
    drawn.add(group)
  }

  override fun kept(group: MapGroup) {
    keptGroups.add(group)
  }

  /** The groups kept as textures since the last call of [forget]. */
  val kept: Set<MapGroup>
    get() = keptGroups.toSet()

  /** The groups drawn since the last call of [forget]. */
  val groups: Set<MapGroup>
    get() = drawn.toSet()

  fun forget() {
    drawn.clear()
    keptGroups.clear()
  }
}
