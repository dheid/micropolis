package micropolisj.presentation.compose.minimap

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.map.MapState
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

private const val LEGEND = "Districts separated by water and rails, with dark borders."

/** The legend of the map of the districts and where the map is offered. */
@OptIn(ExperimentalTestApi::class)
class MiniMapDistrictScreenTest {
  private val model = MiniMapModel(dividedMap(), FakeViewport())

  private fun ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { MiniMapScreen(model) }
    }
  }

  @Test
  fun saysWhatTheDistrictsAre() = runComposeUiTest {
    model.setMode(GameMode.MODERN)
    model.select(MapState.DISTRICT_OVERLAY)

    show()

    onNodeWithText(LEGEND, useUnmergedTree = true).assertExists()
  }

  @Test
  fun offersTheMapInTheModernMode() = runComposeUiTest {
    model.setMode(GameMode.MODERN)
    model.select(MapState.POPDEN_OVERLAY)
    show()

    onNodeWithTag("minimap.choice").performClick()

    onNodeWithText("Districts").assertExists()
  }
}
