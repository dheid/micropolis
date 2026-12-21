package micropolisj.presentation.compose.effect

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.client.particle.ParticleSource
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The particles move only while the layer is told to run, and are drawn either way. */
@OptIn(ExperimentalTestApi::class)
class ParticleLayerTest {
  private val field = fallingField()
  private val start = field.positions()

  private fun ComposeUiTest.runForASecond(shown: ParticleSource?, running: Boolean) {
    mainClock.autoAdvance = false
    setContent { ParticleLayer(shown, running, 16) }
    mainClock.advanceTimeBy(1000)
  }

  @Test
  fun movesTheDotsWhileRunning() = runComposeUiTest {
    runForASecond(field, running = true)

    assertThat(field.positions()).isNotEqualTo(start)
  }

  @Test
  fun leavesTheDotsWhileNotRunning() = runComposeUiTest {
    runForASecond(field, running = false)

    assertThat(field.positions()).isEqualTo(start)
  }

  @Test
  fun reportsTheTimeOfEveryFrameWhileTheDotsMove() = runComposeUiTest {
    val frames = mutableListOf<Long>()
    mainClock.autoAdvance = false
    setContent { ParticleLayer(field, true, 16, onFrame = { frames.add(it) }) }

    mainClock.advanceTimeBy(1000)

    assertThat(frames).hasSizeGreaterThan(30).isSorted()
  }

  @Test
  fun reportsNoFrameWhileNotRunning() = runComposeUiTest {
    val frames = mutableListOf<Long>()
    mainClock.autoAdvance = false
    setContent { ParticleLayer(field, false, 16, onFrame = { frames.add(it) }) }

    mainClock.advanceTimeBy(1000)

    assertThat(frames).isEmpty()
  }

  @Test
  fun reportsNoFrameFromASettledSource() = runComposeUiTest {
    val frames = mutableListOf<Long>()
    mainClock.autoAdvance = false
    setContent { ParticleLayer(RestingSource(), true, 16, onFrame = { frames.add(it) }) }

    mainClock.advanceTimeBy(1000)

    assertThat(frames).isEmpty()
  }

  @Test
  fun drawsTheDots() = runComposeUiTest {
    runForASecond(field, running = false)

    val pixels = onRoot().captureToImage().toPixelMap()

    assertThat(pixels.buffer.map { it }).contains(DOT_COLOR)
  }

  @Test
  fun comesToRestWithoutAField() = runComposeUiTest {
    setContent { ParticleLayer(null, true, 16) }

    waitForIdle()

    assertThat(onRoot().captureToImage().toPixelMap().buffer.map { it }).doesNotContain(DOT_COLOR)
  }

  @Test
  fun asksForNoFrameFromASettledSource() = runComposeUiTest {
    val resting = RestingSource()

    runForASecond(resting, running = true)

    assertThat(resting.advances).isEqualTo(0)
  }

  @Test
  fun stopsAskingForFramesOnceTheSourceSettles() = runComposeUiTest {
    val fading = FadingSource(settlesAfterAdvances = 3)

    runForASecond(fading, running = true)

    assertThat(fading.advances).isEqualTo(3)
  }

  @Test
  fun asksForNoFrameBeforeTheDueTimeOfASettledSource() = runComposeUiTest {
    val due = DueSource(5000)

    mainClock.autoAdvance = false
    setContent { ParticleLayer(due, true, 16, nowMillis = { mainClock.currentTime }) }
    mainClock.advanceTimeBy(4000)

    assertThat(due.isFired).isFalse()
  }

  @Test
  fun movesTheSourceOnWhenItsDueTimeHasPassed() = runComposeUiTest {
    val due = DueSource(5000)

    mainClock.autoAdvance = false
    setContent { ParticleLayer(due, true, 16, nowMillis = { mainClock.currentTime }) }
    mainClock.advanceTimeBy(6000)

    assertThat(due.isFired).isTrue()
  }

  @Test
  fun keepsTheTimeThatPassedWhenTheLayerIsWokenInTheMeantime() = runComposeUiTest {
    val due = DueSource(5000)
    val wake = mutableIntStateOf(0)

    mainClock.autoAdvance = false
    setContent {
      ParticleLayer(due, true, 16, wake = wake.intValue, nowMillis = { mainClock.currentTime })
    }
    mainClock.advanceTimeBy(3000)
    wake.intValue++
    mainClock.advanceTimeBy(3000)

    assertThat(due.isFired).isTrue()
  }
}
