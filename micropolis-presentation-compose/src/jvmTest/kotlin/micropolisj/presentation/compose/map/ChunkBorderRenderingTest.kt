package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import micropolisj.testing.GoldenImage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val ZOOMED_TILE = 24
private const val DISPLAY_SCALE = 1.25f

/**
 * The map draws its picture in chunks, but must look as it did when it drew one picture: the
 * expected images were drawn before the map was split.
 */
class ChunkBorderRenderingTest {
  private val city = builtCity()
  private val layer = layerOf(city)

  @Test
  fun smoothScalingMixesThePixelsAcrossTheBorderOfTwoChunks() {
    // the borders of the chunks at tile 16 fall inside pixels of the screen at this scale
    val scene =
      sceneOf(
        layer,
        origin = IntOffset(12 * ZOOMED_TILE + 1, 12 * ZOOMED_TILE + 1),
        tileSize = ZOOMED_TILE,
        scaling = MapScaling.SMOOTH,
      )

    val drawn = rendered(scene, VIEW, VIEW, DISPLAY_SCALE)

    assertThat(GoldenImage("city-map-chunk-border").mismatch(drawn)).isEmpty()
  }

  @Test
  fun pixelatedScalingKeepsThePixelsAcrossTheBorderOfTwoChunks() {
    val scene =
      sceneOf(
        layer,
        origin = IntOffset(12 * ZOOMED_TILE + 1, 12 * ZOOMED_TILE + 1),
        tileSize = ZOOMED_TILE,
        scaling = MapScaling.PIXELATED,
      )

    val drawn = rendered(scene, VIEW, VIEW, DISPLAY_SCALE)

    assertThat(GoldenImage("city-map-chunk-border-pixelated").mismatch(drawn)).isEmpty()
  }

  @Test
  fun anEarthquakeMovesTheRowsOfEveryChunkSideways() {
    val scene =
      sceneOf(layer, origin = IntOffset(10 * TILE, 10 * TILE), rowOffset = { it % 3 * 2 - 2 })

    val drawn = rendered(scene, VIEW, VIEW)

    assertThat(GoldenImage("city-map-shaken").mismatch(drawn)).isEmpty()
  }
}
