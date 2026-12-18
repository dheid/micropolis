package micropolisj.presentation.compose.demand

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.loadGameImage
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val NAME = "Demand for Zones: Open the Evaluation"

@OptIn(ExperimentalTestApi::class)
class DemandGaugeTest {
  private val demand = FixedDemand(300, -200, 0)
  private val clicks = mutableListOf<String>()

  private fun ComposeUiTest.show(model: FixedDemand = demand) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      DemandGauge(
        ShownDemand(model, model),
        loadGameImage("/game-images/icons/demandg.png"),
        DemandColors.forTheme(InterfaceTheme.LIGHT),
      ) {
        clicks.add("open")
      }
    }
  }

  private fun ComposeUiTest.levels(): String =
    onNodeWithContentDescription(NAME)
      .fetchSemanticsNode()
      .config[SemanticsProperties.StateDescription]

  @Test
  fun tellsTheScreenReaderTheLevelOfEachZone() = runComposeUiTest {
    show()

    assertThat(levels()).isEqualTo("Residential: 3, Commercial: -2, Industrial: 0")
  }

  @Test
  fun tellsTheNewLevelsAfterTheDemandChanged() = runComposeUiTest {
    show()

    demand.change(500)
    waitForIdle()

    assertThat(levels()).startsWith("Residential: 5")
  }

  @Test
  fun isAButton() = runComposeUiTest {
    show()

    val role =
      onNodeWithContentDescription(NAME).fetchSemanticsNode().config[SemanticsProperties.Role]

    assertThat(role).isEqualTo(Role.Button)
  }

  @Test
  fun opensTheEvaluationWithAClick() = runComposeUiTest {
    show()

    onNodeWithContentDescription(NAME).performClick()

    assertThat(clicks).hasSize(1)
  }

  @Test
  fun opensTheEvaluationWithEnter() = runComposeUiTest {
    show()
    onNodeWithContentDescription(NAME).requestFocus()

    onNodeWithContentDescription(NAME).performKeyInput { pressKey(Key.Enter) }

    assertThat(clicks).hasSize(1)
  }

  @Test
  fun opensTheEvaluationWithSpace() = runComposeUiTest {
    show()
    onNodeWithContentDescription(NAME).requestFocus()

    onNodeWithContentDescription(NAME).performKeyInput { pressKey(Key.Spacebar) }

    assertThat(clicks).hasSize(1)
  }

  @Test
  fun stopsListeningWhenItLeaves() = runComposeUiTest {
    val visible = mutableStateOf(true)
    setContent {
      if (visible.value) {
        DemandGauge(
          ShownDemand(demand, demand),
          loadGameImage("/game-images/icons/demandg.png"),
          DemandColors.forTheme(InterfaceTheme.LIGHT),
        ) {}
      }
    }

    visible.value = false
    waitForIdle()

    assertThat(demand.listenerCount).isZero()
  }

  @Test
  fun releasesADiscardedDemand() = runComposeUiTest {
    val owner = mutableStateOf<FixedDemand?>(FixedDemand(0, 0, 0))
    setContent {
      owner.value?.let {
        DemandGauge(
          ShownDemand(it, it),
          loadGameImage("/game-images/icons/demandg.png"),
          DemandColors.forTheme(InterfaceTheme.LIGHT),
        ) {}
      }
    }
    val probe = ReleaseProbe(checkNotNull(owner.value))

    owner.value = null
    waitForIdle()

    assertThat(probe.isReleased).isTrue()
  }
}
