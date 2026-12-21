package micropolisj.presentation.compose.light

import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileConstants.STADIUM
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val STADIUM_COLUMN = 10
private const val STADIUM_ROW = 10
private const val STADIUM_SIDE = 4
private const val STADIUM_CENTER_INDEX = 5
private const val CHANNELS = 3
private const val CHANNEL_BITS = 8
private const val CHANNEL_MASK = 0xff

/** A whole stadium at full night: the floodlights must leave the building readable. */
class FloodlightRenderingTest {
  private val city = builtCity()

  private fun stadium(): MapLayer {
    val first = STADIUM - STADIUM_CENTER_INDEX
    (0 until STADIUM_SIDE * STADIUM_SIDE).forEach { index ->
      city.cityMap.setTile(
        STADIUM_COLUMN + index / STADIUM_SIDE,
        STADIUM_ROW + index % STADIUM_SIDE,
        first + index,
      )
    }
    return layerOf(city)
  }

  private fun view(layer: MapLayer, lit: Boolean): BufferedImage =
    rendered(sceneOf(layer, sprites = emptyArray(), nightLights = lit, lightLevel = 1f), VIEW, VIEW)

  private fun channelGains(on: BufferedImage, off: BufferedImage, x: Int, y: Int): List<Int> =
    (0 until CHANNELS).map { channel ->
      val shift = channel * CHANNEL_BITS
      (on.getRGB(x, y) shr shift and CHANNEL_MASK) - (off.getRGB(x, y) shr shift and CHANNEL_MASK)
    }

  private fun gains(layer: MapLayer, xs: IntRange, ys: IntRange): List<Int> {
    val on = view(layer, true)
    val off = view(layer, false)
    return ys.flatMap { y -> xs.flatMap { x -> channelGains(on, off, x, y) } }
  }

  @Test
  fun `adds no more than a faint light to a pixel of the stadium`() {
    val layer = stadium()
    val area = STADIUM_COLUMN * TILE until (STADIUM_COLUMN + STADIUM_SIDE) * TILE

    assertThat(
        gains(layer, area, STADIUM_ROW * TILE until (STADIUM_ROW + STADIUM_SIDE) * TILE).max()
      )
      .isLessThan(MOST_LIGHT_PER_CHANNEL)
  }

  @Test
  fun `adds no more than a faint light beside the stadium`() {
    val layer = stadium()
    val x = (STADIUM_COLUMN - 2) * TILE until (STADIUM_COLUMN + STADIUM_SIDE + 2) * TILE
    val y = (STADIUM_ROW - 2) * TILE until (STADIUM_ROW + STADIUM_SIDE + 2) * TILE

    assertThat(gains(layer, x, y).max()).isLessThan(MOST_LIGHT_PER_CHANNEL)
  }
}

private const val MOST_LIGHT_PER_CHANNEL = 40
