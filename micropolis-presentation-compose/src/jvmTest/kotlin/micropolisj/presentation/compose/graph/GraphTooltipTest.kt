package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class GraphTooltipTest {
  @Test
  fun tellsTheCurveOfAFocusedButton() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        GraphScreen(seededBoard(), InterfaceTheme.LIGHT)
      }
    }

    onNodeWithContentDescription("Crime").requestFocus()

    onNodeWithText("Crime").assertExists()
  }
}
