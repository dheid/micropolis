package micropolisj.presentation.compose.effect

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.client.particle.ParticleField
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The particles move only while the layer is told to run, and are drawn either way. */
@OptIn(ExperimentalTestApi::class)
class ParticleLayerTest {
  private val field = fallingField()
  private val start = field.positions()

  private fun ComposeUiTest.runForASecond(shown: ParticleField?, running: Boolean) {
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
}
