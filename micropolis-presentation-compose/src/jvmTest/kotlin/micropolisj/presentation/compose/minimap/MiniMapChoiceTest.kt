package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.map.MapState
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The zones or the overlays are chosen with a segmented control, the map with a menu chip. */
@OptIn(ExperimentalTestApi::class)
class MiniMapChoiceTest {
  private val model = MiniMapModel(goldenMap(Listeners()), FakeViewport())

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Column {
        MiniMapGroups(model)
        MiniMapScreen(model)
      }
    }
  }

  @Test
  fun marksTheGroupShownAsSelected() = runComposeUiTest {
    show()

    onNodeWithText("Zones").assertIsSelected()
  }

  @Test
  fun switchesToTheFirstOverlayWithTheSegment() = runComposeUiTest {
    show()

    onNodeWithText("Overlays").performClick()

    assertThat(model.state).isEqualTo(MapState.POPDEN_OVERLAY)
  }

  @Test
  fun choosesAnOverlayFromTheChip() = runComposeUiTest {
    show()
    onNodeWithText("Overlays").performClick()

    onNodeWithTag("minimap.choice").performClick()
    onNodeWithText("Pollution").performClick()

    assertThat(model.state).isEqualTo(MapState.POLLUTE_OVERLAY)
  }
}
