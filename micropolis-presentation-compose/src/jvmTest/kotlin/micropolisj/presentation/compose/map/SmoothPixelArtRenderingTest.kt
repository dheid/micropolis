package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import kotlin.math.abs
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private const val WHITE = 0xffffffff.toInt()
private const val BLACK = 0xff000000.toInt()
private const val RED = 0xffff0000.toInt()
private const val OCHRE = 0xffc87828.toInt()
private const val DIAGONAL = 0
private const val FOREIGN = 1
private const val BLANK = 2
private const val ATLAS_COLUMNS = 3
private const val MAP_TILES = 4
private const val SCALE = 4
private const val VIEW = MAP_TILES * CELL * SCALE
private const val MIDDLE_GRAY = 128
private const val ON = 1f
private const val SHARP = 1f
private const val ONE_SAMPLE = 1f
private const val BORDER_ROW = CELL * SCALE

// the line ends in the corner of the map, which the upscaler rounds; the rows below are its middle
private const val LINE_START = 2 * SCALE

/**
 * The tile shader redraws zoomed-in pixel art with smooth edges (xBR) when `smooth` is 1. The tiles
 * are made by hand, so that the expectation is known exactly.
 */
class SmoothPixelArtRenderingTest {
  @BeforeEach
  fun registerGraphics() {
    // Compose registers its graphics with the first scene; a picture made before fails
    ImageComposeScene(1, 1) {}.close()
  }

  // cell 0: a black diagonal on white; cell 1: red, the neighbor of cell 0 in the atlas that the
  // map never shows; cell 2: white
  private val atlas =
    bitmapOf(ATLAS_COLUMNS * CELL, CELL) { x, y ->
      when (x / CELL) {
        DIAGONAL -> if (x == y) BLACK else WHITE
        FOREIGN -> RED
        else -> WHITE
      }
    }

  // the diagonal tiles on the diagonal of the map, so that one line runs through all of them
  private val diagonalMap =
    IntArray(MAP_TILES * MAP_TILES) {
      if (it % MAP_TILES == it / MAP_TILES) DIAGONAL else BLANK
    }

  private fun diagonal(smooth: Float, mask: Int = 0xff): BufferedImage =
    shadedMap(
      diagonalMap,
      MAP_TILES,
      atlas,
      ATLAS_COLUMNS,
      SCALE.toFloat(),
      0f,
      VIEW,
      VIEW,
      SHARP,
      ONE_SAMPLE,
      smooth,
      maskOf(MAP_TILES, MAP_TILES) { _, _ -> mask },
    )

  // the left edge of the line in the screen row y: the first pixel darker than middle gray
  private fun BufferedImage.edgeAt(y: Int): Int =
    (0 until width).first { channels(it, y)[0] < MIDDLE_GRAY }

  // the largest jump of the left edge from one screen row to the next among [rows]
  private fun BufferedImage.largestStep(rows: IntRange): Int =
    rows.zipWithNext { above, below -> abs(edgeAt(below) - edgeAt(above)) }.max()

  @Test
  fun `a diagonal drawn four times as large has no step larger than one screen pixel`() {
    assertThat(diagonal(ON).largestStep(LINE_START until BORDER_ROW - SCALE)).isLessThanOrEqualTo(1)
  }

  @Test
  fun `a diagonal joins the next tile without a notch at the border`() {
    assertThat(diagonal(ON).largestStep(BORDER_ROW - SCALE until BORDER_ROW + SCALE))
      .isLessThanOrEqualTo(1)
  }

  @Test
  fun `an upscaled diagonal holds only black, white and the grays between them`() {
    assertThat(diagonal(ON).allPixels().filter { it.distinct().size > 1 }).isEmpty()
  }

  @Test
  fun `a tile that the mask leaves out is drawn as without the upscaling`() {
    assertThat(diagonal(ON, mask = 0).allPixels()).isEqualTo(diagonal(0f).allPixels())
  }

  @Test
  fun `a checker pattern keeps the color of every pixel in its middle`() {
    val checker = bitmapOf(CELL, CELL) { x, y -> if ((x + y) % 2 == 0) BLACK else WHITE }
    val image =
      shadedMap(
        IntArray(MAP_TILES * MAP_TILES),
        MAP_TILES,
        checker,
        1,
        SCALE.toFloat(),
        0f,
        VIEW,
        VIEW,
        SHARP,
        ONE_SAMPLE,
        ON,
      )
    val half = SCALE / 2
    val middles =
      (0 until MAP_TILES * CELL).flatMap { y ->
        (0 until MAP_TILES * CELL).map { x -> image.channels(x * SCALE + half, y * SCALE + half) }
      }
    val expected =
      (0 until MAP_TILES * CELL).flatMap { y ->
        (0 until MAP_TILES * CELL).map { x ->
          if ((x + y) % 2 == 0) listOf(0, 0, 0) else listOf(255, 255, 255)
        }
      }

    assertThat(middles).isEqualTo(expected)
  }

  @Test
  fun `a one-colored area keeps exactly its color`() {
    val ochre = bitmapOf(CELL, CELL) { _, _ -> OCHRE }
    val image =
      shadedMap(
        IntArray(MAP_TILES * MAP_TILES),
        MAP_TILES,
        ochre,
        1,
        SCALE.toFloat(),
        0.3f,
        VIEW,
        VIEW,
        SHARP,
        ONE_SAMPLE,
        ON,
      )

    assertThat(image.allPixels().distinct()).containsExactly(listOf(0xc8, 0x78, 0x28))
  }
}
