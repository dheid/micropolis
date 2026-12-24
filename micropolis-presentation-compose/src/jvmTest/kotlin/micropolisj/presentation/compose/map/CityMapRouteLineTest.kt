package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.gameplay.City
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.query.ZoneDistrict
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val MAP_PIXELS = 480
private const val ROUTE_ROW = 20
private const val ROUTE_FIRST = 6
private const val ROUTE_LAST = 24

/** The map draws the route of the queried zone while its card is open, and not after. */
@OptIn(ExperimentalTestApi::class)
class CityMapRouteLineTest {
  private fun answerWith(route: List<CityLocation>) =
    ZoneAnswer(1, 1, "Residential", listOf(), listOf(), listOf(), route, "", ZoneDistrict.NONE)

  private fun row(): List<CityLocation> =
    (ROUTE_FIRST..ROUTE_LAST).map { CityLocation(it, ROUTE_ROW) }

  /** The pixel on the middle of the route's row, after [change] ran on the state. */
  private fun pixelAfter(change: (CityMapState) -> Unit): Int {
    var pixel = 0
    runComposeUiTest {
      val state = CityMapState(City(Random(1)).mapSource, TILE, StoppedTimer)
      setContent {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          Box(Modifier.size(MAP_PIXELS.dp, MAP_PIXELS.dp)) { CityMap(state) }
        }
      }
      runOnIdle { change(state) }
      waitForIdle()
      val image = onNodeWithTag("map").captureToImage().toPixelMap()
      pixel = image[15 * TILE, ROUTE_ROW * TILE + TILE / 2].hashCode()
    }
    return pixel
  }

  @Test
  fun `draws the route of the answer over the map`() {
    assertThat(pixelAfter { it.query.show(answerWith(row())) }).isNotEqualTo(pixelAfter {})
  }

  @Test
  fun `draws nothing for an answer without a route`() {
    assertThat(pixelAfter { it.query.show(answerWith(listOf())) }).isEqualTo(pixelAfter {})
  }

  @Test
  fun `removes the route when the card is dismissed`() {
    assertThat(
        pixelAfter {
          it.query.show(answerWith(row()))
          it.query.dismiss()
        }
      )
      .isEqualTo(pixelAfter {})
  }
}
