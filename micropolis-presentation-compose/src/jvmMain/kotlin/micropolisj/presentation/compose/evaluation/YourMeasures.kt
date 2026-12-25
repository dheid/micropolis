package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import micropolisj.presentation.client.evaluation.MeasureRow
import micropolisj.presentation.client.evaluation.MeasureSection
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState

/**
 * The measures the player chose, at the top of the evaluation, and the link that chooses them; with
 * nothing chosen there is only the link.
 */
@Composable
internal fun YourMeasures(measures: ShownMeasures) {
  val rows by rememberModelState(measures.section, { it.rows() }, ::listenTo)
  if (rows.isNotEmpty()) {
    Heading(guiText("measures.heading"))
    MeasureLines(rows.map { line(it) })
  }
  MeasureLink(guiText("measures.choose"), measures.choose)
}

@Composable
private fun line(row: MeasureRow) =
  MeasureLine(
    guiText("measures.name.${row.measure().name}"),
    row.value(),
    guiText("measures.trend.${row.trend().name}"),
    row.direction(),
  )

internal fun listenTo(section: MeasureSection, changed: () -> Unit): () -> Unit {
  val detach = section.subscribe { changed() }
  return { detach.run() }
}
