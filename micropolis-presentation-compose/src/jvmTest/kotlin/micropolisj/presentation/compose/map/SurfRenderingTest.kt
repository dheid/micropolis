package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.IntOffset
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.client.maplook.light.DayPhase
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TILES = 4
private const val SIZE = TILES * TILE
private val SHORE = 12.toChar()
private val EVENING = LightMix(DayPhase.DAY, DayPhase.DUSK, 600)
private const val QUARTER_CYCLE_LOOPS = 8
private const val GREEN_SHIFT = 8
private const val COLOR_MASK = 0xff
private const val RED_SHIFT = 16

/** The surf of the modern mode: foam on the water of the shore tiles; same-machine pictures. */
class SurfRenderingTest {
  private val city = builtCity()

  private fun layer(tile: Char, reducedMotion: Boolean = false): MapLayer {
    ImageComposeScene(1, 1) {}.close()
    for (y in 0 until TILES) {
      for (x in 0 until TILES) {
        city.cityMap.setTile(x, y, tile)
      }
    }
    val motion = MapMotion(StoppedTimer) {}
    motion.setReducedMotion(reducedMotion)
    return MapLayer(city.mapSource, motion, TileFrames.load(), TileSheets(), TileTints.none())
  }

  private fun pixels(
    tile: Char,
    loops: Int = 0,
    surf: Boolean = true,
    reducedMotion: Boolean = false,
    light: LightMix? = null,
  ): IntArray {
    val layer = layer(tile, reducedMotion)
    repeat(loops) { layer.tilesAnimated() }
    val scene = sceneOf(layer, IntOffset.Zero, tilesByShader = true, surf = surf, light = light)
    return rendered(scene, SIZE, SIZE).getRGB(0, 0, SIZE, SIZE, null, 0, SIZE)
  }

  private fun brightness(color: Int): Int =
    (color shr RED_SHIFT and COLOR_MASK) +
      (color shr GREEN_SHIFT and COLOR_MASK) +
      (color and COLOR_MASK)

  private fun total(shown: IntArray): Int = shown.sumOf(::brightness)

  private fun peakAndLow(tile: Char): Pair<IntArray, IntArray> {
    val phases = listOf(0, 1, 2, 3).map { pixels(tile, loops = it * QUARTER_CYCLE_LOOPS) }
    val brightest = IntArray(SIZE * SIZE) { at -> phases.maxOf { brightness(it[at]) } }
    val darkest = IntArray(SIZE * SIZE) { at -> phases.minOf { brightness(it[at]) } }
    return brightest to darkest
  }

  @Test
  fun `foam lightens the water of a shore`() {
    assertThat(total(pixels(SHORE, loops = QUARTER_CYCLE_LOOPS)))
      .isGreaterThan(total(pixels(SHORE, loops = QUARTER_CYCLE_LOOPS, surf = false)))
  }

  @Test
  fun `a water pixel next to land is lighter at the peak than at the low point`() {
    val (peak, low) = peakAndLow(SHORE)

    assertThat(peak.indices.any { brightness(peak[it]) > brightness(low[it]) }).isTrue()
  }

  @Test
  fun `open water stays as without the switch`() {
    assertThat(pixels(RIVER, loops = QUARTER_CYCLE_LOOPS))
      .isEqualTo(pixels(RIVER, loops = QUARTER_CYCLE_LOOPS, surf = false))
  }

  @Test
  fun `land stays as without the switch`() {
    assertThat(pixels(DIRT, loops = QUARTER_CYCLE_LOOPS))
      .isEqualTo(pixels(DIRT, loops = QUARTER_CYCLE_LOOPS, surf = false))
  }

  @Test
  fun `with the switch off a shore draws as the plain shader`() {
    assertThat(pixels(SHORE, loops = QUARTER_CYCLE_LOOPS, surf = false))
      .isEqualTo(pixels(SHORE, loops = 0, surf = false))
  }

  @Test
  fun `with reduced motion the foam stands still`() {
    assertThat(pixels(SHORE, loops = QUARTER_CYCLE_LOOPS, reducedMotion = true))
      .isEqualTo(pixels(SHORE, loops = 0, reducedMotion = true))
  }

  @Test
  fun `with reduced motion the foam is there at half strength`() {
    assertThat(total(pixels(SHORE, reducedMotion = true)))
      .isGreaterThan(total(pixels(SHORE, surf = false, reducedMotion = true)))
  }

  @Test
  fun `the foam is whole after a cycle`() {
    assertThat(pixels(SHORE, loops = 32)).isEqualTo(pixels(SHORE))
  }

  @Test
  fun `the foam shows in the evening light too`() {
    assertThat(total(pixels(SHORE, light = EVENING)))
      .isGreaterThan(total(pixels(SHORE, surf = false, light = EVENING)))
  }
}
