package micropolisj.presentation.compose.effect

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.skiaCanvas
import java.util.Random
import kotlin.math.abs
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val DOTS = 3000
private const val BACKGROUND = 0xFF305070.toInt()

/**
 * Vertex colors are blended with a rounding of their own, which adds up where many translucent dots
 * cover each other.
 */
private const val ROUNDING = 4

/** A batch of rectangles looks like the same rectangles drawn one by one. */
class RectBatchTest {
  private class Dot(val left: Float, val top: Float, val edge: Float, val argb: Int)

  /** Overlapping dots at fractional places with every alpha. */
  private fun dots(seed: Long, alpha: (Int) -> Int = { it % 256 }): List<Dot> {
    val random = Random(seed)
    return List(DOTS) {
      Dot(
        random.nextFloat() * PICTURE_WIDTH,
        random.nextFloat() * PICTURE_HEIGHT,
        1 + random.nextFloat() * 8,
        (alpha(it) shl 24) or random.nextInt(0x1000000),
      )
    }
  }

  private fun picture(draw: DrawScope.() -> Unit): IntArray {
    val pixels =
      pictureWith(emptyList()) {
        drawRect(Color(BACKGROUND))
        draw()
      }
    return pixels.buffer.copyOf()
  }

  private fun oneByOne(dots: List<Dot>): IntArray = picture {
    val paint = Paint().apply { isAntiAlias = false }
    drawIntoCanvas { canvas ->
      for (dot in dots) {
        paint.color = Color(dot.argb)
        canvas.drawRect(dot.left, dot.top, dot.left + dot.edge, dot.top + dot.edge, paint)
      }
    }
  }

  private fun RectBatch.batched(dots: List<Dot>): IntArray = picture {
    clear()
    for (dot in dots) {
      add(dot.left, dot.top, dot.left + dot.edge, dot.top + dot.edge, dot.argb)
    }
    drawIntoCanvas { draw(it.skiaCanvas) }
  }

  /** The largest difference of a color channel between two pictures. */
  private fun difference(one: IntArray, other: IntArray): Int =
    one.indices.maxOf { pixel ->
      listOf(0, 8, 16).maxOf { shift ->
        abs((one[pixel] ushr shift and 0xFF) - (other[pixel] ushr shift and 0xFF))
      }
    }

  @Test
  fun `covers the same pixels in the same order as rectangles drawn one by one`() {
    val dots = dots(1) { 0xFF }

    assertThat(RectBatch().batched(dots)).isEqualTo(oneByOne(dots))
  }

  @Test
  fun `blends every alpha like rectangles drawn one by one`() {
    val dots = dots(1)

    assertThat(difference(RectBatch().batched(dots), oneByOne(dots))).isLessThanOrEqualTo(ROUNDING)
  }

  @Test
  fun `forgets the rectangles of the picture before`() {
    val batch = RectBatch()
    batch.batched(dots(1))
    val few = dots(2) { 0xFF }.take(5)

    assertThat(batch.batched(few)).isEqualTo(oneByOne(few))
  }
}
