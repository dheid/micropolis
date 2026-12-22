package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.view.MapSource
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val BUSY = 130
private const val JAMMED = 250
private const val SPEED = 4
private const val RUN_MILLIS = 120L
private const val FIRST_ROW_PIXELS = 160
private const val FLOW_HEIGHT = 96
private const val ROAD_PIXEL_ROW = 2 * 16 + 8
private const val GROUND_PIXEL_ROW = 4 * 16 + 8

/**
 * The large map draws dashes along its busy roads while the small map shows the traffic map: they
 * run while the game runs and stand still, still showing the density, otherwise.
 */
@OptIn(ExperimentalTestApi::class)
class CityMapFlowLinesTest {
  private val curtain = Curtain()

  /** The pixels of the map with these settings, at first and after [RUN_MILLIS]. */
  private fun twice(
    source: MapSource = busy,
    flowLines: Boolean = true,
    trafficMap: Boolean = true,
    gpu: Boolean = true,
    running: Boolean = true,
    reduced: Boolean = false,
  ): Pair<IntArray, IntArray> =
    drawn.getOrPut(listOf(source, flowLines, trafficMap, gpu, running, reduced)) {
      draw(source, flowLines, trafficMap, gpu, running, reduced)
    }

  private fun draw(
    source: MapSource,
    flowLines: Boolean,
    trafficMap: Boolean,
    gpu: Boolean,
    running: Boolean,
    reduced: Boolean,
  ): Pair<IntArray, IntArray> {
    var early = IntArray(0)
    var late = IntArray(0)
    runComposeUiTest {
      mainClock.autoAdvance = false
      val state = CityMapState(source, TILE, StoppedTimer)
      state.flowLines = flowLines
      state.trafficMapShown = trafficMap
      state.setReducedMotion(reduced)
      state.particlesRunning = running
      setContent {
        SmallMap(state, gpu, FIRST_ROW_PIXELS, FLOW_HEIGHT, SPEED, curtain = curtain)
      }
      curtain.pass(mainClock, 100)
      early = onNodeWithTag("map").captureToImage().toPixelMap().buffer
      curtain.pass(mainClock, RUN_MILLIS)
      late = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return early to late
  }

  private val width = FIRST_ROW_PIXELS - SCROLLBAR_GUTTER.value.toInt()

  private fun plain(): IntArray = twice(flowLines = false).first

  @Test
  fun `draws dashes along a busy road on the traffic map`() {
    assertThat(twice().first).isNotEqualTo(plain())
  }

  @Test
  fun `draws nothing while the small map shows another map`() {
    assertThat(twice(trafficMap = false).first).isEqualTo(plain())
  }

  @Test
  fun `draws nothing without a GPU`() {
    assertThat(twice(gpu = false).first).isEqualTo(twice(gpu = false, flowLines = false).first)
  }

  @Test
  fun `draws no dashes where the traffic is light`() {
    val quiet = roadCity(10)

    assertThat(twice(quiet).first).isEqualTo(twice(quiet, flowLines = false).first)
  }

  @Test
  fun `lets the dashes run while the game runs`() {
    val (early, late) = twice()

    assertThat(late).isNotEqualTo(early)
  }

  @Test
  fun `lets the dashes stand still while the game is paused`() {
    val (early, late) = twice(running = false)

    assertThat(late).isEqualTo(early)
  }

  @Test
  fun `shows the dashes while the game is paused`() {
    assertThat(twice(running = false).first).isNotEqualTo(plain())
  }

  @Test
  fun `lets the dashes stand still with reduced motion`() {
    val (early, late) = twice(reduced = true)

    assertThat(late).isEqualTo(early)
  }

  @Test
  fun `shows the dashes with reduced motion`() {
    assertThat(twice(reduced = true).first).isNotEqualTo(plain())
  }

  @Test
  fun `spaces the dashes of a jam closer than those of busy traffic`() {
    val jam = roadCity(JAMMED)

    assertThat(dashes(twice(jam, running = false).first))
      .isGreaterThan(dashes(twice(running = false).first))
  }

  @Test
  fun `leaves the ground beside the road alone`() {
    val dashed = twice().first
    val row = GROUND_PIXEL_ROW * width

    assertThat(dashed.copyOfRange(row, row + width))
      .isEqualTo(plain().copyOfRange(row, row + width))
  }

  // how many separate dashes the row along the road shows: runs of pixels that differ from the bare
  // map
  private fun dashes(pixels: IntArray): Int {
    val bare = plain()
    val row = ROAD_PIXEL_ROW * width
    val differs = (row until row + width).map { pixels[it] != bare[it] }
    return differs.zipWithNext().count { (before, now) -> now && !before }
  }

  private companion object {
    val busy = roadCity(BUSY)

    // several tests compare with the same pictures, so each is drawn only once
    val drawn = mutableMapOf<List<Any>, Pair<IntArray, IntArray>>()
  }
}
