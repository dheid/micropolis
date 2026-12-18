package micropolisj.presentation.compose.tools

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.tool.ToolPaletteModel
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ToolPaletteScreenTest {
  private val chosen = mutableListOf<MicropolisTool?>()
  private val model = ToolPaletteModel { chosen.add(it) }

  @Test
  fun aClickChoosesTheToolInTheModel() = runComposeUiTest {
    setContent { ToolPaletteScreen(model) }

    onNodeWithContentDescription("Bulldozer").performClick()

    assertThat(chosen).containsExactly(MicropolisTool.BULLDOZER)
  }

  @Test
  fun marksTheToolThatTheModelHolds() = runComposeUiTest {
    setContent { ToolPaletteScreen(model) }
    model.select(MicropolisTool.ROADS)
    waitForIdle()

    onNodeWithContentDescription("Roads").assertIsSelected()
  }
}
