package micropolisj.presentation.compose.light

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import java.awt.image.BufferedImage
import micropolisj.presentation.client.maplook.light.CloudDrift
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW_WIDTH = 640
private const val VIEW_HEIGHT = 480
private const val SCROLL_COLUMNS = 4
private const val SCROLL_ROWS = 2
private const val SIX_TILES = 6f
private const val GREEN = 8
private const val ALL_BITS = 0xff
private const val ROUNDING = 2

/** The shadows of the clouds as the shader draws them; Skia runs it without a GPU too. */
class CloudShadowRenderingTest {
  private val layer: MapLayer = layerOf(builtCity())

  private fun view(
    clouds: Boolean = true,
    shift: Offset = Offset.Zero,
    level: Float = 1f,
    origin: IntOffset = IntOffset.Zero,
  ): BufferedImage =
    rendered(
      sceneOf(
        layer,
        origin = origin,
        sprites = emptyArray(),
        cloudShadows = clouds,
        cloudShift = shift,
        shadowLevel = level,
      ),
      VIEW_WIDTH,
      VIEW_HEIGHT,
    )

  private fun greens(image: BufferedImage): IntArray =
    image
      .getRGB(0, 0, image.width, image.height, null, 0, image.width)
      .map {
        it shr GREEN and ALL_BITS
      }
      .toIntArray()

  private fun darkness(on: BufferedImage, off: BufferedImage): Int =
    greens(off).sum() - greens(on).sum()

  @Test
  fun `darkens some pixels of the map`() {
    val on = greens(view())
    val off = greens(view(clouds = false))

    assertThat(on.indices.count { on[it] < off[it] }).isPositive()
  }

  @Test
  fun `lightens no pixel`() {
    val on = greens(view())
    val off = greens(view(clouds = false))

    assertThat(on.indices.count { on[it] > off[it] }).isZero()
  }

  @Test
  fun `darkens no pixel by more than the largest shade`() {
    val on = greens(view())
    val off = greens(view(clouds = false))

    assertThat(on.indices.count { on[it] < off[it] * (1f - CloudDrift.MAX_SHADE) - ROUNDING })
      .isZero()
  }

  @Test
  fun `leaves a pixel on the map in the shade of the cloud lighter than a pixel clear of it`() {
    val on = greens(view())
    val off = greens(view(clouds = false))

    assertThat(on.indices.count { on[it] == off[it] }).isPositive()
  }

  @Test
  fun `draws weaker shadows under a lower sun`() {
    val off = view(clouds = false)

    assertThat(darkness(view(level = 0.5f), off)).isLessThan(darkness(view(), off))
  }

  @Test
  fun `draws no shadow when the sun is gone`() {
    assertThat(greens(view(level = 0f))).isEqualTo(greens(view(clouds = false)))
  }

  @Test
  fun `moves the shadows with the wind`() {
    assertThat(greens(view(shift = Offset(SIX_TILES, 0f)))).isNotEqualTo(greens(view()))
  }

  @Test
  fun `shows the same shadows a whole pattern further`() {
    assertThat(greens(view(shift = Offset(CloudDrift.PATTERN_TILES.toFloat(), 0f))))
      .isEqualTo(greens(view()))
  }

  @Test
  fun `moves the shadows with the tiles when the map is scrolled`() {
    val width = VIEW_WIDTH - SCROLL_COLUMNS * TILE
    val height = VIEW_HEIGHT - SCROLL_ROWS * TILE
    val scrolled =
      view(origin = IntOffset(SCROLL_COLUMNS * TILE, SCROLL_ROWS * TILE))
        .getSubimage(0, 0, width, height)
    val still = view().getSubimage(SCROLL_COLUMNS * TILE, SCROLL_ROWS * TILE, width, height)

    assertThat(greens(scrolled)).isEqualTo(greens(still))
  }
}
