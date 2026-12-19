package micropolisj.presentation.compose.status

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.setting.Speed
import micropolisj.presentation.client.status.StatusBarModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val FRAMES = 10

@OptIn(ExperimentalTestApi::class)
class StatusBarRecompositionTest {
  private val model = StatusBarModel()
  private var compositions = 0

  private fun ComposeUiTest.show() {
    model.showSpeed(Speed.NORMAL, false)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MicropolisTheme(InterfaceTheme.LIGHT) {
          // composed whenever the bar's content is, so it counts the bar's compositions
          StatusBarScreen(model, {}, {}) { SideEffect { compositions++ } }
        }
      }
    }
    waitForIdle()
  }

  private fun ComposeUiTest.runFrames() {
    repeat(FRAMES) { mainClock.advanceTimeByFrame() }
  }

  @Test
  fun doesNotComposeInFramesWithoutANewValue() = runComposeUiTest {
    show()
    val before = compositions

    runFrames()

    assertThat(compositions).isEqualTo(before)
  }

  @Test
  fun doesNotComposeWhenAStepReportsTheSameValues() = runComposeUiTest {
    show()
    val before = compositions

    model.showSpeed(Speed.NORMAL, false)
    runFrames()

    assertThat(compositions).isEqualTo(before)
  }

  @Test
  fun showsAChangedValueWithinOneFrame() = runComposeUiTest {
    show()

    model.showName(java.util.Optional.of("Bruce"))
    mainClock.advanceTimeByFrame()

    onNodeWithText("Bruce").assertExists()
  }
}
