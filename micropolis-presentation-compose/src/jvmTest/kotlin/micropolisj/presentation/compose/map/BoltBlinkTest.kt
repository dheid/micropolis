package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import java.util.Random
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.timing.ScheduledTask
import micropolisj.foundation.timing.Scheduler
import micropolisj.gameplay.City
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val ZONE = 3
private const val EDGE = 2 * ZONE * TILE

/** A timer that a test fires by hand. */
private class HandTimer : Scheduler {
  private val actions = mutableListOf<Runnable>()

  override fun repeat(delayMillis: Int, action: Runnable): ScheduledTask {
    actions.add(action)
    return ScheduledTask { actions.remove(action) }
  }

  fun fire() {
    actions.toList().forEach(Runnable::run)
  }
}

/** The bolt of a zone without power in view blinks on and off for as long as the map draws it. */
class BoltBlinkTest {
  private fun pixelsAfterBlinks(blinks: Int): IntArray {
    val timer = HandTimer()
    var layer: MapLayer? = null
    val motion = MapMotion(timer) { zone -> layer?.redraw(zone.x, zone.y) }
    val city = City(Random(1))
    city.budget.totalFunds = 1_000_000
    MicropolisTool.RESIDENTIAL.beginStroke(city.toolTarget, ZONE, ZONE).apply()
    // Compose registers its graphics with the first scene; a picture made before fails
    ImageComposeScene(1, 1) {}.close()
    val shown = MapLayer(city.mapSource, motion, TileFrames.load(), TileSheets(), TileTints.none())
    layer = shown
    motion.start()
    repeat(blinks) {
      drawn(shown, EDGE, EDGE)
      timer.fire()
    }
    return drawn(shown, EDGE, EDGE).getRGB(0, 0, EDGE, EDGE, null, 0, EDGE)
  }

  @Test
  fun `the bolt shows after the first blink`() {
    assertThat(pixelsAfterBlinks(1)).isNotEqualTo(pixelsAfterBlinks(0))
  }

  @Test
  fun `the zone shows again after the second blink`() {
    val zone = pixelsAfterBlinks(0)

    assertThat(pixelsAfterBlinks(2)).isEqualTo(zone)
  }

  @Test
  fun `the bolt shows again after the third blink`() {
    val bolt = pixelsAfterBlinks(1)

    assertThat(pixelsAfterBlinks(3)).isEqualTo(bolt)
  }
}
