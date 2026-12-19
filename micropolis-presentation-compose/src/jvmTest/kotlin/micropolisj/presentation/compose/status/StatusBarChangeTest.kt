package micropolisj.presentation.compose.status

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Optional
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.status.StatusBarModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class StatusBarChangeTest {
  @Test
  fun showsAChangedValueWithinOneFrame() = runComposeUiTest {
    val model = StatusBarModel()
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MicropolisTheme(InterfaceTheme.LIGHT) { StatusBarScreen(model, {}, {}) }
      }
    }

    model.showName(Optional.of("Bruce"))
    mainClock.advanceTimeByFrame()

    onNodeWithText("Bruce").assertExists()
  }
}
