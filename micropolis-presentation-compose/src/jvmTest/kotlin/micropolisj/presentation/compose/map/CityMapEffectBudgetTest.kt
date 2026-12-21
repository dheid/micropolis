package micropolisj.presentation.compose.map

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.MapEffect
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** What the computer can afford reaches the effects of the large map. */
@OptIn(ExperimentalTestApi::class)
class CityMapEffectBudgetTest {
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)

  private fun ComposeUiTest.show(gpu: Boolean) {
    state.effects.showOptions(setOf(MapEffect.SMOG), false, GameMode.MODERN)
    setContent {
      SmallMap(state, gpu)
    }
    waitForIdle()
  }

  @Test
  fun showsAPresetEffectWithAGpu() = runComposeUiTest {
    show(gpu = true)

    assertThat(state.smog).isTrue()
  }

  @Test
  fun leavesOutAPresetEffectWithoutAGpu() = runComposeUiTest {
    show(gpu = false)

    assertThat(state.smog).isFalse()
  }
}
