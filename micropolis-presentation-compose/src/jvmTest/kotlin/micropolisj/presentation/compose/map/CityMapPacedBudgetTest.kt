package micropolisj.presentation.compose.map

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.EffectQuality
import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.compose.effect.fallingField
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** More than the time in which the frames of a slow computer would make a sample. */
private const val RUN_MILLIS = 10_000L

/** The sleeps of the particles between their frames are no slow frames. */
@OptIn(ExperimentalTestApi::class)
class CityMapPacedBudgetTest {
  /** Never opened, because the test looks at no pixel. */
  private val curtain = Curtain()
  private val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)

  @Test
  fun `keeps the quality of a fast computer whose particles sleep between their frames`() =
    runComposeUiTest {
      val steps = mutableListOf<EffectQuality>()
      state.effects.setStepDownListener { steps.add(it) }
      state.effects.showOptions(setOf(MapEffect.SMOOTH_SPRITES), false, GameMode.MODERN)
      state.effects.showWatching(true, true)
      state.particles = fallingField()
      mainClock.autoAdvance = false
      setContent { SmallMap(state, curtain = curtain) }

      mainClock.advanceTimeBy(RUN_MILLIS)

      assertThat(steps).isEmpty()
    }
}
