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
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val allGreen = TileTint { _, _ -> TINT_GREEN }

@OptIn(ExperimentalTestApi::class)
class CityMapTintTest {
  @Test
  fun drawsTheShownMapWithANewTint() = runComposeUiTest {
    val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) { CityMap(state) }
    }
    waitForIdle()

    state.tint = allGreen
    waitForIdle()

    assertThat(onRoot().captureToImage().toPixelMap()[100, 100]).isEqualTo(Color(TINT_GREEN))
  }
}
