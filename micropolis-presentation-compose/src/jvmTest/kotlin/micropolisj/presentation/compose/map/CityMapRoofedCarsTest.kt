package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.maplook.GraphicsSet
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val GLASS = 0xFF1D5560.toInt()
private const val DENSE = 240
private const val SPEED = 6

/** The edge of a tile of the modern pictures, so that a pixel of a car is one of the screen. */
private const val CAR_TILE = 32

/** The driving cars of the modern mode have the roof of the painted ones. */
@OptIn(ExperimentalTestApi::class)
class CityMapRoofedCarsTest {
  private val curtain = Curtain()

  private fun ComposeUiTest.map(
    graphics: GraphicsSet,
    city: MapSource = roadCity(DENSE),
  ): IntArray {
    val state = CityMapState(city, CAR_TILE, StoppedTimer)
    state.graphics = graphics
    state.drivingCars = true
    state.particlesRunning = true
    mainClock.autoAdvance = false
    setContent { SmallMap(state, true, 640, 128, speed = SPEED, curtain = curtain) }
    curtain.pass(mainClock, 500)
    return onNodeWithTag("map").captureToImage().toPixelMap().buffer
  }

  @Test
  fun `gives the cars of the modern mode a roof`() = runComposeUiTest {
    assertThat(map(GraphicsSet.modern())).contains(GLASS)
  }

  @Test
  fun `drives cars on a wide road`() = runComposeUiTest {
    assertThat(map(GraphicsSet.modern(), wideRoadCity(DENSE))).contains(GLASS)
  }

  @Test
  fun `keeps the classic cars as they are`() = runComposeUiTest {
    assertThat(map(GraphicsSet.classic())).doesNotContain(GLASS)
  }
}
