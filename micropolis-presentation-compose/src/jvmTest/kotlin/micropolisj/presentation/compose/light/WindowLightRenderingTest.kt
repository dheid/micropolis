package micropolisj.presentation.compose.light

import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileConstants.CZB
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val ROW = 6
private const val DARK_COLUMN = 4
private const val LIT_COLUMN = 12
private const val ARRIVAL = 5_000L
private const val ZONE_TILES = 3
private const val CHANNEL = 0xff

/** The windows as the tile shader draws them at night; Skia runs it without a GPU too. */
class WindowLightRenderingTest {
  private val city = builtCity()
  private var now = 0L

  private fun zone(column: Int) {
    for (row in 0 until ZONE_TILES) {
      for (offset in 0 until ZONE_TILES) {
        city.cityMap.setTile(
          column - 1 + offset,
          ROW - 1 + row,
          (CZB - ZONE_TILES - 1 + row * ZONE_TILES + offset),
        )
      }
    }
  }

  /** Two zones of the same kind, one without power at [DARK_COLUMN], one with at [LIT_COLUMN]. */
  private fun built(reducedMotion: Boolean = true): MapLayer {
    zone(DARK_COLUMN)
    zone(LIT_COLUMN)
    city.cityMap.setTilePower(LIT_COLUMN, ROW, true)
    return layerOf(city, NightTint.night(), { now }, reducedMotion)
  }

  private fun view(layer: MapLayer, dark: Boolean = true, level: Float = 1f): BufferedImage =
    rendered(
      sceneOf(
        layer,
        sprites = emptyArray(),
        tilesByShader = true,
        lightLevel = level,
        darkWindows = dark,
      ),
      VIEW,
      VIEW,
    )

  /** The brightness of the pixels of the zone around [column], all channels added. */
  private fun brightness(image: BufferedImage, column: Int): Long {
    var sum = 0L
    for (y in (ROW - 1) * TILE until (ROW + 2) * TILE) {
      for (x in (column - 1) * TILE until (column + 2) * TILE) {
        val color = image.getRGB(x, y)
        sum += (color and CHANNEL) + (color shr 8 and CHANNEL) + (color shr 16 and CHANNEL)
      }
    }
    return sum
  }

  /** The brightness of the zone at [column] on a map where the power arrives at [ARRIVAL]. */
  private fun brightnessAfter(layer: MapLayer, millis: Long): Long {
    now = ARRIVAL + millis
    layer.windows.advance()
    return brightness(view(layer), DARK_COLUMN)
  }

  /** A layer where the zone at [DARK_COLUMN] gets its power at [ARRIVAL] with the blink on. */
  private fun layerWherePowerArrives(): MapLayer {
    val layer = built(reducedMotion = false)
    now = ARRIVAL
    city.cityMap.setTilePower(DARK_COLUMN, ROW, true)
    layer.windows.markAll()
    return layer
  }

  @Test
  fun `a zone without power is darker at night with the effect than without`() {
    val layer = built()

    assertThat(brightness(view(layer), DARK_COLUMN))
      .isLessThan(brightness(view(layer, dark = false), DARK_COLUMN))
  }

  @Test
  fun `a zone with power looks as it does without the effect`() {
    val layer = built()

    assertThat(brightness(view(layer), LIT_COLUMN))
      .isEqualTo(brightness(view(layer, dark = false), LIT_COLUMN))
  }

  @Test
  fun `nothing changes by day`() {
    val layer = built()

    assertThat(brightness(view(layer, level = 0f), DARK_COLUMN))
      .isEqualTo(brightness(view(layer, dark = false, level = 0f), DARK_COLUMN))
  }

  @Test
  fun `the dusk darkens the windows less than the night`() {
    val layer = built()

    assertThat(brightness(view(layer, level = 0.4f), DARK_COLUMN))
      .isGreaterThan(brightness(view(layer, level = 1f), DARK_COLUMN))
  }

  @Test
  fun `the windows of a zone differ a hundred and three hundred milliseconds after power arrives`() {
    val layer = layerWherePowerArrives()
    val early = brightnessAfter(layer, 100)

    assertThat(brightnessAfter(layer, 300)).isNotEqualTo(early)
  }

  @Test
  fun `the windows are lit again three hundred milliseconds after power arrives`() {
    val layer = layerWherePowerArrives()

    assertThat(brightnessAfter(layer, 300))
      .isEqualTo(brightness(view(layer, dark = false), DARK_COLUMN))
  }

  @Test
  fun `the windows blink out a hundred milliseconds after power arrives`() {
    val layer = layerWherePowerArrives()

    assertThat(brightnessAfter(layer, 100))
      .isLessThan(brightness(view(layer, dark = false), DARK_COLUMN))
  }

  @Test
  fun `no further frame is needed five hundred milliseconds after power arrives`() {
    val layer = layerWherePowerArrives()
    now = ARRIVAL + 500

    assertThat(layer.windows.advance()).isFalse()
  }
}
