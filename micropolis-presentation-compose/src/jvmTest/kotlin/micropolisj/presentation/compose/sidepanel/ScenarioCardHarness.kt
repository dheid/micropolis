package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import java.util.Locale
import java.util.Optional
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.scenario.CityStanding
import micropolisj.gameplay.scenario.Scenario
import micropolisj.gameplay.scenario.ScenarioProgress
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.client.scenario.ScenarioCardBoard
import micropolisj.presentation.client.scenario.ScenarioCardDisplay
import micropolisj.presentation.client.scenario.ScenarioCardModel
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.presentation.compose.setContentInSidePanelSize

private const val THREE_YEARS = 144

/** A modern city that plays the scenario of Detroit, three years before it is judged. */
@OptIn(ExperimentalTestApi::class)
internal class ScenarioCardHarness(
  var scenario: Optional<ScenarioProgress> =
    Optional.of(Scenario.DETROIT.start().withDeadlineWeeks(THREE_YEARS)),
  var standing: CityStanding = CityStanding(2, 400, 10, 120),
  val display: ScenarioCardDisplay = ScenarioCardDisplay(),
) {
  val city = City(Random(1)).apply { settings.setMode(GameMode.MODERN) }
  val board =
    ScenarioCardBoard(
      ScenarioCardModel({ scenario }, { standing }, { 30_000 }, city.cityEvents),
      { city.settings.options.mode() },
      display,
    )

  fun shown() =
    ShownCity(
      EvaluationModel(city.evaluation) { city.settings.options.gameLevel() },
      city.cityEvents,
      scenario = board,
    )

  fun show(test: ComposeUiTest, theme: InterfaceTheme = InterfaceTheme.LIGHT) {
    val shown = shown()
    test.setContentInSidePanelSize {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MicropolisTheme(theme) {
          SidePanelScreen(
            SidePanelState(),
            MiniMapModel(city.mapSource, FakeViewport()),
            MessageLog(),
            shown,
            PlaceShower(MiniMapModel(city.mapSource, FakeViewport())),
          )
        }
      }
    }
  }
}
