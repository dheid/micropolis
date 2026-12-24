package micropolisj.presentation.compose.goal

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Optional
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.goal.CityGoal
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.goal.GoalBoard
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.presentation.compose.sidepanel.SIDE_PANEL_WIDTH
import micropolisj.presentation.compose.sidepanel.ShownCity
import micropolisj.presentation.compose.sidepanel.SidePanelScreen

/** A modern city whose goals a test shows in the dialog and, beside it, in the side panel. */
@OptIn(ExperimentalTestApi::class)
internal class GoalsHarness(private val theme: InterfaceTheme = InterfaceTheme.LIGHT) {
  val city = City(Random(1)).apply { settings.setMode(GameMode.MODERN) }
  val goals = city.settings.goals
  var closed = 0
  private val board = GoalBoard(city.settings, { Optional.empty() }, city.cityEvents)
  private val shown =
    ShownCity(
      EvaluationModel(city.evaluation) { city.settings.options.gameLevel() },
      city.cityEvents,
      city.history.chronicle,
      board,
    )

  fun show(test: ComposeUiTest) = test.setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MicropolisTheme(theme) {
        Row {
          Box(Modifier.width(DIALOG_ROOM.dp)) {
            GoalsContent(board, ::switch, onClose = { closed++ })
          }
          Box(Modifier.size(SIDE_PANEL_WIDTH.dp, PANEL_HEIGHT.dp)) { Panel() }
        }
      }
    }
  }

  @Composable
  private fun Panel() =
    SidePanelScreen(
      SidePanelState(),
      MiniMapModel(city.mapSource, FakeViewport()),
      MessageLog(),
      shown,
      PlaceShower(MiniMapModel(city.mapSource, FakeViewport())),
    )

  private fun switch(goal: CityGoal, chosen: Boolean) =
    if (chosen) goals.choose(goal) else goals.drop(goal)

  private companion object {
    const val DIALOG_ROOM = 560
    const val PANEL_HEIGHT = 1000
  }
}

/** The check box of the goal called [name]. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.checkBox(name: String): SemanticsNodeInteraction =
  onNode(isToggleable() and hasText(name))

/** The row of the goal called [name] in the card of the side panel. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.cardRow(name: String): SemanticsNodeInteraction =
  onNode(hasText(name) and hasAnyAncestor(hasTestTag("goals")))
