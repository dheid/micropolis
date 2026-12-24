package micropolisj.presentation.compose.minimap

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.map.MapState
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

private const val LEGEND = "Weak point: one line feeds many zones."
private const val ROAD_LEGEND = "Weak point: one road links many zones."

/** The legend of the cross on the power map. */
@OptIn(ExperimentalTestApi::class)
class MiniMapWeakPointScreenTest {
  private val model = MiniMapModel(poweredMap(), FakeViewport())

  private fun ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { MiniMapScreen(model) }
    }
  }

  @Test
  fun explainsTheCrossInTheModernMode() = runComposeUiTest {
    model.setMode(GameMode.MODERN)
    model.select(MapState.POWER_OVERLAY)

    show()

    onNodeWithText(LEGEND, useUnmergedTree = true).assertExists()
  }

  @Test
  fun explainsNoCrossInTheClassicMode() = runComposeUiTest {
    model.select(MapState.POWER_OVERLAY)

    show()

    onNodeWithText(LEGEND, useUnmergedTree = true).assertDoesNotExist()
  }

  @Test
  fun explainsTheCrossOnTheModernTrafficMap() = runComposeUiTest {
    model.setMode(GameMode.MODERN)
    model.select(MapState.TRAFFIC_OVERLAY)

    show()

    onNodeWithText(ROAD_LEGEND, useUnmergedTree = true).assertExists()
  }

  @Test
  fun explainsNoCrossOnTheClassicTrafficMap() = runComposeUiTest {
    model.select(MapState.TRAFFIC_OVERLAY)

    show()

    onNodeWithText(ROAD_LEGEND, useUnmergedTree = true).assertDoesNotExist()
  }
}
