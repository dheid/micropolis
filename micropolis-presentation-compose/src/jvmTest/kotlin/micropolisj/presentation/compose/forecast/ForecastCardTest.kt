package micropolisj.presentation.compose.forecast

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.forecast.PreviewState
import micropolisj.presentation.client.forecast.RunningPreview
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The card of a previewed building: what it says, and what the player can do with it. */
@OptIn(ExperimentalTestApi::class)
class ForecastCardTest {
  private val calls = mutableListOf<String>()
  private val focus = FocusRequester()

  private fun ComposeUiTest.show(preview: PreviewState, still: Boolean = false) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      ForecastCard(
        "Police",
        preview,
        { calls.add("build") },
        { calls.add("close") },
        buildFocus = focus,
        reducedMotion = still,
      )
    }
  }

  private fun ComposeUiTest.pressOnBuild(key: Key) {
    runOnIdle { focus.requestFocus() }
    onNodeWithText("Build Here").performKeyInput { pressKey(key) }
  }

  @Test
  fun saysThatItForecasts() = runComposeUiTest {
    show(RunningPreview(PLACEMENT))

    onNodeWithTag("preview.status").assert(hasText("Forecasting…"))
  }

  @Test
  fun letsTheProgressStandStillWithReducedMotion() = runComposeUiTest {
    show(RunningPreview(PLACEMENT), still = true)

    onNodeWithTag("preview.still").assertExists()
  }

  @Test
  fun showsTheNumbersOfAFinishedForecast() = runComposeUiTest {
    show(FINISHED)

    onNodeWithContentDescription("Around Here: \u221212, Better").assertExists()
  }

  @Test
  fun tellsAScreenReaderTheResult() = runComposeUiTest {
    show(FINISHED)

    onNodeWithTag("preview.status")
      .assert(hasContentDescription("Crime: Around Here \u221212, Better;", substring = true))
  }

  @Test
  fun buildsByItsButton() = runComposeUiTest {
    show(RunningPreview(PLACEMENT))
    onNodeWithText("Build Here").performClick()

    assertThat(calls).containsExactly("build")
  }

  @Test
  fun closesByItsButton() = runComposeUiTest {
    show(FINISHED)
    onNodeWithText("Close").performClick()

    assertThat(calls).containsExactly("close")
  }

  @Test
  fun buildsByEnter() = runComposeUiTest {
    show(FINISHED)
    pressOnBuild(Key.Enter)

    assertThat(calls).containsExactly("build")
  }

  @Test
  fun closesByEscape() = runComposeUiTest {
    show(FINISHED)
    pressOnBuild(Key.Escape)

    assertThat(calls).containsExactly("close")
  }
}
