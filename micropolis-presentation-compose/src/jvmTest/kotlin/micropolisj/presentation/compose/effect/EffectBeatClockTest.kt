package micropolisj.presentation.compose.effect

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val FRAME_MILLIS = 16L
private const val FRAMES = 125
private const val PERIOD_MILLIS = 60_000

/** The clocks of the effects tick on one grid, so that they share their frames. */
@OptIn(ExperimentalTestApi::class)
class EffectBeatClockTest {
  @Test
  fun `causes no more update frames with several clocks than with the fastest`() =
    runComposeUiTest {
      mainClock.autoAdvance = false
      val rates = listOf(20, 10, 4)
      val started = rates.map { mutableStateOf(false) }
      val clocks = mutableListOf<State<Int>>()
      setContent {
        clocks.clear()
        rates.forEachIndexed { index, rate ->
          clocks.add(rememberLoopClock({ started[index].value }, true, false, rate, PERIOD_MILLIS))
        }
      }
      // each starts at another time, as when its effect comes into view
      started.forEach {
        it.value = true
        mainClock.advanceTimeBy(FRAME_MILLIS)
      }
      var last = clocks.map { it.value }
      val changes = IntArray(rates.size)
      var updateFrames = 0

      repeat(FRAMES) {
        mainClock.advanceTimeBy(FRAME_MILLIS)
        val now = clocks.map { it.value }
        now.indices.filter { now[it] != last[it] }.forEach { changes[it]++ }
        if (now != last) updateFrames++
        last = now
      }

      assertThat(updateFrames).isLessThanOrEqualTo(changes.max())
    }
}
