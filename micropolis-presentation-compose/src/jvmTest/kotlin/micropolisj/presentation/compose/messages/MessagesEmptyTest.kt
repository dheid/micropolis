package micropolisj.presentation.compose.messages

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class MessagesEmptyTest {
  private val log = MessageLog()

  private fun androidx.compose.ui.test.ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MessagesScreen(log)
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

  @Test
  fun isOnlyAsHighAsItsLines() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        Column(Modifier.testTag("panel")) { MessagesScreen(log) }
      }
    }

    assertThat(onNodeWithTag("panel").getUnclippedBoundsInRoot().bottom.value)
      .isLessThan(FEW_LINES.value)
  }

  private companion object {
    val FEW_LINES = 60.dp
    const val HINT = "News about your city will appear here."
  }
}
