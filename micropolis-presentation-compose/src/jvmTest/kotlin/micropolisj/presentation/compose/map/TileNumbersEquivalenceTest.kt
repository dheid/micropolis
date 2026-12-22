package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.foundation.map.TileConstants.FOUNTAIN
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.Bitmap
import org.junit.jupiter.api.Test

private const val SIZE = 8
private const val EVENTS = 400
private const val ZONE_CENTER = 244
private const val SMOKE = 884
private const val FIRE = 56
private const val TRAFFIC = 80

/**
 * The picture of the tile numbers is only brought up to date where something changed; it must hold
 * what a picture made from scratch holds, after any sequence of changes.
 */
class TileNumbersEquivalenceTest {
  private val kinds =
    intArrayOf(0, RIVER.code, ROADS.code, FOUNTAIN.code, SMOKE, FIRE, TRAFFIC, ZONE_CENTER)
  private val random = Random(12)
  private val timer = HandTimer()
  private var layer: MapLayer? = null
  private val motion = MapMotion(timer) { zone -> layer?.redraw(zone.x, zone.y) }
  private val city = City(Random(1))
  private val frames = TileFrames.load()
  private val mirror = AnimatedTiles(city.mapSource.tiles())
  private var version = 0

  private fun builtLayer(): MapLayer {
    registerGraphics()
    val made = MapLayer(city.mapSource, motion, frames, CLASSIC_SHEETS, TileTints.none())
    layer = made
    motion.start()
    return made
  }

  private fun pixelsOf(picture: Bitmap): ByteArray = checkNotNull(picture.readPixels())

  private fun change(shown: MapLayer) {
    val x = random.nextInt(SIZE)
    val y = random.nextInt(SIZE)
    when (random.nextInt(6)) {
      0 -> {
        city.cityMap.setTile(x, y, kinds[random.nextInt(kinds.size)].toChar())
        mirror.restart(x, y)
        shown.tileChanged(x, y)
      }
      1 -> city.cityMap.setTilePower(x, y, random.nextBoolean())
      2 -> timer.fire()
      3 -> {
        motion.setReducedMotion(random.nextBoolean())
        shown.drawAll()
      }
      4 -> shown.redraw(x, y)
      else -> {
        mirror.showNextFrame()
        shown.tilesAnimated()
      }
    }
  }

  // how often the kept picture differs from one made from scratch over the events
  private fun differences(): Int {
    val shown = builtLayer()
    return (0 until EVENTS).count {
      change(shown)
      shown.redraw(0, 0)
      val kept = pixelsOf(shown.numbers())
      !kept.contentEquals(pixelsOf(TileNumbers(mirror, motion, frames).picture(version++)))
    }
  }

  @Test
  fun `holds what a picture made from scratch holds`() {
    assertThat(differences()).isZero()
  }
}
