package micropolisj.presentation.compose.light

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.map.TileConstants.CZB
import micropolisj.presentation.client.maplook.effect.EffectBeat
import micropolisj.presentation.compose.effect.rememberLoopClock
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val CENTER_X = 10
private const val CENTER_Y = 10
private const val ARRIVAL = 5_000L
private const val ZONE_TILES = 3
private const val DARK = 255
private const val SECOND = 1000L
private const val FRAME = 16L
private const val FRAMES = 40
private const val LATE_FRAMES = 4
private const val PERIOD = 60_000

/** The clock of the blink asks for frames only while a building blinks and the game runs. */
@OptIn(ExperimentalTestApi::class)
class WindowFlickerClockTest {
  private val city = builtCity()
  private var now = 0L

  /**
   * A layer where the zone at the center gets its power at [ARRIVAL], so that its windows blink.
   */
  private fun layerWherePowerArrives(): MapLayer {
    for (row in 0 until ZONE_TILES) {
      for (column in 0 until ZONE_TILES) {
        city.cityMap.setTile(
          CENTER_X - 1 + column,
          CENTER_Y - 1 + row,
          CZB - ZONE_TILES - 1 + row * ZONE_TILES + column,
        )
      }
    }
    val layer = layerOf(city, nowMillis = { now }, reducedMotion = false)
    now = ARRIVAL
    city.cityMap.setTilePower(CENTER_X, CENTER_Y, true)
    layer.windows.markAll()
    return layer
  }

  private fun darkness(layer: MapLayer): Int =
    checkNotNull(layer.windows.picture().peekPixels())
      .buffer
      .bytes[(CENTER_Y - 1) * layer.windows.width + CENTER_X - 1]
      .toInt() and 0xff

  /**
   * The darkness of the corner after the clock ran for [millis] at [at] milliseconds after power.
   */
  private fun darknessAfter(
    millis: Long,
    at: Long,
    isOn: Boolean = true,
    isReduced: Boolean = false,
  ): Int {
    var result = -1
    runComposeUiTest {
      mainClock.autoAdvance = false
      val layer = layerWherePowerArrives()
      setContent { rememberWindowFlicker(layer.windows, isOn, isReduced) }
      now = ARRIVAL + at
      mainClock.advanceTimeBy(millis)
      result = darkness(layer)
    }
    return result
  }

  private fun versionsApart(at: Long): Int {
    var result = -1
    runComposeUiTest {
      mainClock.autoAdvance = false
      val layer = layerWherePowerArrives()
      setContent { rememberWindowFlicker(layer.windows, isOn = true, isReduced = false) }
      now = ARRIVAL + at
      mainClock.advanceTimeBy(SECOND)
      val first = layer.windows.version
      mainClock.advanceTimeBy(SECOND)
      result = layer.windows.version - first
    }
    return result
  }

  // the steps of one frame in which the windows were written and a clock of the effects did not
  // tick
  private fun writesOffTheBeat(): Int {
    var result = 0
    runComposeUiTest {
      mainClock.autoAdvance = false
      val layer = layerWherePowerArrives()
      val on = mutableStateOf(false)
      lateinit var clock: State<Int>
      setContent {
        clock = rememberLoopClock({ true }, true, false, EffectBeat.BEATS_PER_SECOND, PERIOD)
        if (on.value) rememberWindowFlicker(layer.windows, isOn = true, isReduced = false)
      }
      // the blink starts between two beats
      mainClock.advanceTimeBy(LATE_FRAMES * FRAME)
      on.value = true
      mainClock.advanceTimeBy(FRAME)
      repeat(FRAMES) {
        val written = layer.windows.version
        val ticked = clock.value
        now += FRAME
        mainClock.advanceTimeBy(FRAME)
        if (layer.windows.version != written && clock.value == ticked) result++
      }
    }
    return result
  }

  @Test
  fun `writes the windows on the beat of the other effects`() {
    assertThat(writesOffTheBeat()).isZero()
  }

  @Test
  fun `writes the windows of a building that blinks while the game runs`() {
    assertThat(darknessAfter(SECOND / 2, at = 100)).isEqualTo(DARK)
  }

  @Test
  fun `leaves the windows alone while the game is paused`() {
    assertThat(darknessAfter(SECOND / 2, at = 100, isOn = false)).isZero()
  }

  @Test
  fun `lights the windows at once with reduced motion`() {
    assertThat(darknessAfter(SECOND / 2, at = 100, isReduced = true)).isZero()
  }

  @Test
  fun `asks for no frame once the blink is over`() {
    assertThat(versionsApart(at = 500)).isZero()
  }
}
