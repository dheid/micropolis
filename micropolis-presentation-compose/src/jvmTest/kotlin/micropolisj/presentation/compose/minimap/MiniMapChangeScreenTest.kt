package micropolisj.presentation.compose.minimap

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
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

private const val UNKNOWN = "Known after the first year."
private const val LEGEND =
  "Legend: blue rose since the start of the year, orange with diagonal lines fell. " +
    "A stronger color is a larger change."

/** The legend of the map of change and where the map is offered. */
@OptIn(ExperimentalTestApi::class)
class MiniMapChangeScreenTest {
  private val year = ChangingYear()
  private val model = MiniMapModel(year.city, FakeViewport())

  private fun ComposeUiTest.show(mode: GameMode) {
    year.follow(model.yearStart)
    model.setMode(mode)
    model.select(MapState.LANDVALUE_OVERLAY)
    model.select(MapState.LANDVALUE_CHANGE_OVERLAY)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { MiniMapScreen(model) }
    }
  }

  @Test
  fun saysThatTheChangeIsKnownAfterTheFirstYear() = runComposeUiTest {
    show(GameMode.MODERN)

    onNodeWithText(UNKNOWN, useUnmergedTree = true).assertExists()
  }

  @Test
  fun describesTheColorsOnceTheYearTurned() = runComposeUiTest {
    show(GameMode.MODERN)

    runOnUiThread { year.turn() }

    onNodeWithContentDescription(LEGEND).assertExists()
  }

  @Test
  fun offersTheMapOfChangeInTheModernMode() = runComposeUiTest {
    model.setMode(GameMode.MODERN)
    model.select(MapState.POPDEN_OVERLAY)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { MiniMapScreen(model) }
    }

    onNodeWithTag("minimap.choice").performClick()

    onNodeWithText("Land Value Change").assertExists()
  }

  @Test
  fun doesNotOfferTheMapOfChangeInTheClassicMode() = runComposeUiTest {
    model.select(MapState.POPDEN_OVERLAY)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { MiniMapScreen(model) }
    }

    onNodeWithTag("minimap.choice").performClick()

    onNodeWithText("Land Value Change").assertDoesNotExist()
  }
}
