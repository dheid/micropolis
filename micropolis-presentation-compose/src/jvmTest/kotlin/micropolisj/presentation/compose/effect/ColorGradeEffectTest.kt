package micropolisj.presentation.compose.effect

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import kotlin.math.abs
import micropolisj.presentation.client.maplook.effect.CityMood
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val ONE_STEP = 1.5f / 255
private const val MIDDLE = 50
private const val CORNER = 1
private val PLAIN_GREEN = Color(0xff408040)

/**
 * The color grade follows the mood of the city: vivid and warm, or pale and cool, and a vignette.
 */
class ColorGradeEffectTest {
  private val vivid = CityMood(CityMood.VIVID, 0f)
  private val pale = CityMood(CityMood.PALE, 0f)

  private fun graded(mood: CityMood): PixelMap {
    val grade = ColorGradeEffect()
    grade.mood = mood
    return stripes(listOf(grade.effect))
  }

  private fun flat(mood: CityMood): PixelMap {
    val grade = ColorGradeEffect()
    grade.mood = mood
    return pictureWith(listOf(grade.effect)) {
      drawRect(PLAIN_GREEN, Offset.Zero, Size(size.width, size.height))
    }
  }

  private fun fromGray(color: Color): Float =
    maxOf(color.red, color.green, color.blue) - minOf(color.red, color.green, color.blue)

  private fun difference(a: Color, b: Color): Float =
    maxOf(abs(a.red - b.red), abs(a.green - b.green), abs(a.blue - b.blue))

  @Test
  fun `strengthens a color of a thriving city in the middle`() {
    assertThat(fromGray(graded(vivid)[MIDDLE, COLOR_ROW]))
      .isGreaterThan(fromGray(graded(CityMood.NEUTRAL)[MIDDLE, COLOR_ROW]))
  }

  @Test
  fun `weakens a color of a city in crisis in the middle`() {
    assertThat(fromGray(graded(pale)[MIDDLE, COLOR_ROW]))
      .isLessThan(fromGray(graded(CityMood.NEUTRAL)[MIDDLE, COLOR_ROW]))
  }

  @Test
  fun `keeps a gray in the middle`() {
    assertThat(
        difference(graded(vivid)[MIDDLE, GRAY_ROW], graded(CityMood.NEUTRAL)[MIDDLE, GRAY_ROW])
      )
      .isLessThanOrEqualTo(ONE_STEP)
  }

  @Test
  fun `warms the middle of a thriving city`() {
    val warm = graded(CityMood(1f, CityMood.WARMTH))[MIDDLE, GRAY_ROW]
    val neutral = graded(CityMood.NEUTRAL)[MIDDLE, GRAY_ROW]

    assertThat(warm.red - warm.blue).isGreaterThan(neutral.red - neutral.blue)
  }

  @Test
  fun `cools the middle of a city in crisis`() {
    val cool = graded(CityMood(1f, -CityMood.WARMTH))[MIDDLE, GRAY_ROW]
    val neutral = graded(CityMood.NEUTRAL)[MIDDLE, GRAY_ROW]

    assertThat(cool.blue - cool.red).isGreaterThan(neutral.blue - neutral.red)
  }

  @Test
  fun `leaves the middle of a neutral city as it is`() {
    assertThat(flat(CityMood.NEUTRAL)[MIDDLE, MIDDLE]).isEqualTo(PLAIN_GREEN)
  }

  @Test
  fun `darkens a corner`() {
    assertThat(flat(CityMood.NEUTRAL)[CORNER, CORNER].green).isLessThan(PLAIN_GREEN.green)
  }

  @Test
  fun `darkens a corner by at most the vignette`() {
    val corner = flat(CityMood.NEUTRAL)[CORNER, CORNER].green

    assertThat(corner).isGreaterThanOrEqualTo(PLAIN_GREEN.green * (1 - VIGNETTE) - ONE_STEP)
  }
}
