package micropolisj.presentation.compose.map

import micropolisj.foundation.timing.WindDirection
import micropolisj.foundation.view.MapEventSource
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.MapSource

/** The events of a map, which a test sends itself. */
internal class RecordedEvents : MapEventSource {
  private val listeners = mutableListOf<MapListener>()

  override fun subscribe(listener: MapListener) {
    listeners += listener
  }

  override fun unsubscribe(listener: MapListener) {
    listeners -= listener
  }

  fun send(event: (MapListener) -> Unit) {
    listeners.toList().forEach(event)
  }
}

/** This map with the [events] of a test. */
internal fun MapSource.hearing(events: MapEventSource): MapSource =
  MapSource(tiles(), overlays(), sprites(), events, { WindDirection.EAST })
