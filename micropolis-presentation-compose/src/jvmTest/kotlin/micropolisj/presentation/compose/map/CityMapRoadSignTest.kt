package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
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
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val MAP_PIXELS = 480
private const val ZONE_X = 10
private const val ZONE_Y = 12
private val RED = 0xFFD32F2F.toInt()

/** The map shows the sign of a zone without a road and takes it away when the zone has one. */
@OptIn(ExperimentalTestApi::class)
class CityMapRoadSignTest {
  private val city = City(Random(1)).apply { budget.totalFunds = 1_000_000 }
  private var zones = listOf(CityLocation(ZONE_X, ZONE_Y))

  /** Whether the middle of the zone shows the red bar, before and after [change] ran. */
  private fun signAround(change: (CityMapState) -> Unit): List<Boolean> {
    val shown = mutableListOf<Boolean>()
    runComposeUiTest {
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      setContent {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          Box(Modifier.size(MAP_PIXELS.dp, MAP_PIXELS.dp)) { CityMap(state) }
        }
      }
      fun redShown(): Boolean {
        val image = onNodeWithTag("map").captureToImage().toPixelMap()
        return image[ZONE_X * TILE + TILE / 2, ZONE_Y * TILE + TILE / 2].toArgb() == RED
      }
      runOnIdle { state.roadlessZones = { zones } }
      waitForIdle()
      shown += redShown()
      runOnIdle { change(state) }
      waitForIdle()
      shown += redShown()
    }
    return shown
  }

  @Test
  fun `draws the sign on the zone that the source names`() {
    assertThat(signAround {}).containsExactly(true, true)
  }

  @Test
  fun `removes the sign after a road was built beside the zone`() {
    assertThat(
        signAround {
          zones = listOf()
          MicropolisTool.ROADS.beginStroke(city.toolTarget, ZONE_X + 2, ZONE_Y).apply()
        }
      )
      .containsExactly(true, false)
  }

  @Test
  fun `hides the sign while a picture is framed`() {
    assertThat(signAround { it.framing = true }).containsExactly(true, false)
  }
}
