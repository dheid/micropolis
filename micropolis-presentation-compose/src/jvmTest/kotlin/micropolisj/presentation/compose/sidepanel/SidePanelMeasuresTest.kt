package micropolisj.presentation.compose.sidepanel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Optional
import java.util.Random
import java.util.concurrent.CompletionStage
import java.util.function.Supplier
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.bestcity.Lead
import micropolisj.presentation.client.evaluation.ChosenMeasures
import micropolisj.presentation.client.evaluation.CityMeasure
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.evaluation.MeasuredCity
import micropolisj.presentation.client.goal.GoalBoard
import micropolisj.presentation.client.layout.WindowViews
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.scenario.ScenarioCardBoard
import micropolisj.presentation.client.setting.FakePreferenceStore
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.evaluation.PlayerMeasures
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The measures that the side panel shows of the cities it is given. */
@OptIn(ExperimentalTestApi::class)
class SidePanelMeasuresTest {
  private val host = DialogHost()
  private val chosen = ChosenMeasures(FakePreferenceStore())
  private val started = City(Random(9))
  private var city = City(Random(1))
  private val panel =
    SidePanel(
      WindowViews(started.mapSource, FakeViewport()),
      MessageLog(),
      NotificationBoard(started.mapSource, { false }, { GameMode.CLASSIC }),
      InterfaceTheme.LIGHT,
      1f,
      PlayerMeasures(chosen, host) { question: Supplier<CompletionStage<Unit>> -> question.get() },
    )

  private fun give(city: City) =
    panel.setCity(
      EvaluationModel(city.evaluation) { 0 },
      city.cityEvents,
      city.history.chronicle,
      GoalBoard(city.settings, { Optional.empty() }, city.cityEvents),
      ScenarioCardBoard.forCity(
        city.evaluation,
        city.cityEvents,
        { GameMode.CLASSIC },
        panel.scenarioCard,
      ),
      MeasuredCity(
        city.simulation.time(),
        city.evaluation,
        city.evaluation.averages,
        city.budget,
        city.cityEvents,
      ),
    )

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Box(Modifier.size(340.dp, 2000.dp)) { panel.Content(GraphicsSet.classic()) }
    }
  }

  @Test
  fun theLinkOpensTheDialogOfTheChoice() = runComposeUiTest {
    give(city)
    show()

    onNodeWithText("Choose What Matters to You…").performClick()

    assertThat(host.dialogs()).hasSize(1)
  }

  @Test
  fun showsTheComparisonWithTheBestCityInTheEvaluation() = runComposeUiTest {
    give(city)
    show()

    runOnIdle { panel.bestCity.show(Optional.of(Lead(5))) }

    onNodeWithContentDescription("Compared with your best city: 5 points ahead").assertExists()
  }

  @Test
  fun releasesTheCityItShowedBefore() = runComposeUiTest {
    chosen.choose(CityMeasure.CRIME)
    val first = showAndProbe()

    runOnIdle { give(City(Random(2))) }
    waitForIdle()

    assertThat(first.isReleased).isTrue()
  }

  private fun ComposeUiTest.showAndProbe(): ReleaseProbe {
    give(city)
    show()
    waitForIdle()
    val probe = ReleaseProbe(city.cityMap)
    city = City(Random(3))
    return probe
  }
}
