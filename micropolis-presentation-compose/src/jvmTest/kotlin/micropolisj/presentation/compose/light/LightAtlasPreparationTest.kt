package micropolisj.presentation.compose.light

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import micropolisj.gameplay.City
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.map.CityMap
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.map.StoppedTimer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.clockAt
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val NIGHT = 23

/** The map has the light atlases built in the background only if it shows the light of the day. */
@OptIn(ExperimentalTestApi::class)
class LightAtlasPreparationTest {
  private val background = CountingDispatcher()

  private fun dispatchesOfMap(gpu: Boolean, dayLight: Boolean): Int {
    val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer, clockAt(NIGHT))
    state.dayLight = dayLight
    runComposeUiTest {
      setContent {
        CompositionLocalProvider(
          LocalGuiLocale provides Locale.ENGLISH,
          LocalGpuRendering provides gpu,
          LocalLightAtlasDispatcher provides background,
        ) {
          CityMap(state)
        }
      }
      waitForIdle()
    }
    return background.dispatches
  }

  @Test
  fun `prepares the atlases where the day light is shown`() {
    assertThat(dispatchesOfMap(gpu = true, dayLight = true)).isEqualTo(1)
  }

  @Test
  fun `prepares nothing without day light`() {
    assertThat(dispatchesOfMap(gpu = true, dayLight = false)).isZero()
  }

  @Test
  fun `prepares nothing without a GPU`() {
    assertThat(dispatchesOfMap(gpu = false, dayLight = true)).isZero()
  }

  private class CountingDispatcher : CoroutineDispatcher() {
    var dispatches = 0
      private set

    override fun dispatch(context: CoroutineContext, block: Runnable) {
      dispatches++
      block.run()
    }
  }
}
