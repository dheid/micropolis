package micropolisj.presentation.compose.status

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.status.StatusBarModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.junit.jupiter.api.Test

/** The note that tells the player why the picture moves less smoothly. */
@OptIn(ExperimentalTestApi::class)
class StatusBarBatterySaverTest {
  private val model = StatusBarModel()

  private fun ComposeUiTest.showBar() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MicropolisTheme(InterfaceTheme.LIGHT) { StatusBarScreen(model, {}, {}) }
    }
  }

  @Test
  fun showsTheNoteWhileTheGameSavesBattery() = runComposeUiTest {
    showBar()

    model.showBatterySaving(true)
    mainClock.advanceTimeByFrame()

    onNodeWithText("Battery Saver").assertExists()
  }

  @Test
  fun showsNoNoteOtherwise() = runComposeUiTest {
    showBar()

    onNodeWithText("Battery Saver").assertDoesNotExist()
  }

  @Test
  fun takesTheNoteAwayWhenSavingEnds() = runComposeUiTest {
    showBar()

    model.showBatterySaving(true)
    mainClock.advanceTimeByFrame()
    model.showBatterySaving(false)
    mainClock.advanceTimeByFrame()

    onNodeWithText("Battery Saver").assertDoesNotExist()
  }
}
