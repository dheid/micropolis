package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.photo.PhotoMode
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Photo mode hides every part of the window but the map, and brings them back. */
@OptIn(ExperimentalTestApi::class)
class PhotoSwitchTest {
  private val mode = PhotoMode()
  private val shown = mutableListOf<Boolean>()

  private fun ComposeUiTest.show() = setContent {
    Box(Modifier.requiredSize(400.dp, 300.dp)) {
      PhotoSwitch(
        mode,
        PhotoSlots(
          map = { Box(Modifier.fillMaxSize().testTag("photo-map")) },
          bar = { Box(Modifier.fillMaxWidth().height(40.dp).testTag("photo-bar")) },
        ),
        onShown = { shown.add(it) },
      ) {
        Column {
          Box(Modifier.fillMaxSize().testTag("window"))
        }
      }
    }
  }

  @Test
  fun `shows the window while photo mode is off`() = runComposeUiTest {
    show()

    onNodeWithTag("window").assertExists()
  }

  @Test
  fun `hides the window in photo mode`() = runComposeUiTest {
    show()

    mode.enter()
    waitForIdle()

    onNodeWithTag("window").assertDoesNotExist()
  }

  @Test
  fun `shows the map in photo mode`() = runComposeUiTest {
    show()

    mode.enter()
    waitForIdle()

    onNodeWithTag("photo-map").assertExists()
  }

  @Test
  fun `puts the bar below the map`() = runComposeUiTest {
    show()
    mode.enter()
    waitForIdle()

    val map = onNodeWithTag("photo-map").getUnclippedBoundsInRoot()
    val bar = onNodeWithTag("photo-bar").getUnclippedBoundsInRoot()

    assertThat(map.bottom <= bar.top).isTrue()
  }

  @Test
  fun `brings the window back when photo mode ends`() = runComposeUiTest {
    show()
    mode.enter()
    waitForIdle()

    mode.leave()
    waitForIdle()

    onNodeWithTag("window").assertExists()
  }

  @Test
  fun `tells whether the map is framed`() = runComposeUiTest {
    show()

    mode.enter()
    waitForIdle()

    assertThat(shown).containsExactly(false, true)
  }
}
