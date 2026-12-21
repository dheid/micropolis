package micropolisj.presentation.compose.effect

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import micropolisj.presentation.compose.map.TILT_SHIFT_EFFECT
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val NEAR_TOP = 5
private const val ONE_STEP = 1.5f / 255
private const val SHARP_ROW_FROM_TOP = 30
private const val CLEAR_ROW_FROM_TOP = 15

/** The tilt shift blurs the top and the bottom and strengthens the colors. */
class TiltShiftEffectTest {
  private val plain = stripes(emptyList())
  private val tilted = stripes(listOf(tiltShiftEffect()))

  private fun fromGray(color: Color): Float =
    maxOf(color.red, color.green, color.blue) - minOf(color.red, color.green, color.blue)

  private fun difference(a: Color, b: Color): Float =
    maxOf(abs(a.red - b.red), abs(a.green - b.green), abs(a.blue - b.blue))

  @Test
  fun `keeps the middle sharp with natural colors`() {
    val natural =
      MapPostEffect(
        TILT_SHIFT_EFFECT,
        uniforms = { builder, size ->
          builder.uniform("size", size.width, size.height)
          builder.uniform("band", TILT_BAND)
          builder.uniform("radius", TILT_RADIUS)
          builder.uniform("vivid", 1f)
        },
      )

    assertThat(stripes(listOf(natural)).row(COLOR_ROW)).isEqualTo(plain.row(COLOR_ROW))
  }

  @Test
  fun `blurs near the top`() {
    assertThat(tilted.row(NEAR_TOP)).isNotEqualTo(plain.row(NEAR_TOP))
  }

  @Test
  fun `keeps a row at 15 percent from the top sharp`() {
    assertThat(tilted.row(CLEAR_ROW_FROM_TOP)).isEqualTo(tilted.row(SHARP_ROW_FROM_TOP))
  }

  @Test
  fun `keeps a row at 15 percent from the bottom sharp`() {
    val row = PICTURE_HEIGHT - 1 - CLEAR_ROW_FROM_TOP

    assertThat(tilted.row(row)).isEqualTo(tilted.row(PICTURE_HEIGHT - 1 - SHARP_ROW_FROM_TOP))
  }

  @Test
  fun `blurs near the bottom`() {
    val row = PICTURE_HEIGHT - 1 - NEAR_TOP

    assertThat(tilted.row(row)).isNotEqualTo(plain.row(row))
  }

  @Test
  fun `strengthens a color`() {
    assertThat(fromGray(tilted[50, COLOR_ROW])).isGreaterThan(fromGray(plain[50, COLOR_ROW]))
  }

  @Test
  fun `keeps a gray`() {
    assertThat(difference(tilted[50, GRAY_ROW], plain[50, GRAY_ROW])).isLessThanOrEqualTo(ONE_STEP)
  }
}
