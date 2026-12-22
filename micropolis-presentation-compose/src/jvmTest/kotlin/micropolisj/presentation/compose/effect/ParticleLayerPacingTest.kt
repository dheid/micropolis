package micropolisj.presentation.compose.effect

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SECOND = 1000L
private const val NANOS_PER_MILLI = 1_000_000L

/** A frame of the virtual clock takes 16 ms. */
private const val FRAME_MILLIS = 16L

/** Once the speed of the computer is known the particles ask only for the frames of their beat. */
@OptIn(ExperimentalTestApi::class)
class ParticleLayerPacingTest {
  private val field = fallingField()

  /** The time of each frame the layer drew, and null where it went to sleep. */
  private val reports = mutableListOf<Long?>()

  private fun ComposeUiTest.run() {
    mainClock.autoAdvance = false
    setContent {
      ParticleLayer(field, true, 16, onFrame = { reports.add(it) }, onRest = { reports.add(null) })
    }
    mainClock.advanceTimeBy(3 * SECOND)
  }

  @Test
  fun `asks for hardly more than twenty frames a second`() = runComposeUiTest {
    run()
    val before = reports.count { it != null }

    mainClock.advanceTimeBy(SECOND)

    assertThat(reports.count { it != null } - before).isBetween(18, 22)
  }

  @Test
  fun `never reports two frames with a sleep between them as following each other`() =
    runComposeUiTest {
      run()

      assertThat(
          reports.zipWithNext().mapNotNull { (first, second) ->
            if (first == null || second == null) null else (second - first) / NANOS_PER_MILLI
          }
        )
        .isNotEmpty()
        .containsOnly(FRAME_MILLIS)
    }
}
