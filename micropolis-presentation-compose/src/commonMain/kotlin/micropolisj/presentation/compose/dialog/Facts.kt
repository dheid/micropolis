package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

// room for a label and its value in the languages with the longest words
private val COLUMN_WIDTH = 160.dp

/**
 * Something known about a city or a result.
 *
 * @property label what it is
 * @property value what it was
 */
public class Fact(public val label: String, public val value: String)

/**
 * The [facts] in up to [columns] columns, as many as there is room for, one below the other in each
 * column; a screen reader reads each as one.
 */
@Composable
internal fun Facts(facts: List<Fact>, columns: Int, modifier: Modifier = Modifier) {
  if (facts.isEmpty()) return
  BoxWithConstraints(modifier.fillMaxWidth()) {
    val room = (maxWidth / COLUMN_WIDTH).toInt().coerceIn(1, columns)
    val rows = (facts.size + room - 1) / room
    Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
      facts.chunked(rows).forEach { column ->
        Column(Modifier.weight(1f)) { column.forEach { FactLine(it) } }
      }
    }
  }
}

@Composable
private fun FactLine(fact: Fact) {
  Row(
    Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(
      fact.label,
      Modifier.weight(1f),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      style = MicropolisTheme.type.body,
    )
    Text(fact.value, textAlign = TextAlign.End, style = MicropolisTheme.type.value)
  }
}
