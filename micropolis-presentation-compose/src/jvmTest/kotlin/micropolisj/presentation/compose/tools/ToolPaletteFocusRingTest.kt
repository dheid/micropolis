package micropolisj.presentation.compose.tools

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.tool.ToolPaletteModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.focus.LocalShowsFocusRing
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val PALETTE = "palette"
private const val POLICE = "Police"
private val SCHEME = micropolisColorScheme(InterfaceTheme.LIGHT)

/**
 * The focus ring of a tool button lies outside its picture with a gap of the ground between them,
 * so that no frame of a picture hides it; the police station has a frame close to the accent.
 */
@OptIn(ExperimentalTestApi::class)
class ToolPaletteFocusRingTest {
  private val model = ToolPaletteModel {}

  private fun ComposeUiTest.show(height: Int = 700) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        CompositionLocalProvider(LocalShowsFocusRing provides true) {
          Box(Modifier.requiredSize(156.dp, height.dp).testTag(PALETTE)) {
            ToolPaletteScreen(model, GraphicsSet.modern())
          }
        }
      }
    }
  }

  private fun ComposeUiTest.focus(tool: String) {
    onNodeWithContentDescription(tool).performSemanticsAction(SemanticsActions.RequestFocus)
    waitForIdle()
  }

  private fun ComposeUiTest.bounds(tool: String): Rect =
    onNodeWithContentDescription(tool).fetchSemanticsNode().boundsInRoot

  /** The colors left of the picture of [tool], from the one beside it outwards. */
  private fun ComposeUiTest.besides(tool: String): List<Color> {
    val palette = onNodeWithTag(PALETTE)
    val origin = palette.fetchSemanticsNode().boundsInRoot
    val pixels = palette.captureToImage().toPixelMap()
    val button = bounds(tool)
    val left = (button.left - origin.left).toInt()
    val middle = (button.center.y - origin.top).toInt()
    return (1..4).map { pixels[left - it, middle] }
  }

  @Test
  fun ringsTheFocusedToolOutsideItsPictureWithAGapOfTheGround() = runComposeUiTest {
    show()

    focus(POLICE)

    assertThat(besides(POLICE))
      .containsExactly(SCHEME.surface, SCHEME.surface, SCHEME.primary, SCHEME.primary)
  }

  @Test
  fun tellsTheFocusedAndChosenToolApartByAThinLineBesideItsPicture() = runComposeUiTest {
    model.select(MicropolisTool.POLICE)
    show()

    focus(POLICE)

    assertThat(besides(POLICE))
      .containsExactly(SCHEME.primary, SCHEME.surface, SCHEME.primary, SCHEME.primary)
  }

  @Test
  fun ringsTheChosenToolAgainstItsPicture() = runComposeUiTest {
    model.select(MicropolisTool.POLICE)

    show()

    assertThat(besides(POLICE))
      .containsExactly(SCHEME.primary, SCHEME.primary, SCHEME.surface, SCHEME.surface)
  }

  @Test
  fun scrollsTheWholeRingOfTheFocusedToolIntoView() = runComposeUiTest {
    show(height = 200)

    focus(POLICE)

    assertThat(bounds(POLICE).bottom)
      .isLessThanOrEqualTo(onNodeWithTag(PALETTE).fetchSemanticsNode().boundsInRoot.bottom - 4)
  }
}
