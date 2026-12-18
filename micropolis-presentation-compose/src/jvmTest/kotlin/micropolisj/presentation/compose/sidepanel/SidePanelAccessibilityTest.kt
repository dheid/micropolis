package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.presentation.compose.setContentInSidePanelSize
import micropolisj.presentation.compose.showsFocusRing
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class SidePanelAccessibilityTest {
  private val city = City(Random(1))

  private fun ComposeUiTest.show() = setContentInSidePanelSize {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      SidePanelScreen(
        SidePanelState(),
        MiniMapModel(city.mapSource, FakeViewport()),
        MessageLog(),
        null,
        NotificationBoard(city.mapSource),
      ) {
        InterfaceTheme.LIGHT
      }
    }
  }

  @Test
  fun namesTheDividerByWhatItResizes() = runComposeUiTest {
    show()

    onNodeWithTag("divider.side").assertContentDescriptionEquals("Height of the Messages")
  }

  @Test
  fun theDividerIsATargetOfTheMinimumSize() = runComposeUiTest {
    show()

    onNodeWithTag("divider.side").assertHeightIsAtLeast(24.dp)
  }

  @Test
  fun ringsAFocusedFoldBar() = runComposeUiTest {
    show()

    assertThat(onNodeWithTag("fold.side.evaluation").showsFocusRing()).isTrue()
  }
}
