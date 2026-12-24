package micropolisj.presentation.compose.light

import androidx.compose.ui.geometry.Offset
import java.awt.image.BufferedImage
import micropolisj.presentation.client.map.CursorArea
import micropolisj.presentation.client.map.ToolCursorColors
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.client.maplook.light.Altitude
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW_WIDTH = 640
private const val VIEW_HEIGHT = 480
private const val FAR_OUT = 0.25f
private const val NEAR = 1f
private const val GREEN = 8
private const val ALL_BITS = 0xff
private const val POINTER_COLUMN = 60
private const val POINTER_ROW = 50
private const val CURSOR_SIZE = 3
private const val PIXELS_PER_TILE_FAR_OUT = 4
private const val NEAR_POINTER = 6
private const val ROUNDING = 2
private const val OPAQUE_GREEN = 0x6000FF00

/** The haze and the clouds as the shader draws them over the map; Skia runs it without a GPU. */
class HighCloudRenderingTest {
  private val layer: MapLayer = layerOf(builtCity())

  private val pointer =
    ToolMark(
      CursorArea(POINTER_COLUMN, POINTER_ROW, CURSOR_SIZE, CURSOR_SIZE),
      ToolCursorColors(0xFF00FF00.toInt(), OPAQUE_GREEN),
      emptySet(),
      emptySet(),
    )

  private fun view(
    clouds: Boolean = true,
    scale: Float = FAR_OUT,
    sun: Float = 1f,
    shift: Offset = Offset.Zero,
    cursor: ToolMark? = null,
  ): BufferedImage =
    rendered(
      sceneOf(
        layer,
        sprites = emptyArray(),
        cursor = cursor,
        highClouds = clouds,
        shadowLevel = sun,
        cloudShift = shift,
      ),
      VIEW_WIDTH,
      VIEW_HEIGHT,
      scale,
    )

  private fun greens(image: BufferedImage): IntArray =
    image
      .getRGB(0, 0, image.width, image.height, null, 0, image.width)
      .map { it shr GREEN and ALL_BITS }
      .toIntArray()

  @Test
  fun `lightens some pixels of the map zoomed far out`() {
    val on = greens(view())
    val off = greens(view(clouds = false))

    assertThat(on.indices.count { on[it] > off[it] }).isPositive()
  }

  @Test
  fun `darkens no pixel by day`() {
    val on = greens(view())
    val off = greens(view(clouds = false))

    assertThat(on.indices.count { on[it] < off[it] }).isZero()
  }

  @Test
  fun `draws the map as without the switch at tiles of sixteen pixels`() {
    assertThat(greens(view(scale = NEAR))).isEqualTo(greens(view(clouds = false, scale = NEAR)))
  }

  @Test
  fun `leaves the pixels around the pointer as they are`() {
    val on = view(cursor = pointer)
    val off = view(clouds = false, cursor = pointer)
    val x = (POINTER_COLUMN + 1) * PIXELS_PER_TILE_FAR_OUT - NEAR_POINTER
    val y = (POINTER_ROW + 1) * PIXELS_PER_TILE_FAR_OUT - NEAR_POINTER
    val size = 2 * NEAR_POINTER

    assertThat(greens(on.getSubimage(x, y, size, size)))
      .isEqualTo(greens(off.getSubimage(x, y, size, size)))
  }

  @Test
  fun `lets every pixel of the map show through`() {
    val on = greens(view())
    val off = greens(view(clouds = false))
    val most = Altitude.MAX_HAZE + Altitude.MAX_CLOUD_OPACITY

    assertThat(on.indices.count { on[it] - off[it] > (ALL_BITS - off[it]) * most + ROUNDING })
      .isZero()
  }

  @Test
  fun `draws darker clouds at night than by day`() {
    assertThat(greens(view(sun = 0f)).sum()).isLessThan(greens(view()).sum())
  }

  @Test
  fun `moves the clouds with the wind`() {
    assertThat(greens(view(shift = Offset(60f, 0f)))).isNotEqualTo(greens(view()))
  }
}
