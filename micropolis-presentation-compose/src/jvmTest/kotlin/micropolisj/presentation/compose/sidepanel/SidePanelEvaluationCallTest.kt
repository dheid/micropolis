package micropolisj.presentation.compose.sidepanel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import org.junit.jupiter.api.Test

/** A call for the open evaluation, from the demand gauge, scrolls the panel to it. */
@OptIn(ExperimentalTestApi::class)
class SidePanelEvaluationCallTest {
  private val city = City(Random(1))
  private val state = SidePanelState()

  // a panel so short that the evaluation lies below its bottom
  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Box(Modifier.size(340.dp, 400.dp)) {
        SidePanelScreen(
          state,
          MiniMapModel(city.mapSource, FakeViewport()),
          MessageLog(),
          ShownEvaluation(EvaluationModel(city.evaluation) { 0 }, city.cityEvents),
          NotificationBoard(city.mapSource),
        ) {
          InterfaceTheme.LIGHT
        }
      }
    }
  }

  @Test
  fun scrollsToTheOpenEvaluation() = runComposeUiTest {
    show()

    runOnIdle { state.showEvaluation() }

    onNodeWithTag("fold.side.evaluation").assertIsDisplayed()
  }
}
