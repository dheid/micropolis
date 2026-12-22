package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.Color
import java.awt.image.BufferedImage
import micropolisj.foundation.map.CityLocation
import micropolisj.gameplay.tool.MicropolisTool
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 40 * TILE
private const val ORANGE = 0xFFFF8800.toInt()
private val MARK_COLOR = Color(ORANGE)
private const val CLEARLY_BRIGHTER = 0x40
// the accent of the light theme, about as bright as the asphalt
private val DARK_TEAL = Color(0xFF00695C)

/** A station tool marks every reached road tile with a dot in its middle. */
class ReachDrawingTest {
  private val layer =
    layerOf(builtCity().also { MicropolisTool.ROADS.beginStroke(it.toolTarget, 5, 6).apply() })
  private val reached = setOf(CityLocation(5, 6), CityLocation(9, 8))

  private fun drawn(reach: Set<CityLocation>): BufferedImage =
    rendered(sceneOf(layer, reach = reach, markColor = MARK_COLOR), VIEW, VIEW)

  private fun changedTiles(before: BufferedImage, after: BufferedImage): Set<CityLocation> =
    (0 until VIEW * VIEW)
      .filter { before.getRGB(it % VIEW, it / VIEW) != after.getRGB(it % VIEW, it / VIEW) }
      .map { CityLocation(it % VIEW / TILE, it / VIEW / TILE) }
      .toSet()

  private fun gray(rgb: Int): Int =
    ((rgb shr 16 and 0xFF) * 30 + (rgb shr 8 and 0xFF) * 59 + (rgb and 0xFF) * 11) / 100

  @Test
  fun `changes exactly the reached tiles`() {
    assertThat(changedTiles(drawn(setOf()), drawn(reached))).isEqualTo(reached)
  }

  @Test
  fun `puts the dot in the middle of the tile`() {
    val picture = drawn(reached)

    assertThat(picture.getRGB(5 * TILE + TILE / 2, 6 * TILE + TILE / 2)).isEqualTo(ORANGE)
  }

  @Test
  fun `changes no pixel for a tile outside the shown part`() {
    val outside = setOf(CityLocation(60, 6), CityLocation(5, 60))

    assertThat(changedTiles(drawn(setOf()), drawn(outside))).isEmpty()
  }

  @Test
  fun `stands out in grayscale on a dark road even in a dark color`() {
    val size = 2 * TILE
    val scene = sceneOf(layer, tileSize = size, reach = reached, markColor = DARK_TEAL)
    val bare = sceneOf(layer, tileSize = size)
    val x = 5 * size + size / 2
    val y = 6 * size + size / 2
    val picture = rendered(scene, VIEW, VIEW)
    // below the middle of the tile, past the dot (a sixth of the tile) and its dark outline
    val rim = gray(picture.getRGB(x, y + size / 4))
    val outline = gray(picture.getRGB(x, y + size / 6 + 1))
    val road = gray(rendered(bare, VIEW, VIEW).getRGB(x, y + size / 4))

    assertThat(listOf(rim - road, rim - outline)).allMatch { it > CLEARLY_BRIGHTER }
  }
}
