package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** WCAG 2.2, 1.4.11: controls need 3 : 1 against their surroundings. */
private const val CONTROL_CONTRAST = 3.0

@OptIn(ExperimentalTestApi::class)
class MapScrollbarTest {
  private fun ratio(first: Color, second: Color): Double {
    val a = first.luminance().toDouble()
    val b = second.luminance().toDouble()
    return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
  }

  private fun lowestContrast(): Double =
    InterfaceTheme.entries.minOf {
      val scheme = micropolisColorScheme(it)
      val style = mapScrollbarStyle(scheme)
      minOf(
        ratio(style.unhoverColor, scheme.surfaceVariant),
        ratio(style.hoverColor, scheme.surfaceVariant),
      )
    }

  @Test
  fun theThumbStandsOutFromTheTrackInEveryTheme() {
    assertThat(lowestContrast()).isGreaterThanOrEqualTo(CONTROL_CONTRAST)
  }

  @Test
  fun theScrollBarsSitBesideTheMapNotOverIt() = runComposeUiTest {
    val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        Box(Modifier.size(300.dp, 200.dp)) { CityMap(state) }
      }
    }

    onNodeWithTag("map")
      .assertWidthIsEqualTo(300.dp - SCROLLBAR_THICKNESS)
      .assertHeightIsEqualTo(200.dp - SCROLLBAR_THICKNESS)
  }
}
