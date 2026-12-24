package micropolisj.presentation.compose.light

import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.LHTHR
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.light.DayPhase
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.presentation.client.maplook.light.ShapedLight
import micropolisj.presentation.client.maplook.light.SunLight
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.map.FINE_TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.emptyFineSet
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import micropolisj.presentation.compose.map.shapeSet
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 224
private const val LAND = 7
private const val COLUMN = 2
private const val ROW = 2
private const val GREEN = 8
private const val HALF_ROOF = 0
private const val FLAT = 1
private const val CHIMNEY = 2

/** Light and shadow by the shapes of the hand-made houses of [shapeSet], one pixel per pixel. */
class ShapedLightRenderingTest {
  private val city = builtCity()
  private val noon = ShapedLight.byDay()
  private val dusk = ShapedLight.forMix(LightMix(DayPhase.DUSK, DayPhase.DUSK, 0))

  private fun view(house: Int, sun: SunLight?, set: GraphicsSet = shapeSet): BufferedImage {
    for (y in 0..LAND) {
      for (x in 0..LAND) {
        city.cityMap.setTile(x, y, DIRT)
      }
    }
    city.cityMap.setTile(COLUMN, ROW, LHTHR + house)
    val layer = layerOf(city, sheets = TileSheets(set))
    val scene =
      sceneOf(
        layer,
        tileSize = FINE_TILE,
        sprites = emptyArray(),
        tilesByShader = true,
        sunLight = sun,
      )
    return rendered(scene, VIEW, VIEW)
  }

  /** How much darker the effect makes the pixel at [x] and [y] of the house, below 0 if lighter. */
  private fun darkening(house: Int, sun: SunLight, x: Int, y: Int): Int =
    green(view(house, null), x, y) - green(view(house, sun), x, y)

  private fun green(image: BufferedImage, x: Int, y: Int): Int =
    image.getRGB(COLUMN * FINE_TILE + x, ROW * FINE_TILE + y) shr GREEN and 0xff

  private fun pixels(image: BufferedImage): IntArray = image.getRGB(0, 0, VIEW, VIEW, null, 0, VIEW)

  @Test
  fun `the low sun lights the left edge of a roof`() {
    assertThat(darkening(HALF_ROOF, dusk, 0, 10)).isNegative()
  }

  @Test
  fun `the low sun leaves the right edge of a roof darker`() {
    assertThat(darkening(HALF_ROOF, dusk, 15, 10)).isPositive()
  }

  @Test
  fun `the middle of a roof stays as it is`() {
    assertThat(darkening(HALF_ROOF, dusk, 7, 16)).isZero()
  }

  @Test
  fun `the light by day is the painted one`() {
    assertThat(darkening(HALF_ROOF, noon, 0, 10)).isZero()
  }

  @Test
  fun `a flat tile stays as it is`() {
    assertThat(pixels(view(FLAT, dusk))).isEqualTo(pixels(view(FLAT, null)))
  }

  @Test
  fun `the shadow of a chimney starts at its foot`() {
    assertThat(darkening(CHIMNEY, noon, 18, 30)).isPositive()
  }

  @Test
  fun `the ground beside the mouth of a chimney is not in its shadow`() {
    assertThat(darkening(CHIMNEY, noon, 18, 7)).isZero()
  }

  @Test
  fun `the shadow of a chimney reaches the next tile`() {
    assertThat(darkening(CHIMNEY, noon, 26, 38)).isPositive()
  }

  @Test
  fun `a shadow ends where its chimney is not high enough`() {
    assertThat(darkening(CHIMNEY, noon, 42, 56)).isZero()
  }

  @Test
  fun `the shadow is longer where the sun is low`() {
    assertThat(darkening(CHIMNEY, dusk, 36, 50)).isPositive()
  }

  @Test
  fun `the wall of a chimney is not in its own shadow`() {
    assertThat(darkening(CHIMNEY, noon, 12, 20)).isZero()
  }

  @Test
  fun `a shadow darkens by no more than the greatest shade`() {
    val before = green(view(CHIMNEY, null), 18, 30)
    assertThat(darkening(CHIMNEY, noon, 18, 30))
      .isLessThanOrEqualTo((before * ShapedLight.MAX_SHADE).toInt() + 1)
  }

  @Test
  fun `a set without height pictures draws as before`() {
    assertThat(pixels(view(HALF_ROOF, dusk, emptyFineSet)))
      .isEqualTo(pixels(view(HALF_ROOF, null, emptyFineSet)))
  }
}
