package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.maplook.effect.CityMood
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The large map grades its colors when it is switched on and a GPU draws. */
@OptIn(ExperimentalTestApi::class)
class CityMapColorGradeTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  private fun ComposeUiTest.showMap(gpu: Boolean) = setContent {
    CompositionLocalProvider(
      LocalGuiLocale provides Locale.ENGLISH,
      LocalGpuRendering provides gpu,
    ) {
      CityMap(state)
    }
  }

  private fun ComposeUiTest.mapPixels(): IntArray {
    waitForIdle()
    return onNodeWithTag("map").captureToImage().toPixelMap().buffer
  }

  private fun ComposeUiTest.switched(): Pair<IntArray, IntArray> {
    val before = mapPixels()
    state.moodColors = true
    return before to mapPixels()
  }

  @Test
  fun `changes the map with a GPU`() = runComposeUiTest {
    showMap(gpu = true)

    val (before, after) = switched()

    assertThat(after).isNotEqualTo(before)
  }

  @Test
  fun `is left out without a GPU`() = runComposeUiTest {
    showMap(gpu = false)

    val (before, after) = switched()

    assertThat(after).isEqualTo(before)
  }

  @Test
  fun `draws the map as before after it is switched off`() = runComposeUiTest {
    showMap(gpu = true)
    val before = switched().first

    state.moodColors = false

    assertThat(mapPixels()).isEqualTo(before)
  }

  @Test
  fun `takes the score of the city as its target`() {
    state.showMood(1000)

    assertThat(state.moodTarget).isEqualTo(CityMood.forScore(1000))
  }

  @Test
  fun `shows the mood of a new score at once while the game stands still`() = runComposeUiTest {
    showMap(gpu = true)
    state.moodColors = true

    state.showMood(0)
    waitForIdle()

    assertThat(state.colorGrade.mood).isEqualTo(CityMood.forScore(0))
  }
}
