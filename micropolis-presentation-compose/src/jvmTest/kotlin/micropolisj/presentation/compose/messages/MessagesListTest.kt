package micropolisj.presentation.compose.messages

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.text.GameFormats
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val MANY_MESSAGES = 40
// the city time of the third month, in weeks of four to the month
private const val MARCH = 8

/** The messages are a list of their own: newest first, dated, and no higher than its limit. */
@OptIn(ExperimentalTestApi::class)
class MessagesListTest {
  private val log = MessageLog().apply { startCity { MARCH } }

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Column(Modifier.testTag("panel")) { MessagesScreen(log) }
    }
  }

  @Test
  fun showsTheNewestMessageFirst() = runComposeUiTest {
    log.append("Older")
    log.append("Newer")
    show()

    assertThat(onNodeWithText("Newer").getUnclippedBoundsInRoot().top)
      .isLessThan(onNodeWithText("Older").getUnclippedBoundsInRoot().top)
  }

  @Test
  fun showsTheDateOfTheCityBesideAMessage() = runComposeUiTest {
    log.append("Power lines are needed.")
    show()

    onNodeWithText(GameFormats.date(MARCH)).assertExists()
  }

  @Test
  fun staysWithinItsHeightAndScrolls() = runComposeUiTest {
    repeat(MANY_MESSAGES) { log.append("Message $it") }
    show()

    assertThat(onNodeWithTag("panel").getUnclippedBoundsInRoot().bottom.value)
      .isLessThanOrEqualTo(MESSAGES_MAX_HEIGHT.value)
  }
}
