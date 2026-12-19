package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val STEPS = 10

/** The parts around the map read their models through [rememberModelState]. */
@OptIn(ExperimentalTestApi::class)
class ModelStateRecompositionTest {
  private var compositions = 0

  @Composable
  private fun Counting(model: ObservableModel) {
    val value by
      rememberModelState(
        model,
        read = { it.value },
        attach = { observed, onChange ->
          observed.subscribe(onChange)
          val detach: () -> Unit = { observed.unsubscribe(onChange) }
          detach
        },
      )
    val shown = value
    SideEffect { if (shown > 0) compositions++ }
  }

  @Test
  fun doesNotComposeAgainWhenStepsReportTheSameValue() = runComposeUiTest {
    val model = ObservableModel(7)
    setContent { Counting(model) }
    val before = compositions

    repeat(STEPS) {
      model.change(7)
      mainClock.advanceTimeByFrame()
    }

    assertThat(compositions).isEqualTo(before)
  }

  @Test
  fun composesOnceForAChangedValue() = runComposeUiTest {
    val model = ObservableModel(7)
    setContent { Counting(model) }
    val before = compositions

    model.change(8)
    waitForIdle()
    repeat(STEPS) { mainClock.advanceTimeByFrame() }

    assertThat(compositions).isEqualTo(before + 1)
  }
}
