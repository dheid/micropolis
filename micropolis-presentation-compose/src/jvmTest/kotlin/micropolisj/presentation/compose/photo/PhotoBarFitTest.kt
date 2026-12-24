package micropolisj.presentation.compose.photo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.ResourceBundle
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.photo.PhotoMode
import micropolisj.presentation.client.setting.ScreenArea
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.window.windowLayout
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val LANGUAGES = listOf("en", "bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN")

/** The bar with all its choices stays inside the smallest window with text twice as large. */
@OptIn(ExperimentalTestApi::class)
class PhotoBarFitTest {
  private val width =
    windowLayout(menuBar = true).minimum(1f, ScreenArea(0, 0, 10_000, 10_000)).width()

  private fun isInside(language: String): Boolean {
    val locale = Locale.forLanguageTag(language)
    val label =
      ResourceBundle.getBundle("strings.GuiStrings", locale).getString("photo.caption_choice")
    var inside = false
    runComposeUiTest {
      setContent {
        CompositionLocalProvider(
          LocalGuiLocale provides locale,
          LocalDensity provides Density(1f, fontScale = 2f),
        ) {
          MicropolisTheme(InterfaceTheme.LIGHT) {
            Box(Modifier.requiredWidth(width.dp)) { PhotoBar(PhotoMode().also { it.enter() }) {} }
          }
        }
      }
      val bounds = onNodeWithText(label).getBoundsInRoot()
      inside = bounds.right - bounds.left <= width.dp && bounds.right <= width.dp
    }
    return inside
  }

  @Test
  fun `keeps the caption choice inside the smallest window in every language`() {
    assertThat(LANGUAGES.filterNot(::isInside)).isEmpty()
  }
}
