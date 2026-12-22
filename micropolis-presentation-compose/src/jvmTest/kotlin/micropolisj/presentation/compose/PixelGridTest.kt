package micropolisj.presentation.compose

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val BLACK = 0xFF000000.toInt()
private const val WHITE = 0xFFFFFFFF.toInt()
private const val RED = 0xFFFF0000.toInt()
private const val BLUE = 0xFF0000FF.toInt()

class PixelGridTest {
  private fun pixelsOf(grid: PixelGrid): List<Int> =
    IntArray(grid.width * grid.height).also { grid.copyInto(it, grid.width, 0) }.toList()

  @Test
  fun mixesThePixelsThatFallTogether() {
    val checkered = PixelGrid(2, 2, intArrayOf(BLACK, WHITE, WHITE, BLACK))

    assertThat(pixelsOf(checkered.scaledTo(1, 1))).containsExactly(0xFF7F7F7F.toInt())
  }

  @Test
  fun weighsAPixelByThePartItCovers() {
    val row = PixelGrid(3, 1, intArrayOf(RED, BLACK, BLUE))

    // one and a half pixels each: two thirds of the color and one third of black
    assertThat(pixelsOf(row.scaledTo(2, 1))).containsExactly(0xFFAA0000.toInt(), 0xFF0000AA.toInt())
  }

  @Test
  fun repeatsThePixelsOfALargerPicture() {
    val row = PixelGrid(2, 1, intArrayOf(RED, BLUE))

    assertThat(pixelsOf(row.scaledTo(4, 1))).containsExactly(RED, RED, BLUE, BLUE)
  }
}
