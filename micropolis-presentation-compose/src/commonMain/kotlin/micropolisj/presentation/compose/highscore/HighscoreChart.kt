package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

// with the line of the years as high as four facts beside it
private val CHART_HEIGHT = 72.dp

private val SWATCH_WIDTH = 20.dp

/**
 * The points of each year of a result, solid and thick, and of the best of its board, thinner and
 * dashed, so that both are told apart without color; the dashed one is named between the years. A
 * screen reader hears the sentences that say the same.
 */
@Composable
internal fun HighscoreChart(state: HighscoreChartState, modifier: Modifier = Modifier) {
  val colors =
    ChartColors(
      own = MaterialTheme.colorScheme.primary,
      best = MaterialTheme.colorScheme.onSurface,
      grid = MaterialTheme.colorScheme.outlineVariant,
    )
  Column(
    modifier.clearAndSetSemantics {
      contentDescription = (listOf(state.title + ".") + state.sentences).joinToString(" ")
    }
  ) {
    Canvas(Modifier.fillMaxWidth().height(CHART_HEIGHT)) { drawCourses(state, colors) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      val muted = MicropolisTheme.type.caption
      // a course of one year has one point, at the end of the lines
      Text(if (state.firstYear == state.lastYear) "" else state.firstYear, style = muted)
      if (state.best.isNotEmpty()) BestName(state.bestName, colors)
      Text(state.lastYear, style = muted)
    }
  }
}

/** The name of the dashed line behind a piece of it. */
@Composable
private fun BestName(name: String, colors: ChartColors) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Canvas(Modifier.size(SWATCH_WIDTH, MicropolisTheme.sizes.smallIcon)) {
      drawBestSwatch(colors)
    }
    Text(name, style = MicropolisTheme.type.caption)
  }
}
