package micropolisj.presentation.compose.minimap

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.map.MapState
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val MAP = "Mini Map"

@OptIn(ExperimentalTestApi::class)
class MiniMapScreenTest {
  private val events = Listeners()
  private val viewport = FakeViewport()
  private val model = MiniMapModel(goldenMap(events), viewport)

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { MiniMapScreen(model) }
  }

  private fun SemanticsNodeInteraction.size() = fetchSemanticsNode().size

  @Test
  fun namesTheZonesShown() = runComposeUiTest {
    show()

    onNodeWithText("All").assertExists()
  }

  @Test
  fun isAPictureForAScreenReader() = runComposeUiTest {
    show()

    onNodeWithContentDescription(MAP)
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image))
  }

  @Test
  fun namesTheOverlayChosen() = runComposeUiTest {
    show()

    model.select(MapState.CRIME_OVERLAY)
    waitForIdle()

    onNodeWithText("Crime Rate").assertExists()
  }

  @Test
  fun movesTheViewToAClickedPlace() = runComposeUiTest {
    show()
    val map = onNodeWithContentDescription(MAP)
    val size = map.size()

    map.performMouseInput {
      moveTo(Offset(size.width / 2f, size.height / 2f))
      press()
      release()
    }

    assertThat(viewport.calls.last()).startsWith("center 12.0 8.")
  }

  @Test
  fun keepsMovingTheViewWhileDragging() = runComposeUiTest {
    show()
    val map = onNodeWithContentDescription(MAP)
    val size = map.size()

    map.performMouseInput {
      moveTo(Offset(1f, 1f))
      press()
      moveTo(Offset(size.width - 1f, size.height - 1f))
      release()
    }

    assertThat(viewport.calls.last()).startsWith("center 23.")
  }

  @Test
  fun movesTheViewByAStepWithTheArrowKeys() = runComposeUiTest {
    show()
    val map = onNodeWithContentDescription(MAP)
    map.requestFocus()

    map.performKeyInput { pressKey(Key.DirectionLeft) }

    assertThat(viewport.calls).contains("pan -1 0 false")
  }

  @Test
  fun stopsListeningToTheCityWhenItLeavesTheComposition() = runComposeUiTest {
    var shown by mutableStateOf(true)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        if (shown) {
          MiniMapScreen(model)
        }
      }
    }

    shown = false
    waitForIdle()

    // the model itself listens to the city, the picture must not
    assertThat(events.all).hasSize(1)
  }
}
