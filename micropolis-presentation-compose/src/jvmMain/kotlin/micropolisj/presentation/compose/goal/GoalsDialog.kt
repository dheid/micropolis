package micropolisj.presentation.compose.goal

import java.util.concurrent.CompletionStage
import java.util.function.BiConsumer
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.goal.CityGoal
import micropolisj.presentation.client.goal.GoalBoard
import micropolisj.presentation.compose.askThemed
import micropolisj.presentation.compose.dialog.DialogHost

/**
 * Shows the dialog of the goals of [board]; [onSwitch] hears at once of each goal that the player
 * checks or unchecks.
 */
public fun showGoalsDialog(
  host: DialogHost,
  theme: InterfaceTheme,
  zoom: Float,
  board: GoalBoard,
  onSwitch: BiConsumer<CityGoal, Boolean>,
): CompletionStage<Unit> {
  return host.askThemed("goals.title", theme, zoom, Unit) { answer ->
    GoalsContent(board, onSwitch = onSwitch::accept, onClose = { answer(Unit) })
  }
}
