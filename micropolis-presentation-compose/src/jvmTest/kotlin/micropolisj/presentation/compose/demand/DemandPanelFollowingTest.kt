package micropolisj.presentation.compose.demand

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.gameplay.view.DemandBrake
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The open explanation shows what the city is, not what it was. */
@OptIn(ExperimentalTestApi::class)
class DemandPanelFollowingTest {
  private val demand = jobless()

  @Test
  fun followsTheNextUpdateOfTheDemand() = runComposeUiTest {
    setContent { ShownGauge(demand) }
    gauge().requestFocus()

    demand.residentialBrake = DemandBrake.RECOVERING
    demand.change(-300)

    panel().assertTextContains("Residential: -3. The demand is recovering.", substring = true)
  }

  @Test
  fun closesWhenTheCitySwitchesToTheClassicMode() = runComposeUiTest {
    setContent { ShownGauge(demand) }
    gauge().requestFocus()

    demand.changeMode(false)

    panel().assertDoesNotExist()
  }

  @Test
  fun followsTheLanguage() = runComposeUiTest {
    val locale = mutableStateOf(Locale.ENGLISH)
    setContent { ShownGauge(demand, locale.value) }
    gauge().requestFocus()

    locale.value = Locale.GERMAN
    waitForIdle()

    panel().assertTextContains("Wenig Arbeitsplätze", substring = true)
  }

  @Test
  fun showsTheNewCity() = runComposeUiTest {
    val city = mutableStateOf(demand)
    setContent { ShownGauge(city.value) }
    gauge().requestFocus()

    city.value = FixedDemand(0, -200, 0).apply { residentialBrake = DemandBrake.HIGH_TAXES }
    waitForIdle()

    panel().assertTextContains("High taxes", substring = true)
  }

  @Test
  fun releasesTheReplacedCity() = runComposeUiTest {
    val city = mutableStateOf<FixedDemand?>(jobless())
    setContent { city.value?.let { ShownGauge(it) } }
    gauge().requestFocus()
    val probe = ReleaseProbe(checkNotNull(city.value))

    city.value = jobless()
    waitForIdle()

    assertThat(probe.isReleased).isTrue()
  }

  @Test
  fun leavesEscapeToTheWindowWhenNothingIsOpen() = runComposeUiTest {
    val unused = mutableListOf<Key>()
    setContent { EscapeListener(unused) { ShownGauge(demand) } }
    gauge().requestFocus()
    gauge().performKeyInput { pressKey(Key.Escape) }

    gauge().performKeyInput { pressKey(Key.Escape) }

    assertThat(unused).hasSize(1)
  }
}
