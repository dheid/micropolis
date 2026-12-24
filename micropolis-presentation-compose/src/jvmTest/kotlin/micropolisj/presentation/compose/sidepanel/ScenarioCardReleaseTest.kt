package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.client.scenario.ScenarioCardDisplay
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** What the card of the scenario holds on to. */
@OptIn(ExperimentalTestApi::class)
class ScenarioCardReleaseTest {
  private val city = City(Random(1))
  // the window keeps one for all its cities, so it must not hold on to a replaced one
  private val display = ScenarioCardDisplay()

  private fun shownCity(): Pair<ShownCity, ReleaseProbe> {
    val harness = ScenarioCardHarness(display = display)
    return harness.shown() to ReleaseProbe(harness.city)
  }

  @Test
  fun releasesTheReplacedCity() = runComposeUiTest {
    var shown by mutableStateOf<ShownCity?>(null)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        SidePanelScreen(
          SidePanelState(),
          MiniMapModel(city.mapSource, FakeViewport()),
          MessageLog(),
          shown,
          PlaceShower(MiniMapModel(city.mapSource, FakeViewport())),
        )
      }
    }
    // no local of the test holds the first city, only what the panel is given
    val probe = runOnIdle {
      val (first, firstCity) = shownCity()
      shown = first
      firstCity
    }
    waitForIdle()

    runOnIdle { shown = shownCity().first }
    waitForIdle()

    assertThat(probe.isReleased).isTrue()
  }
}
