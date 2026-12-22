package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.chalk.ChalkPen
import micropolisj.presentation.client.chalk.ChalkPoint
import micropolisj.presentation.compose.map.layers.LocalMapProbe
import micropolisj.presentation.compose.map.layers.MapGroup
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SETTLE_MILLIS = 100L
private const val TICK_MILLIS = 1000L
private const val BUSY = 130

/** A change of the large map runs the draw code of the groups that show it, and no other. */
@OptIn(ExperimentalTestApi::class)
class CityMapRedrawTest {
  private val events = RecordedEvents()
  private val counter = MapDrawCounter()
  private val state = CityMapState(City(Random(1)).mapSource.hearing(events), TILE, StoppedTimer)

  private fun ComposeUiTest.show(state: CityMapState = this@CityMapRedrawTest.state) {
    mainClock.autoAdvance = false
    setContent {
      CompositionLocalProvider(LocalMapProbe provides counter) { SmallMap(state, speed = 4) }
    }
    mainClock.advanceTimeBy(SETTLE_MILLIS)
    counter.forget()
  }

  private fun ComposeUiTest.drawnBy(change: () -> Unit): Set<MapGroup> {
    change()
    mainClock.advanceTimeBy(SETTLE_MILLIS)
    return counter.groups
  }

  private fun ComposeUiTest.drawnByTicks(): Set<MapGroup> {
    mainClock.advanceTimeBy(TICK_MILLIS)
    return counter.groups
  }

  @Test
  fun `draws the tiles and what lies on them for the next image of the loops`() = runComposeUiTest {
    show()

    val drawn = drawnBy { events.send { it.tilesAnimated() } }

    assertThat(drawn).containsExactlyInAnyOrder(MapGroup.TILES, MapGroup.GROUND, MapGroup.LIGHTS)
  }

  @Test
  fun `draws the tiles, what lies on them and the signs for a changed tile`() = runComposeUiTest {
    show()

    val drawn = drawnBy { events.send { it.tileChanged(1, 1) } }

    assertThat(drawn)
      .containsExactlyInAnyOrder(MapGroup.TILES, MapGroup.GROUND, MapGroup.LIGHTS, MapGroup.MARKS)
  }

  @Test
  fun `draws the sprites alone when one moves`() = runComposeUiTest {
    show()

    val drawn = drawnBy { events.send { it.spriteMoved(GlidingSprite(0, 16)) } }

    assertThat(drawn).containsExactly(MapGroup.MOVERS)
  }

  @Test
  fun `draws the marks alone for a chalk line`() = runComposeUiTest {
    show()

    val drawn = drawnBy {
      val pen = ChalkPen(state.chalk)
      pen.take(MicropolisTool.CHALK)
      pen.down(ChalkPoint(1, 1))
      pen.moveTo(ChalkPoint(40, 40))
    }

    assertThat(drawn).containsExactly(MapGroup.MARKS)
  }

  @Test
  fun `draws the lights alone for a tick of the flow lines`() = runComposeUiTest {
    val jammed = CityMapState(roadCity(BUSY), TILE, StoppedTimer)
    jammed.flowLines = true
    jammed.trafficMapShown = true
    jammed.particlesRunning = true
    show(jammed)

    val drawn = drawnByTicks()

    assertThat(drawn).containsExactly(MapGroup.LIGHTS)
  }

  @Test
  fun `draws the ground alone for a tick of the clouds`() = runComposeUiTest {
    state.cloudShadows = true
    state.particlesRunning = true
    show()

    val drawn = drawnByTicks()

    assertThat(drawn).containsExactly(MapGroup.GROUND)
  }

  @Test
  fun `draws every group when the view scrolls`() = runComposeUiTest {
    show()

    val drawn = drawnBy { state.view.scrollTo(TILE * 3, TILE) }

    assertThat(drawn).containsExactlyInAnyOrderElementsOf(MapGroup.entries)
  }

  @Test
  fun `draws every group when the view zooms`() = runComposeUiTest {
    show()

    val drawn = drawnBy { state.view.zoomTo(TILE * 2, 0, 0) }

    assertThat(drawn).containsExactlyInAnyOrderElementsOf(MapGroup.entries)
  }

  @Test
  fun `does not compose the map again when the view scrolls`() = runComposeUiTest {
    state.particlesRunning = true
    state.drivingCars = true
    show()
    val before = counter.compositions

    drawnBy { state.view.scrollTo(TILE * 3, TILE) }

    assertThat(counter.compositions).isEqualTo(before)
  }
}
