package micropolisj.presentation.compose.messages

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class MessagesEmptyTest {
  private val log = MessageLog()

  private fun androidx.compose.ui.test.ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MessagesScreen(log) { InterfaceTheme.LIGHT }
      }
    }
  }

  @Test
  fun saysWhatWillAppear() = runComposeUiTest {
    show()

    onNodeWithText(HINT).assertIsDisplayed()
  }

  @Test
  fun dropsTheHintWithTheFirstMessage() = runComposeUiTest {
    show()

    log.append("Power lines are needed.")
    waitForIdle()

    onNodeWithText(HINT).assertDoesNotExist()
  }

  private companion object {
    const val HINT = "News about your city will appear here."
  }
}
