package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.presentation.compose.setContentInSidePanelSize

// the edges of two cards and the room between them, but no messages
private val FOLDED_GAP = 32.dp

@OptIn(ExperimentalTestApi::class)
class SidePanelMessagesFoldTest {
  private val city = City(Random(1))
  private val board = NotificationBoard(city.mapSource, { false }) { GameMode.CLASSIC }
  private val messages = MessageLog().apply { append("Power lines are needed.") }

  private fun ComposeUiTest.show() = setContentInSidePanelSize {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      SidePanelScreen(
        SidePanelState(),
        MiniMapModel(city.mapSource, FakeViewport()),
        messages,
        ShownCity(
          EvaluationModel(city.evaluation) { city.settings.options.gameLevel() },
          city.cityEvents,
        ),
        PlaceShower(MiniMapModel(city.mapSource, FakeViewport())),
      )
    }
  }
}
