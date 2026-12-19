package micropolisj.presentation.compose.minimap

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.map.MapState
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/** The legend names the ends of the levels of a map and shows their colors between them. */
@OptIn(ExperimentalTestApi::class)
class MiniMapLegendTest {
  private val model = MiniMapModel(goldenMap(Listeners()), FakeViewport())

  private fun ComposeUiTest.show(state: MapState) {
    model.select(state)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { MiniMapScreen(model) }
    }
  }

  @Test
  fun describesTheColorsOfALevelOverlay() = runComposeUiTest {
    show(MapState.CRIME_OVERLAY)

    onNodeWithContentDescription("Legend: low to high is grey, yellow, orange, red.").assertExists()
  }

  @Test
  fun namesTheEndsOfTheTraffic() = runComposeUiTest {
    show(MapState.TRAFFIC_OVERLAY)

    onNodeWithText("Heavy", useUnmergedTree = true).assertExists()
  }

  @Test
  fun showsNoLegendForTheZones() = runComposeUiTest {
    show(MapState.RESIDENTIAL)

    onNodeWithTag("minimap.legend").assertDoesNotExist()
  }

  @Test
  fun describesTheColorsOfTheGrowthOverlay() = runComposeUiTest {
    show(MapState.GROWTHRATE_OVERLAY)

    onNodeWithContentDescription(
        "Legend: falling is yellow and orange, rising is dark green and light green."
      )
      .assertExists()
  }
}
