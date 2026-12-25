package micropolisj.presentation.compose.highscore

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

// the word of a refused result gives the reason, which wraps
private val WIDEST_ONLINE = 180.dp

/** The widths of the columns that are as wide as their widest text; the city takes the rest. */
internal class HighscoreColumns(
  val rank: Dp,
  val value: Dp,
  /** Zero for a list that has no such column. */
  val online: Dp,
  val date: Dp,
)

@Composable
internal fun highscoreColumns(
  texts: HighscoreTexts,
  rows: List<HighscoreRowState>,
): HighscoreColumns {
  val measurer = rememberTextMeasurer()
  val density = LocalDensity.current
  val heading = MicropolisTheme.type.label
  val cell = MicropolisTheme.type.value
  val strong = cell.copy(fontWeight = FontWeight.Bold)
  return remember(texts, rows, density, heading, cell) {
    fun widest(title: String, values: List<String>, style: TextStyle): Dp {
      val widths =
        values.map { measurer.measure(it, style).size.width } +
          measurer.measure(title, heading).size.width
      return with(density) { widths.max().toDp() }
    }
    HighscoreColumns(
      widest(texts.rank, rows.map { it.rank }, cell),
      widest(texts.value, rows.map { it.value }, strong),
      if (texts.online.isEmpty() || rows.all { it.online.isEmpty() }) 0.dp
      else minOf(WIDEST_ONLINE, widest(texts.online, rows.map { it.online }, cell)),
      widest(texts.date, rows.map { it.date }, cell),
    )
  }
}
