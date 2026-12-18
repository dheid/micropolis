package micropolisj.presentation.compose.minimap

import micropolisj.presentation.client.minimap.MiniMapViewport
import micropolisj.presentation.client.minimap.ViewFrame

/** A main map that records what the small map asks of it. */
internal class FakeViewport : MiniMapViewport {
  val calls = mutableListOf<String>()
  private val listeners = mutableListOf<Runnable>()
  private var shown = ViewFrame(2.0, 1.0, 8.0, 5.0)

  fun scrollTo(frame: ViewFrame) {
    shown = frame
    listeners.toList().forEach { it.run() }
  }

  override fun frame(): ViewFrame = shown

  override fun centerOn(tileX: Double, tileY: Double) {
    calls.add("center $tileX $tileY")
  }

  override fun pan(directionX: Int, directionY: Int, wholeScreen: Boolean) {
    calls.add("pan $directionX $directionY $wholeScreen")
  }

  override fun subscribe(changed: Runnable): Runnable {
    listeners.add(changed)
    return Runnable { listeners.remove(changed) }
  }
}
