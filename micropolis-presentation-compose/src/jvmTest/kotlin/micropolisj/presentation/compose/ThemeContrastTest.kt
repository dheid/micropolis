package micropolisj.presentation.compose

import androidx.compose.material3.ColorScheme
import micropolisj.foundation.setting.InterfaceTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** WCAG 2.2: 4.5 : 1 for text (AA), 7 : 1 in the high-contrast theme (AAA). */
class ThemeContrastTest {
  private fun pairs(scheme: ColorScheme): Map<String, Double> =
    mapOf(
      "background" to contrastRatio(scheme.onBackground, scheme.background),
      "surface" to contrastRatio(scheme.onSurface, scheme.surface),
      "surfaceVariant" to contrastRatio(scheme.onSurfaceVariant, scheme.surfaceVariant),
      "primary" to contrastRatio(scheme.onPrimary, scheme.primary),
      "secondary" to contrastRatio(scheme.onSecondary, scheme.secondary),
      "error" to contrastRatio(scheme.onError, scheme.error),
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

  // the fill of a chosen button and the focus ring against the bar, what is drawn on the fill, and
  // the bar under a chosen button (WCAG 2.2, 1.4.11)
  private fun indicators(scheme: ColorScheme): List<Double> =
    listOf(
      contrastRatio(scheme.primary, scheme.surface),
      contrastRatio(scheme.onPrimary, scheme.primary),
      contrastRatio(scheme.onSurface, scheme.surface),
    )

  @Test
  fun selectionIndicatorsStandOutInEveryTheme() {
    val ratios = InterfaceTheme.entries.flatMap { indicators(micropolisColorScheme(it)) }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3.0) }
  }
}
