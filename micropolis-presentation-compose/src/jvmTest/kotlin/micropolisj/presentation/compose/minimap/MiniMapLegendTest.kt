package micropolisj.presentation.compose.minimap

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.map.MapState
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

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
  fun describesTheColorsOfTheGrowthOverlay() = runComposeUiTest {
    show(MapState.GROWTHRATE_OVERLAY)

    onNodeWithContentDescription(
        "Legend: falling is yellow and orange, rising is dark green and light green."
      )
      .assertExists()
  }
}
