package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.statistics.ChronicleEvent
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.presentation.compose.setContentInSidePanelSize
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class SidePanelChronicleTest {
  private val city = City(Random(1))
  private val shown =
    ShownCity(
      EvaluationModel(city.evaluation) { city.settings.options.gameLevel() },
      city.cityEvents,
      city.history.chronicle,
    )

  private fun ComposeUiTest.show() {
    city.history.chronicle.enter(ChronicleEvent.TOWN, 0)
    setContentInSidePanelSize {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        SidePanelScreen(
          SidePanelState(),
          MiniMapModel(city.mapSource, FakeViewport()),
          MessageLog(),
          shown,
          NotificationBoard(city.mapSource),
        ) {
          InterfaceTheme.LIGHT
        }
      }
    }
  }

  @Test
  fun showsTheNumberOfEntriesInTheHeader() = runComposeUiTest {
    show()

    onNodeWithText("1 entry").assertExists()
  }

  @Test
  fun foldsTheChronicleAway() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.chronicle").performScrollTo().performClick()

    onNodeWithTag("chronicle").assertDoesNotExist()
  }
}
