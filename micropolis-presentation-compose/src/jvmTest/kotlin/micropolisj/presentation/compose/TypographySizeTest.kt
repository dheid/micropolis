package micropolisj.presentation.compose

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import micropolisj.foundation.setting.InterfaceTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * The body of text is at least 18 px high at 1080p without a change of the interface size: a font
 * of 16 sp spans about 18.5 px from ascender to descender in the system fonts.
 */
@OptIn(ExperimentalTestApi::class)
class TypographySizeTest {
  private fun stylesOf(typography: Typography): Map<String, TextStyle> =
    with(typography) {
      mapOf(
        "displayLarge" to displayLarge,
        "displayMedium" to displayMedium,
        "displaySmall" to displaySmall,
        "headlineLarge" to headlineLarge,
        "headlineMedium" to headlineMedium,
        "headlineSmall" to headlineSmall,
        "titleLarge" to titleLarge,
        "titleMedium" to titleMedium,
        "titleSmall" to titleSmall,
        "bodyLarge" to bodyLarge,
        "bodyMedium" to bodyMedium,
        "bodySmall" to bodySmall,
        "labelLarge" to labelLarge,
        "labelMedium" to labelMedium,
        "labelSmall" to labelSmall,
      )
    }

  @Test
  fun everyTextStyleOfTheThemeIsAtLeast16Sp() = runComposeUiTest {
    var styles = emptyMap<String, TextStyle>()
    setContent {
      MicropolisTheme(InterfaceTheme.LIGHT) { styles = stylesOf(MaterialTheme.typography) }
    }
    waitForIdle()

    assertThat(styles.filterValues { it.fontSize.value < 16 }.keys).isEmpty()
  }
}
