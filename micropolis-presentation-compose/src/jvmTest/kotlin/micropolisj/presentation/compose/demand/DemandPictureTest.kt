package micropolisj.presentation.compose.demand

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.Bitmap
import org.junit.jupiter.api.Test

private const val WIDTH = 60
private const val HEIGHT = 60

// the middle of each bar from the left, in dp at a density of 1
private const val RESIDENTIAL_X = 5
private const val COMMERCIAL_X = 21
private const val INDUSTRIAL_X = 37
private const val TOP_Y = 2
private const val BOTTOM_Y = 22

/** A bar grows up for demand and down for surplus, drawn on the chrome instead of a white box. */
class DemandPictureTest {
  private val theme = InterfaceTheme.DARK
  private val colors = DemandColors.forTheme(theme)

  /** The color at [x], [y] of the picture of a full demand, a full surplus and a balance. */
  private fun pixel(x: Int, y: Int): Int {
    val scene =
      ImageComposeScene(WIDTH, HEIGHT, Density(1f)) {
        MicropolisTheme(theme) { DemandPicture(listOf(16, -16, 0), colors) }
      }
    try {
      scene.render()
      return Bitmap.makeFromImage(scene.render()).getColor(x, y)
    } finally {
      scene.close()
    }
  }

  @Test
  fun drawsDemandUpFromTheMiddle() {
    assertThat(pixel(RESIDENTIAL_X, TOP_Y)).isEqualTo(colors.residential.toArgb())
  }

  @Test
  fun drawsSurplusDownFromTheMiddle() {
    assertThat(pixel(COMMERCIAL_X, BOTTOM_Y)).isEqualTo(colors.commercial.toArgb())
  }

  @Test
  fun drawsTheChromeAroundTheBars() {
    assertThat(pixel(INDUSTRIAL_X, TOP_Y))
      .isEqualTo(micropolisColorScheme(theme).surfaceContainer.toArgb())
  }
}
