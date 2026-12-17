package micropolisj.presentation.compose

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ModelStateTest {
  @Test
  fun showsTheValueOfTheModel() = runComposeUiTest {
    val model = ObservableModel(7)
    setContent { Shown(model) }

    assertThat(onAllNodesWithText("value 7").fetchSemanticsNodes()).hasSize(1)
  }

  @Test
  fun showsTheValueAfterAModelEvent() = runComposeUiTest {
    val model = ObservableModel(7)
    setContent { Shown(model) }

    model.change(8)
    waitForIdle()

    assertThat(onAllNodesWithText("value 8").fetchSemanticsNodes()).hasSize(1)
  }

  @Test
  fun removesTheListenerWhenTheComposableLeaves() = runComposeUiTest {
    val model = ObservableModel(7)
    val visible = mutableStateOf(true)
    setContent { if (visible.value) Shown(model) }

    visible.value = false
    waitForIdle()

    assertThat(model.listenerCount).isZero()
  }

  @Test
  fun movesTheListenerToAReplacementModel() = runComposeUiTest {
    val old = ObservableModel(1)
    val replacement = ObservableModel(2)
    val current = mutableStateOf(old)
    setContent { Shown(current.value) }

    current.value = replacement
    waitForIdle()

    assertThat(listOf(old.listenerCount, replacement.listenerCount)).containsExactly(0, 1)
  }

  @Test
  fun releasesAModelAfterTheComposableLeft() = runComposeUiTest {
    val owner = mutableStateOf<ObservableModel?>(ObservableModel(7))
    setContent { owner.value?.let { Shown(it) } }
    val probe = ReleaseProbe(checkNotNull(owner.value))

    owner.value = null
    waitForIdle()

    assertThat(probe.isReleased).isTrue()
  }

  @Test
  fun releasesTheReplacedModel() = runComposeUiTest {
    val current = mutableStateOf(ObservableModel(1))
    setContent { Shown(current.value) }
    val probe = ReleaseProbe(current.value)

    current.value = ObservableModel(2)
    waitForIdle()

    assertThat(probe.isReleased).isTrue()
  }
}

@Composable
private fun Shown(model: ObservableModel) {
  val value =
    rememberModelState(
      model,
      read = { it.value },
      attach = { observed, onChange ->
        observed.subscribe(onChange)
        val detach: () -> Unit = { observed.unsubscribe(onChange) }
        detach
      },
    )
  Text("value ${value.value}")
}
