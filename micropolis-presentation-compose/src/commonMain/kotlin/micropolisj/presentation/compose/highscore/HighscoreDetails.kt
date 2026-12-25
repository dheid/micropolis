package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.SecondaryButton
import micropolisj.presentation.compose.theme.MicropolisTheme

/** The story of the marked result on a card: its facts, aids, course and what can be done. */
@Composable
internal fun HighscoreDetails(
  state: HighscoreDetailsState,
  onRemove: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  val shape = MicropolisTheme.shapes.surface
  Column(
    modifier
      .background(scheme.surfaceContainerLowest, shape)
      .border(MicropolisTheme.sizes.divider, scheme.outlineVariant, shape)
      .padding(MicropolisTheme.spacing.m),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
  ) {
    Text(state.city, Modifier.semantics { heading() }, style = MicropolisTheme.type.heading)
    Facts(state.rows)
    Column {
      Text(state.aidsHeading, style = MicropolisTheme.type.section)
      state.aids.forEach { Text(it, style = MicropolisTheme.type.body) }
    }
    state.chart?.let { HighscoreChart(it) }
    // wraps, so that another button finds room beside this one
    FlowRow(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
      SecondaryButton(DialogAction(state.remove, destructive = true, onClick = onRemove))
    }
  }
}

/** One line for each fact, which a screen reader reads as one. */
@Composable
private fun Facts(rows: List<HighscoreDetailState>) {
  Column {
    rows.forEach { row ->
      Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
      ) {
        Text(
          row.label,
          Modifier.weight(1f),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          style = MicropolisTheme.type.body,
        )
        Text(row.value, textAlign = TextAlign.End, style = MicropolisTheme.type.value)
      }
    }
  }
}
