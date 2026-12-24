package micropolisj.presentation.compose.goal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import micropolisj.presentation.client.goal.GoalBoard
import micropolisj.presentation.client.goal.GoalRow
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

/** The rows of the chosen goals of [board], read anew after each evaluation and each choice. */
@Composable
internal fun rememberGoalRows(board: GoalBoard): State<List<GoalRow>> =
  rememberModelState(board, { it.rows() }, ::listenTo)

/** The chosen goals, one per row: the name, and at the end how far the city is, in words. */
@Composable
internal fun GoalList(rows: List<GoalRow>) {
  Column(Modifier.fillMaxWidth().testTag("goals")) { rows.forEach { ChosenGoal(it) } }
}

@Composable
private fun ChosenGoal(row: GoalRow) {
  // a screen reader reads the name and the state as one
  Row(
    Modifier.fillMaxWidth()
      .semantics(mergeDescendants = true) {}
      .padding(MicropolisTheme.spacing.xs),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(row.name(), Modifier.weight(1f))
    Text(row.state(), color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

internal fun listenTo(board: GoalBoard, changed: () -> Unit): () -> Unit {
  val detach = board.subscribe { changed() }
  return { detach.run() }
}
