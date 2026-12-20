@file:OptIn(ExperimentalTestApi::class)

package micropolisj.presentation.compose.minimap

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/** The legend names the marks while they are shown. */
class VehicleLegendTest {
  private val model = MiniMapModel(goldenMap(), FakeViewport())

  private fun check(shown: Boolean) = runComposeUiTest {
    model.showVehicles(shown)

    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { MiniMapScreen(model) }
    }

    val node = onNodeWithText("Helicopter")
    if (shown) node.assertExists() else node.assertDoesNotExist()
  }

  @Test fun namesTheMarksWhenTheyAreShown() = check(true)

  @Test fun showsNoLegendWithoutMarks() = check(false)
}
