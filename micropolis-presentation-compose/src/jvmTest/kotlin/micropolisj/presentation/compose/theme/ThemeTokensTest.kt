package micropolisj.presentation.compose.theme

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The tokens reach a composable inside the theme, and have their default outside of it. */
@OptIn(ExperimentalTestApi::class)
class ThemeTokensTest {
  @Test
  fun spacingWithoutThemeIsTheDefault() = runComposeUiTest {
    var shown: Spacing? = null
    setContent { shown = MicropolisTheme.spacing }
    waitForIdle()

    assertThat(shown).isSameAs(DEFAULT_SPACING)
  }

  @Test
  fun sizesWithoutThemeAreTheDefault() = runComposeUiTest {
    var shown: Sizes? = null
    setContent { shown = MicropolisTheme.sizes }
    waitForIdle()

    assertThat(shown).isSameAs(DEFAULT_SIZES)
  }

  @Test
  fun shapesWithoutThemeAreTheDefault() = runComposeUiTest {
    var shown: ShapeRoles? = null
    setContent { shown = MicropolisTheme.shapes }
    waitForIdle()

    assertThat(shown).isSameAs(DEFAULT_SHAPES)
  }

  @Test
  fun theThemeProvidesTheSpacing() = runComposeUiTest {
    val wide = Spacing(8.dp, 16.dp, 32.dp, 48.dp, 64.dp)
    var shown: Spacing? = null
    setContent {
      CompositionLocalProvider(LocalSpacing provides wide) {
        micropolisj.presentation.compose.MicropolisTheme(InterfaceTheme.LIGHT) {
          shown = MicropolisTheme.spacing
        }
      }
    }
    waitForIdle()

    assertThat(shown).isSameAs(DEFAULT_SPACING)
  }
}
