package micropolisj.presentation.compose.messages

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.testing.OtherThread
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class MessagesScreenTest {
  private fun draw(log: MessageLog): ByteArray {
    val scene =
      ImageComposeScene(width = 300, height = 100) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          MessagesScreen(log) { InterfaceTheme.LIGHT }
        }
      }
    return try {
      checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)) { "Skia wrote no PNG" }
        .bytes
    } finally {
      scene.close()
    }
  }

  @Test
  fun drawsTheSameOnAnotherThread() {
    val log = MessageLog()
    log.append("Area must be bulldozed first.")
    val here = draw(log)

    assertThat(OtherThread.call { draw(log) }).isEqualTo(here)
  }

  @Test
  fun showsAddedMessage() = runComposeUiTest {
    val log = MessageLog()
    log.append("Area must be bulldozed first.")
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MessagesScreen(log) { InterfaceTheme.LIGHT }
      }
    }
    onNodeWithText("Area must be bulldozed first.").assertIsDisplayed()
  }

  @Test
  fun showsCountOfRepeatedMessage() = runComposeUiTest {
    val log = MessageLog()
    log.append("Area must be bulldozed first.")
    log.append("Area must be bulldozed first.")
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MessagesScreen(log) { InterfaceTheme.LIGHT }
      }
    }
    onNodeWithText("Area must be bulldozed first. (x2)").assertIsDisplayed()
  }

  @Test
  fun showsMessageAddedAfterTheFirstComposition() = runComposeUiTest {
    val log = MessageLog()
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MessagesScreen(log) { InterfaceTheme.LIGHT }
      }
    }
    log.append("Power lines are needed.")
    waitForIdle()
    onNodeWithText("Power lines are needed.").assertIsDisplayed()
  }

  @Test
  fun scrollsToTheNewestMessage() = runComposeUiTest {
    val log = MessageLog()
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MessagesScreen(log) { InterfaceTheme.LIGHT }
      }
    }
    repeat(MANY_MESSAGES) { log.append("Message $it") }
    waitForIdle()
    onNodeWithText("Message ${MANY_MESSAGES - 1}").assertIsDisplayed()
  }

  private companion object {
    const val MANY_MESSAGES = 60
  }
}
