package micropolisj.presentation.compose.roadsign

import micropolisj.foundation.map.CityLocation

/**
 * The zones without a road that the map marks. It asks its source again only after a change of the
 * city that [version] counts, so at most once per drawn frame and never for the frames of the
 * looping tiles.
 */
internal class RoadlessZones(private val version: () -> Int) {
  private var askedSource: (() -> List<CityLocation>)? = null
  private var askedVersion = 0
  private var zones = emptyList<CityLocation>()

  /** The zones that [source] names, none without a source. */
  fun of(source: (() -> List<CityLocation>)?): List<CityLocation> {
    val current = version()
    if (source !== askedSource || current != askedVersion) {
      askedSource = source
      askedVersion = current
      zones = source?.invoke().orEmpty()
    }
    return zones
  }
}
