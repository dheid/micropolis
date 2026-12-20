package micropolisj.presentation.compose.effect

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val HALF = PICTURE_WIDTH / 2
private const val RADIUS = 20f

/** The border of the black and the white half, where the ring crosses it. */
private const val ON_RING = HALF + RADIUS.toInt()

/** The shock wave bends the picture along a ring and leaves the rest. */
class ShockWaveEffectTest {
  private fun halves(effects: List<MapPostEffect>): PixelMap =
    pictureWith(effects) {
      drawRect(Color.Black, size = Size(ON_RING.toFloat(), size.height))
      drawRect(
        Color.White,
        Offset(ON_RING.toFloat(), 0f),
        Size(size.width - ON_RING, size.height),
      )
    }

  private val wave =
    ShockWaveEffect().also {
      it.shape = WaveShape(Offset(HALF.toFloat(), HALF.toFloat()), RADIUS, 10f, 6f, 1f)
    }
  private val plain = halves(emptyList())
  private val bent = halves(listOf(wave.effect))

  @Test
  fun `takes red and blue of a pixel on the ring from different places`() {
    val row = bent.row(HALF)

    assertThat(row).anyMatch { it.red != it.blue }
  }

  @Test
  fun `leaves the center`() {
    assertThat(bent[HALF, HALF]).isEqualTo(plain[HALF, HALF])
  }

  @Test
  fun `leaves a pixel far outside the ring`() {
    assertThat(bent[HALF, 2]).isEqualTo(plain[HALF, 2])
  }

  @Test
  fun `keeps the picture without a shape`() {
    wave.shape = null

    assertThat(halves(listOf(wave.effect)).row(HALF)).isEqualTo(plain.row(HALF))
  }
}
