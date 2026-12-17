package micropolisj.presentation.compose

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import micropolisj.foundation.setting.InterfaceTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** WCAG 2.2: 4.5 : 1 for text (AA), 7 : 1 in the high-contrast theme (AAA). */
class ThemeContrastTest {
  private fun ratio(first: Color, second: Color): Double {
    val a = first.luminance().toDouble()
    val b = second.luminance().toDouble()
    return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
  }

  private fun pairs(scheme: ColorScheme): Map<String, Double> =
    mapOf(
      "background" to ratio(scheme.onBackground, scheme.background),
      "surface" to ratio(scheme.onSurface, scheme.surface),
      "surfaceVariant" to ratio(scheme.onSurfaceVariant, scheme.surfaceVariant),
      "primary" to ratio(scheme.onPrimary, scheme.primary),
      "secondary" to ratio(scheme.onSecondary, scheme.secondary),
      "error" to ratio(scheme.onError, scheme.error),
    )

  private fun lowest(theme: InterfaceTheme): Double =
    pairs(micropolisColorScheme(theme)).values.min()

  @Test
  fun lightPairsMeetAA() {
    assertThat(lowest(InterfaceTheme.LIGHT)).isGreaterThanOrEqualTo(4.5)
  }

  @Test
  fun darkPairsMeetAA() {
    assertThat(lowest(InterfaceTheme.DARK)).isGreaterThanOrEqualTo(4.5)
  }

  @Test
  fun highContrastPairsMeetAAA() {
    assertThat(lowest(InterfaceTheme.HIGH_CONTRAST)).isGreaterThanOrEqualTo(7.0)
  }
}
