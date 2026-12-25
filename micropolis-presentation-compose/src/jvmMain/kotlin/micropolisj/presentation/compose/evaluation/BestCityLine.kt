package micropolisj.presentation.compose.evaluation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import micropolisj.presentation.client.bestcity.BestCityRow
import micropolisj.presentation.client.bestcity.Lead
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * How the city compares with the best one of its age, as [row] says, read out as one sentence;
 * nothing while there is no row.
 */
@Composable
internal fun BestCityLine(row: BestCityRow) {
  val lead by rememberModelState(row, { it.lead().orElse(null) }, ::listenTo)
  lead?.let { BestCityText(it) }
}

@Composable
private fun BestCityText(lead: Lead) {
  val label = guiText("highscore.lead.label")
  val text = lead.text()
  Column(
    Modifier.fillMaxWidth().testTag("evaluation.bestCity").clearAndSetSemantics {
      contentDescription = "$label: $text"
    }
  ) {
    Text(label, style = MicropolisTheme.type.caption)
    Text(text, style = MicropolisTheme.type.value)
  }
}

private fun listenTo(row: BestCityRow, changed: () -> Unit): () -> Unit {
  val detach = row.subscribe { changed() }
  return { detach.run() }
}
