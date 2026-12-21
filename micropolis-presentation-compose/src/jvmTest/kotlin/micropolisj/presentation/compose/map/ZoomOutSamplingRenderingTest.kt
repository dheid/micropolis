package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import java.awt.image.BufferedImage
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private const val WHITE = 0xffffffff.toInt()
private const val BLACK = 0xff000000.toInt()
private const val RED = 0xffff0000.toInt()
private const val BLUE = 0xff0000ff.toInt()
private const val GREEN = 0xff00ff00.toInt()
private const val OCHRE = 0xffc87828.toInt()
private const val MAP_COLUMNS = 16
private const val MAP_ROWS = 8
private const val HALF = 0.5f
private const val SIZE = 30
private const val NEAREST = 0f
private const val OFF = 1f
private const val PAIR = 2f
private const val QUADRUPLE = 4f
private const val MID_GRAY_FROM = 100
private const val MID_GRAY_TO = 220

/**
 * The tile shader averages the pixels of the tile pictures that fall into one screen pixel when the
 * map is zoomed out. The tiles are made by hand, so that the expectation is known exactly.
 */
class ZoomOutSamplingRenderingTest {
  @BeforeEach
  fun registerGraphics() {
    // Compose registers its graphics with the first scene; a picture made before fails
    ImageComposeScene(1, 1) {}.close()
  }

  // cell 0: stripes one pixel wide; cell 1: red; cell 2: blue; cell 3: green; one atlas row
  private val atlas =
    bitmapOf(4 * CELL, CELL) { x, _ ->
      when (x / CELL) {
        0 -> if (x % 2 == 0) WHITE else BLACK
        1 -> RED
        2 -> BLUE
        else -> GREEN
      }
    }

  private fun draw(cells: IntArray, scale: Float, shift: Float, sharp: Float, area: Float) =
    shadedMap(cells, MAP_COLUMNS, atlas, 4, scale, shift, SIZE, SIZE, sharp, area)

  private fun stripes(shift: Float, area: Float, scale: Float = HALF) =
    draw(IntArray(MAP_COLUMNS * MAP_ROWS), scale, shift, NEAREST, area)

  private fun spread(image: BufferedImage): Int {
    val reds = image.allPixels().map { it[0] }
    return reds.max() - reds.min()
  }

  @Test
  fun `stripes drawn at half size are one gray in every pixel`() {
    assertThat(stripes(0f, PAIR).allPixels().distinct()).hasSize(1)
  }

  @Test
  fun `the gray of the stripes lies between black and white`() {
    assertThat(stripes(0f, PAIR).channels(7, 7)[0]).isBetween(MID_GRAY_FROM, MID_GRAY_TO)
  }

  @Test
  fun `stripes stay the same gray after scrolling by one pixel of the picture`() {
    assertThat(stripes(-1f, PAIR).allPixels()).isEqualTo(stripes(0f, PAIR).allPixels())
  }

  @Test
  fun `stripes without the averaging change after scrolling by one pixel`() {
    assertThat(stripes(-1f, OFF).allPixels()).isNotEqualTo(stripes(0f, OFF).allPixels())
  }

  @Test
  fun `stripes at a third of the size differ less between pixels with the averaging`() {
    val third = 1f / 3f

    assertThat(spread(stripes(0f, QUADRUPLE, third))).isLessThan(spread(stripes(0f, OFF, third)))
  }

  @Test
  fun `stripes at a quarter size are one gray as well`() {
    assertThat(stripes(0f, QUADRUPLE, 0.25f).allPixels().distinct()).hasSize(1)
  }

  private fun border(area: Float) =
    draw(
      IntArray(MAP_COLUMNS * MAP_ROWS) { if (it % MAP_COLUMNS < 3) 1 else 2 },
      HALF,
      0.5f,
      1f,
      area,
    )

  @Test
  fun `a border of red and blue has no pixel of the green tile that lies next to blue`() {
    assertThat(border(PAIR).allPixels().filter { it[1] != 0 }).isEmpty()
  }

  @Test
  fun `a border of red and blue blends the two colors on the pixels it crosses`() {
    // the border lies at x = 3 * 16 * 0.5 = 24 screen pixels, between two whole pixels
    assertThat(border(QUADRUPLE).allPixels().filter { it[0] != 0 && it[2] != 0 }).isNotEmpty()
  }

  @Test
  fun `a one-colored area keeps exactly its color`() {
    val ochre = bitmapOf(CELL, CELL) { _, _ -> OCHRE }
    val image =
      shadedMap(
        IntArray(MAP_COLUMNS * MAP_ROWS),
        MAP_COLUMNS,
        ochre,
        1,
        0.3f,
        0.7f,
        SIZE,
        SIZE,
        1f,
        QUADRUPLE,
      )

    assertThat(image.allPixels().distinct()).containsExactly(listOf(0xc8, 0x78, 0x28))
  }
}
