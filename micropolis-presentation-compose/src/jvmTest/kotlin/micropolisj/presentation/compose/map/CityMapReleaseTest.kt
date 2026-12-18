package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A city that the map no longer shows must not stay in memory, because the game runs for hours. */
@OptIn(ExperimentalTestApi::class)
class CityMapReleaseTest {
  @Test
  fun releasesTheCityItShowedBefore() = runComposeUiTest {
    val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
    val probe = ReleaseProbe(state.city)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(state) }
    }

    state.showCity(City(Random(2)).mapSource)
    waitForIdle()

    assertThat(probe.isReleased()).isTrue()
  }
}
