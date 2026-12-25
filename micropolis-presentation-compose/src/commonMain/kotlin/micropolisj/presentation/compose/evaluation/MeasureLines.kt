package micropolisj.presentation.compose.evaluation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

private val TREND_ARROW_SIZE = 12.dp

/**
 * A measure as a line shows it.
 *
 * @param trend the word for how it moved
 * @param direction where the value went: above 0 up, below 0 down, 0 nowhere
 */
internal data class MeasureLine(
  val name: String,
  val value: String,
  val trend: String,
  val direction: Int,
)

/**
 * The measures, each with name, value and the word for its trend, and an arrow for where the value
 * went; value and trend move below the name where there is no room beside it.
 */
@Composable
internal fun MeasureLines(lines: List<MeasureLine>) {
  Column(Modifier.fillMaxWidth()) { lines.forEach { MeasureEntry(it) } }
}

@Composable
private fun MeasureEntry(line: MeasureLine) {
  val color = MaterialTheme.colorScheme.onSurface
  // a screen reader reads name, value and trend as one
  FlowRow(
    Modifier.fillMaxWidth().testTag("measure.row").semantics(mergeDescendants = true) {},
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    itemVerticalAlignment = Alignment.CenterVertically,
  ) {
    Text(line.name, Modifier.weight(1f), style = MicropolisTheme.type.caption)
    Row(
      horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(line.value, style = MicropolisTheme.type.value)
      Text(line.trend, style = MicropolisTheme.type.caption)
      // the room of the arrow stays without one, so that the words of the rows line up
      Canvas(Modifier.size(TREND_ARROW_SIZE)) {
        if (line.direction != 0) {
          drawArrow(color, up = line.direction > 0)
        }
      }
    }
  }
}

/** The small link that opens the choice of the measures. */
@Composable
internal fun MeasureLink(text: String, onClick: () -> Unit) {
  TextButton(
    clicking(onClick),
    Modifier.focusRing(),
    contentPadding = PaddingValues(horizontal = MicropolisTheme.spacing.xs),
  ) {
    Text(text, color = MaterialTheme.colorScheme.primary, style = MicropolisTheme.type.caption)
  }
}
