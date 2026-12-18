package micropolisj.presentation.compose.status

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.guiText
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val LANGUAGES = listOf("en", "bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN")

@OptIn(ExperimentalTestApi::class)
class StatusBarWidthTest {
  private fun fastestButtonWidth(language: String): Float {
    var width = 0f
    runComposeUiTest {
      setContent {
        CompositionLocalProvider(LocalGuiLocale provides Locale.forLanguageTag(language)) {
          MicropolisTheme(InterfaceTheme.LIGHT) {
            Box(Modifier.requiredWidth(STATUS_BAR_WIDTH.dp)) {
              StatusBarContent(
                StatusTexts(
                  "New City",
                  guiText("main.date_label"),
                  "Sep 1900",
                  guiText("main.funds_label"),
                  "$20,000",
                  "",
                  "+$1,000/yr",
                  "",
                  guiText("main.population_label"),
                  "100,000",
                  "",
                  "",
                ),
                List(6) { SpeedChoice("speed $it", it, false) {} },
                ImageBitmap(30, 30),
                onOpenBudget = {},
              )
            }
          }
        }
      }
      width = onNodeWithContentDescription("speed 5").getUnclippedBoundsInRoot().width.value
    }
    return width
  }

  @Test
  fun everyLanguageLeavesRoomForAllSpeeds() {
    assertThat(LANGUAGES.map { fastestButtonWidth(it) }).containsOnly(38f)
  }
}
