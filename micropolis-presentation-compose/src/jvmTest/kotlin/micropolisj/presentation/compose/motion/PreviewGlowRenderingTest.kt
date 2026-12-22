package micropolisj.presentation.compose.motion

import java.awt.image.BufferedImage
import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.client.map.CursorArea
import micropolisj.presentation.client.map.ToolCursorColors
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.client.maplook.effect.PreviewContrast
import micropolisj.presentation.client.maplook.effect.PreviewGlow
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val AREA_X = 5
private const val AREA_Y = 10
private const val AREA_SIZE = 3
private const val CLASSIC_CURSOR_BORDER = 0xFF00FF00.toInt()
private const val CLASSIC_CURSOR_FILL = 0x6000FF00
private const val BRIGHT = 0xF0
private const val DARK = 0x20
private const val GRAY_DIFFERENCE = 40
private const val LOW_MILLIS = PreviewGlow.PERIOD_MILLIS / 2
private const val CONTRAST = 3f

/** The glowing preview as the shader draws it; Skia runs it without a GPU too. */
class PreviewGlowRenderingTest {
  private val city = builtCity()
  private val layer: MapLayer = layerOf(city)

  private fun mark(blocked: Set<CityLocation> = emptySet()): ToolMark =
    ToolMark(
      CursorArea(AREA_X, AREA_Y, AREA_SIZE, AREA_SIZE),
      ToolCursorColors(CLASSIC_CURSOR_BORDER, CLASSIC_CURSOR_FILL),
      blocked,
      emptySet(),
    )

  private fun allBlocked(): Set<CityLocation> =
    (AREA_X until AREA_X + AREA_SIZE)
      .flatMap { x -> (AREA_Y until AREA_Y + AREA_SIZE).map { y -> CityLocation(x, y) } }
      .toSet()

  private fun view(cursor: ToolMark?, glowing: Boolean, millis: Int = 0): BufferedImage =
    rendered(
      sceneOf(
        layer,
        sprites = emptyArray(),
        cursor = cursor,
        previewGlow = glowing,
        previewMillis = millis,
      ),
      VIEW,
      VIEW,
    )

  private fun channel(color: Int, shift: Int): Int = color shr shift and 0xff

  private fun gray(color: Int): Int =
    (channel(color, 16) + channel(color, 8) + channel(color, 0)) / 3

  private val left = AREA_X * TILE
  private val top = AREA_Y * TILE
  private val middle = AREA_Y * TILE + AREA_SIZE * TILE / 2

  /** The pixel on the outer half of the outline at the left edge of the area. */
  private fun core(image: BufferedImage): Int = image.getRGB(left, middle)

  /** The pixel on the inner half of the outline at the left edge of the area. */
  private fun rim(image: BufferedImage): Int = image.getRGB(left + 1, middle)

  /** How many pixels of the inside of the area differ in gray by [GRAY_DIFFERENCE] or more. */
  private fun grayChanges(first: BufferedImage, second: BufferedImage): Int {
    val inside = (left + 4 until left + AREA_SIZE * TILE - 4)
    return inside.sumOf { x ->
      (top + 4 until top + AREA_SIZE * TILE - 4).count { y ->
        Math.abs(gray(first.getRGB(x, y)) - gray(second.getRGB(x, y))) >= GRAY_DIFFERENCE
      }
    }
  }

  /** How many pixels along the top edge of the area equal those of the picture without glow. */
  private fun gapsAlongTop(glowing: BufferedImage, plain: BufferedImage): Int =
    (left until left + AREA_SIZE * TILE).count { x ->
      glowing.getRGB(x, top) == plain.getRGB(x, top)
    }

  @Test
  fun `draws a bright core on the outline`() {
    assertThat(gray(core(view(mark(), true)))).isGreaterThanOrEqualTo(BRIGHT)
  }

  @Test
  fun `draws a dark rim inside the core`() {
    assertThat(gray(rim(view(mark(), true)))).isLessThanOrEqualTo(DARK)
  }

  @Test
  fun `dims the outline at the low point of the pulse`() {
    assertThat(gray(core(view(mark(), true, LOW_MILLIS))))
      .isLessThan(gray(core(view(mark(), true, 0))))
  }

  @Test
  fun `keeps the outline readable on the ground at the low point of the pulse`() {
    val ground = view(mark(), false).getRGB(left, middle)
    val dimmed = core(view(mark(), true, LOW_MILLIS))
    val rim = rim(view(mark(), true, LOW_MILLIS))

    assertThat(
        maxOf(
          PreviewContrast.ratio(dimmed and 0xFFFFFF, ground and 0xFFFFFF),
          PreviewContrast.ratio(rim and 0xFFFFFF, ground and 0xFFFFFF),
        )
      )
      .isGreaterThanOrEqualTo(CONTRAST)
  }

  @Test
  fun `lets the outline glow outward`() {
    assertThat(view(mark(), true).getRGB(left - 5, middle))
      .isNotEqualTo(view(mark(), false).getRGB(left - 5, middle))
  }

  @Test
  fun `hatches a spot that cannot be built on`() {
    assertThat(grayChanges(view(mark(allBlocked()), true), view(mark(allBlocked()), false)))
      .isPositive()
  }

  @Test
  fun `draws no hatching on a spot that can be built on`() {
    assertThat(grayChanges(view(mark(), true), view(mark(), false))).isZero()
  }

  @Test
  fun `breaks the outline of a spot that cannot be built on`() {
    assertThat(gapsAlongTop(view(mark(allBlocked()), true), view(mark(allBlocked()), false)))
      .isPositive()
  }

  @Test
  fun `leaves the outline of a spot that can be built on whole`() {
    assertThat(gapsAlongTop(view(mark(), true), view(mark(), false))).isZero()
  }

  @Test
  fun `hatches only the blocked tile of a spot that is partly open`() {
    val blockedTile = mark(setOf(CityLocation(AREA_X, AREA_Y)))

    assertThat(grayChanges(view(blockedTile, true), view(blockedTile, false))).isPositive()
  }

  @Test
  fun `draws exactly as before while the switch is off`() {
    assertThat(view(mark(allBlocked()), false).getRGB(left, middle))
      .isEqualTo(view(mark(allBlocked()), false, LOW_MILLIS).getRGB(left, middle))
  }

  @Test
  fun `draws nothing without a cursor`() {
    assertThat(view(null, true).getRGB(left, middle))
      .isEqualTo(view(null, false).getRGB(left, middle))
  }
}
