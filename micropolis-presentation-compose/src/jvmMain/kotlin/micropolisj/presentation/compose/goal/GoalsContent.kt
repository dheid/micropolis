package micropolisj.presentation.compose.goal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import micropolisj.gameplay.goal.CityGoal
import micropolisj.presentation.client.goal.GoalBoard
import micropolisj.presentation.client.goal.GoalChoice
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.sound.toggling
import micropolisj.presentation.compose.theme.MicropolisTheme

// room for a condition in two lines in every language
private val GOALS_WIDTH = 520.dp

/**
 * A check box for every goal of [board] with what it takes. [onSwitch] hears of each change at
 * once, so the only button closes the dialog.
 */
@Composable
internal fun GoalsContent(
  board: GoalBoard,
  onSwitch: (CityGoal, Boolean) -> Unit,
  onClose: () -> Unit,
) {
  val choices by rememberModelState(board, { it.choices() }, ::listenTo)
  DialogButtons(DialogAction(guiText("goals.close"), onClose), width = GOALS_WIDTH) {
    choices.forEach { choice -> Choice(choice) { chosen -> onSwitch(choice.goal(), chosen) } }
    Text(
      guiText("goals.note"),
      Modifier.padding(top = MicropolisTheme.spacing.m),
      style = MicropolisTheme.type.caption,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

/** The name and the condition are part of the check box, so that a screen reader reads them. */
@Composable
private fun Choice(choice: GoalChoice, onChange: (Boolean) -> Unit) {
  Row(
    Modifier.fillMaxWidth()
      .focusRing()
      .toggleable(choice.chosen(), role = Role.Checkbox, onValueChange = toggling(onChange))
      .padding(vertical = MicropolisTheme.spacing.s),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(choice.chosen(), onCheckedChange = null)
    Column(Modifier.weight(1f)) {
      Text(choice.name(), style = MicropolisTheme.type.label)
      Text(
        choice.condition(),
        style = MicropolisTheme.type.caption,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
