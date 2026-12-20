package micropolisj.presentation.compose.tools

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.tool.ToolPaletteModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.map.testSet
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val TEST_ICON = Color(0xFF00FF00)

/** The palette takes its icons from the graphics set, else the classic ones. */
@OptIn(ExperimentalTestApi::class)
class ToolIconGraphicsSetTest {
  private val model = ToolPaletteModel {}
  private var set by mutableStateOf(GraphicsSet.classic())

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      ToolPaletteScreen(model, set)
    }
  }

  private fun ComposeUiTest.colorsOf(tool: String): List<Color> =
    onNodeWithContentDescription(tool).captureToImage().toPixelMap().let { pixels ->
      pixels.buffer.map { Color(it) }
    }

  @Test
  fun showsTheIconOfTheSetOnceItIsChosen() = runComposeUiTest {
    show()

    set = testSet
    waitForIdle()

    assertThat(colorsOf("Roads")).contains(TEST_ICON)
  }

  @Test
  fun showsTheClassicIconForAToolTheSetLacks() = runComposeUiTest {
    show()
    val classic = colorsOf("Bulldozer")

    set = testSet
    waitForIdle()

    assertThat(colorsOf("Bulldozer")).isEqualTo(classic)
  }
}
