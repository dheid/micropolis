package micropolisj.presentation.compose.messages

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.map.CityLocation
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.PlacedMessage
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class MessagesPlaceTest {
  private val log = MessageLog()
  private val shown = mutableListOf<PlacedMessage>()

  private fun ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MessagesScreen(log) { shown.add(it) }
      }
    }
  }

  @Test
  fun leadsToThePlaceOfAMessageOnAClick() = runComposeUiTest {
    log.appendCityMessage(MicropolisMessage.FIRE_REPORT, CityLocation(3, 4))
    show()

    onNodeWithContentDescription("Show on Map", useUnmergedTree = true).performClick()

    assertThat(shown)
      .containsExactly(PlacedMessage(MicropolisMessage.FIRE_REPORT, CityLocation(3, 4)))
  }

  @Test
  fun aMessageWithoutAPlaceIsNotClickable() = runComposeUiTest {
    log.append("Roads are needed.")
    show()

    onNodeWithText("Roads are needed.").assertHasNoClickAction()
  }

  @Test
  fun namesTheKindOfAMessage() = runComposeUiTest {
    log.appendCityMessage(MicropolisMessage.TORNADO_REPORT, null)
    show()

    onNodeWithContentDescription("Disaster").assertExists()
  }
}
