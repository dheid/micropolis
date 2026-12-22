package micropolisj.presentation.compose.effect

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.client.map.MapView
import micropolisj.presentation.compose.map.changingRoadCity
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SECOND = 1000L
private const val HEAVY = 240

/** The traffic asks for frames only while there is something to move. */
@OptIn(ExperimentalTestApi::class)
class TrafficPacingTest {
  private val traffic = mutableIntStateOf(0)
  private val city = changingRoadCity { traffic.intValue }
  private val view = MapView(city.tiles().width, city.tiles().height, 16).apply { resize(400, 200) }
  private var frames = 0

  private fun ComposeUiTest.show() {
    mainClock.autoAdvance = false
    setContent {
      rememberTraffic(city, view, true, { traffic.intValue }, { frames++ })
    }
    mainClock.advanceTimeBy(SECOND)
  }

  @Test
  fun `asks for no frame without traffic`() = runComposeUiTest {
    show()

    assertThat(frames).isZero()
  }

  @Test
  fun `asks for hardly more than twenty frames a second`() = runComposeUiTest {
    traffic.intValue = HEAVY
    show()

    assertThat(frames).isBetween(18, 22)
  }

  @Test
  fun `drives again when the traffic arrives`() = runComposeUiTest {
    show()

    traffic.intValue = HEAVY
    mainClock.advanceTimeBy(SECOND)

    assertThat(frames).isGreaterThan(0)
  }
}
