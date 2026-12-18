package micropolisj.presentation.compose.minimap

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.awt.event.KeyEvent.VK_KP_RIGHT
import java.util.Locale
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class MiniMapKeysTest {
  private val viewport = FakeViewport()
  private val model = MiniMapModel(goldenMap(), viewport)

  private fun ComposeUiTest.focusedMap(): SemanticsNodeInteraction {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { MiniMapScreen(model) }
    }
    return onNodeWithContentDescription("Mini Map").also { it.requestFocus() }
  }

  @Test
  fun movesByAStepWithAnArrowKey() = runComposeUiTest {
    focusedMap().performKeyInput { pressKey(Key.DirectionLeft) }

    assertThat(viewport.calls.last()).isEqualTo("pan -1 0 false")
  }

  @Test
  fun movesWithTheKeysOfTheNumberPadToo() = runComposeUiTest {
    focusedMap().performKeyInput { pressKey(Key(VK_KP_RIGHT)) }

    assertThat(viewport.calls.last()).isEqualTo("pan 1 0 false")
  }

  @Test
  fun movesByAScreenWithShift() = runComposeUiTest {
    focusedMap().performKeyInput {
      keyDown(Key.ShiftLeft)
      pressKey(Key.DirectionDown)
      keyUp(Key.ShiftLeft)
    }

    assertThat(viewport.calls.last()).isEqualTo("pan 0 1 true")
  }

  @Test
  fun leavesOtherKeysAlone() = runComposeUiTest {
    focusedMap().performKeyInput { pressKey(Key.A) }

    assertThat(viewport.calls).hasSize(1)
  }
}
