package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The graphics set of a shown map can be exchanged, and the replaced one is let go. */
@OptIn(ExperimentalTestApi::class)
class CityMapGraphicsTest {
  @Test
  fun drawsTheShownMapWithANewSet() = runComposeUiTest {
    val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(state) }
    }
    waitForIdle()

    state.graphics = testSet
    waitForIdle()

    assertThat(onRoot().captureToImage().toPixelMap()[100, 100]).isEqualTo(Color(TEST_TERRAIN))
  }

  @Test
  fun keepsTheViewWithANewSet() {
    val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
    val view = state.view

    state.graphics = testSet

    assertThat(state.view).isSameAs(view)
  }

  @Test
  fun releasesTheSheetsOfTheReplacedSet() = runComposeUiTest {
    val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
    val probe = ReleaseProbe(state.sheets)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(state) }
    }
    waitForIdle()

    state.graphics = testSet
    waitForIdle()

    assertThat(probe.isReleased()).isTrue()
  }
}
