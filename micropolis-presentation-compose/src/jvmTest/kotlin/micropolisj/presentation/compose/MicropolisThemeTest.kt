package micropolisj.presentation.compose

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class MicropolisThemeTest {
  private fun primaryOf(theme: InterfaceTheme): Color {
    val rgb = InterfaceColors.forTheme(theme).getValue("Button.default.background")
    return Color(0xFF000000.toInt() or rgb)
  }

  private fun shownPrimary(theme: InterfaceTheme): Color {
    var shown = Color.Unspecified
    runComposeUiTest {
      setContent {
        MicropolisTheme(theme) {
          shown = MaterialTheme.colorScheme.primary
          Text("Micropolis")
        }
      }
      waitForIdle()
    }
    return shown
  }

  @Test
  fun lightThemeUsesTheDefaultButtonColorAsPrimary() {
    assertThat(shownPrimary(InterfaceTheme.LIGHT)).isEqualTo(primaryOf(InterfaceTheme.LIGHT))
  }

  @Test
  fun darkThemeUsesTheDefaultButtonColorAsPrimary() {
    assertThat(shownPrimary(InterfaceTheme.DARK)).isEqualTo(primaryOf(InterfaceTheme.DARK))
  }

  @Test
  fun highContrastThemeUsesTheDefaultButtonColorAsPrimary() {
    assertThat(shownPrimary(InterfaceTheme.HIGH_CONTRAST))
      .isEqualTo(primaryOf(InterfaceTheme.HIGH_CONTRAST))
  }

  @Test
  fun textTakesTheSchemesTextColorOnTheSurface() = runComposeUiTest {
    var shown = Color.Unspecified
    setContent {
      MicropolisTheme(InterfaceTheme.DARK) {
        shown = LocalContentColor.current
        Text("Micropolis")
      }
    }
    waitForIdle()
    assertThat(shown).isEqualTo(micropolisColorScheme(InterfaceTheme.DARK).onSurface)
  }

  @Test
  fun followsAChangeOfTheTheme() = runComposeUiTest {
    val theme = mutableStateOf(InterfaceTheme.LIGHT)
    var shown = Color.Unspecified
    setContent { MicropolisTheme(theme.value) { shown = MaterialTheme.colorScheme.primary } }
    theme.value = InterfaceTheme.DARK
    waitForIdle()
    assertThat(shown).isEqualTo(primaryOf(InterfaceTheme.DARK))
  }
}
