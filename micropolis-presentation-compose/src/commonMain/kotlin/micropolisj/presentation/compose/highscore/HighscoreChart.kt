package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

private val CHART_HEIGHT = 150.dp

/**
 * The points of each year of a result, solid and thick, and of the best of its board, thinner and
 * dashed, so that both are told apart without color. Each line is named at its end, and the
 * sentences below say the same.
 */
@Composable
internal fun HighscoreChart(state: HighscoreChartState) {
  val measurer = rememberTextMeasurer()
  val density = LocalDensity.current
  val text = MicropolisTheme.type.body.copy(color = MaterialTheme.colorScheme.onSurface)
  val muted = MicropolisTheme.type.caption
  val colors =
    ChartColors(
      own = MaterialTheme.colorScheme.primary,
      best = MaterialTheme.colorScheme.onSurface,
      grid = MaterialTheme.colorScheme.outlineVariant,
    )
  val labels =
    ChartLabels(
      own = measurer.measure(state.ownName, text),
      best = if (state.best.isEmpty()) null else measurer.measure(state.bestName, text),
      top = measurer.measure(state.top, muted),
    )
  val gutter = with(density) { labels.gutter(this).toDp() }
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
    Text(state.title, style = MicropolisTheme.type.section)
    Canvas(Modifier.fillMaxWidth().height(CHART_HEIGHT)) {
      drawText(labels.top)
      drawCourses(state, labels, colors)
    }
    Row(Modifier.fillMaxWidth().padding(end = gutter)) {
      // a course of one year has one point, at the end of the lines
      val first = if (state.firstYear == state.lastYear) "" else state.firstYear
      Text(first, Modifier.weight(1f), style = muted)
      Text(state.lastYear, style = muted)
    }
    Column { state.sentences.forEach { Text(it, style = MicropolisTheme.type.body) } }
  }
}
