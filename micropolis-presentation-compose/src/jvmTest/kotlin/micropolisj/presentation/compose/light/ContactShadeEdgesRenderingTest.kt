package micropolisj.presentation.compose.light

import java.awt.image.BufferedImage
import kotlin.math.hypot
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileConstants.WOODS
import micropolisj.presentation.client.maplook.light.ContactShade
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 256
private const val OPEN_LAND_FROM = 3
private const val OPEN_LAND_TO = 14
private const val WOOD_COLUMN = 6
private const val WOOD_ROW = 6
private const val WATER_FROM = 9
private const val WATER_TO = 11
// the part of the picture the tests look at, which the power plant of the city does not reach
private const val WATCHED = 16 * TILE
private const val BYTE = 0xff
private const val BLUEISH = 25
private const val REACH_PIXELS = ContactShade.REACH * TILE

/**
 * The contact shade follows the edge the player sees: the ragged, bent edge of woods and of water
 * with the soft borders on, not the grid of the tiles beside them. The tests look at the drawn
 * pictures with and without the shade, so that they hold on every platform.
 */
class ContactShadeEdgesRenderingTest {
  private val city = builtCity()

  private fun openLand() {
    for (y in OPEN_LAND_FROM..OPEN_LAND_TO) {
      for (x in OPEN_LAND_FROM..OPEN_LAND_TO) {
        city.cityMap.setTile(x, y, DIRT)
      }
    }
  }

  /** Open land with one wood tile. */
  private fun landWithWood(): MapLayer {
    openLand()
    city.cityMap.setTile(WOOD_COLUMN, WOOD_ROW, WOODS)
    return layerOf(city)
  }

  /** Open land with a pond of 3 by 3 tiles. */
  private fun landWithPond(): MapLayer {
    openLand()
    for (y in WATER_FROM..WATER_TO) {
      for (x in WATER_FROM..WATER_TO) {
        city.cityMap.setTile(x, y, RIVER)
      }
    }
    return layerOf(city)
  }

  // the modern look the contact shade has to follow: tiles by shader, ground and borders bent
  private fun view(layer: MapLayer, contact: Boolean): BufferedImage =
    rendered(
      sceneOf(
        layer,
        sprites = emptyArray(),
        tilesByShader = true,
        groundVariation = true,
        softBorders = true,
        contactShadows = contact,
      ),
      VIEW,
      VIEW,
    )

  private fun BufferedImage.channelSum(x: Int, y: Int): Int {
    val rgb = getRGB(x, y)
    return (rgb shr 16 and BYTE) + (rgb shr 8 and BYTE) + (rgb and BYTE)
  }

  private fun BufferedImage.isWet(x: Int, y: Int): Boolean {
    return x in 0 until width && y in 0 until height && isBlueAt(x, y)
  }

  private fun BufferedImage.isBlueAt(x: Int, y: Int): Boolean {
    val rgb = getRGB(x, y)
    val blue = rgb and BYTE
    return blue > (rgb shr 16 and BYTE) + BLUEISH && blue > (rgb shr 8 and BYTE) + BLUEISH
  }

  private fun BufferedImage.isDeepInWater(x: Int, y: Int): Boolean =
    (-1..1).all { dy -> (-1..1).all { dx -> isWet(x + dx, y + dy) } }

  private val screen: List<Pair<Int, Int>> =
    (0 until WATCHED).flatMap { y -> (0 until WATCHED).map { x -> x to y } }

  private fun darkened(on: BufferedImage, off: BufferedImage): List<Pair<Int, Int>> =
    screen.filter { (x, y) ->
      on.channelSum(x, y) < off.channelSum(x, y)
    }

  private fun wetPixels(off: BufferedImage): List<Pair<Int, Int>> = screen.filter { (x, y) ->
    off.isWet(x, y)
  }

  private fun distanceTo(water: List<Pair<Int, Int>>, at: Pair<Int, Int>): Double =
    water.minOf { (x, y) ->
      hypot((x - at.first).toDouble(), (y - at.second).toDouble())
    }

  @Test
  fun `draws no shade around a lone wood tile`() {
    val layer = landWithWood()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(darkened(on, off).size).isZero()
  }

  @Test
  fun `draws no shade on the water of a pond`() {
    val layer = landWithPond()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(darkened(on, off).count { (x, y) -> off.isDeepInWater(x, y) }).isZero()
  }

  @Test
  fun `draws no shade farther from the water than the reach of the shade`() {
    val layer = landWithPond()
    val on = view(layer, true)
    val off = view(layer, false)
    val water = wetPixels(off)

    assertThat(darkened(on, off).count { distanceTo(water, it) > REACH_PIXELS + 1.5 }).isZero()
  }

  @Test
  fun `shades the land right at the edge of the water`() {
    val layer = landWithPond()
    val on = view(layer, true)
    val off = view(layer, false)
    val water = wetPixels(off)
    val atTheEdge =
      darkened(on, off).filter { (x, y) ->
        !off.isWet(x, y) && distanceTo(water, x to y) <= 2.0
      }

    assertThat(atTheEdge.size).isGreaterThan(WATER_FROM)
  }
}
