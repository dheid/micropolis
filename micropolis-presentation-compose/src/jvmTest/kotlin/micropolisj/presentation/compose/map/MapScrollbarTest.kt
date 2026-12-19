package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/** The scroll bars of the map; their look is the theme's (ScrollbarStyleTest). */
@OptIn(ExperimentalTestApi::class)
class MapScrollbarTest {
  @Test
  fun theScrollBarsSitBesideTheMapNotOverIt() = runComposeUiTest {
    val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        Box(Modifier.size(300.dp, 200.dp)) { CityMap(state) }
      }
    }

    onNodeWithTag("map")
      .assertWidthIsEqualTo(300.dp - SCROLLBAR_GUTTER)
      .assertHeightIsEqualTo(200.dp - SCROLLBAR_GUTTER)
  }
}
