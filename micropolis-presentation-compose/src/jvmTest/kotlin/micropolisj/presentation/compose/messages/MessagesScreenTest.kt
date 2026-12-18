package micropolisj.presentation.compose.messages

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.notification.MessageLog
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class MessagesScreenTest {
  @Test
  fun showsAddedMessage() = runComposeUiTest {
    val log = MessageLog()
    log.append("Area must be bulldozed first.")
    setContent { MessagesScreen(log) { InterfaceTheme.LIGHT } }
    onNodeWithText("Area must be bulldozed first.").assertIsDisplayed()
  }

  @Test
  fun showsCountOfRepeatedMessage() = runComposeUiTest {
    val log = MessageLog()
    log.append("Area must be bulldozed first.")
    log.append("Area must be bulldozed first.")
    setContent { MessagesScreen(log) { InterfaceTheme.LIGHT } }
    onNodeWithText("Area must be bulldozed first. (x2)").assertIsDisplayed()
  }

  @Test
  fun showsMessageAddedAfterTheFirstComposition() = runComposeUiTest {
    val log = MessageLog()
    setContent { MessagesScreen(log) { InterfaceTheme.LIGHT } }
    log.append("Power lines are needed.")
    waitForIdle()
    onNodeWithText("Power lines are needed.").assertIsDisplayed()
  }
}
