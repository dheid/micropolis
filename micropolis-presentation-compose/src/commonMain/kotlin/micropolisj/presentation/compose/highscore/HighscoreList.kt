package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.sound.clickingWith
import micropolisj.presentation.compose.theme.MicropolisTheme

// about eight rows, so that the choices above and the sentences below stay in view
private val LIST_HEIGHT = 320.dp

/**
 * The table of the results. It is one stop of the Tab key, at the marked row; the arrow keys, Home
 * and End move the mark, and the focus follows it. With [follows] the window scrolls to the marked
 * row.
 */
@Composable
internal fun HighscoreList(
  texts: HighscoreTexts,
  rows: List<HighscoreRowState>,
  selected: Int,
  questionsAnswered: Int,
  onSelect: (Int) -> Unit,
  follows: Boolean = true,
) {
  val columns = highscoreColumns(texts, rows)
  val requesters = remember(rows.size) { List(rows.size) { FocusRequester() } }
  var movedByKey by remember { mutableStateOf(false) }
  LaunchedEffect(selected) {
    if (movedByKey) requesters.getOrNull(selected)?.requestFocus()
    movedByKey = false
  }
  // the focus returns to the list after the question whether to remove a result
  LaunchedEffect(questionsAnswered) {
    if (questionsAnswered > 0) requesters.getOrNull(selected)?.requestFocus()
  }
  val select = clickingWith(onSelect)
  Column(Modifier.fillMaxWidth()) {
    Headings(texts, columns)
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Column(
      Modifier.heightIn(max = LIST_HEIGHT)
        .verticalScroll(rememberScrollState())
        .selectableGroup()
        .semantics { contentDescription = texts.list }
        .onPreviewKeyEvent { event ->
          val target = target(event.key, selected, rows)
          if (target != null && event.type == KeyEventType.KeyDown && target != selected) {
            movedByKey = true
            select(target)
          }
          target != null
        }
    ) {
      rows.forEachIndexed { index, row ->
        HighscoreLine(
          row,
          texts.thisCity,
          columns,
          selected = index == selected,
          requesters[index],
          follows,
        ) {
          select(index)
        }
      }
    }
  }
}

/** The row a key leads to from the row [selected], or null for any other key. */
private fun target(key: Key, selected: Int, rows: List<HighscoreRowState>): Int? {
  val marked = rows.indices.filterNot { rows[it].gap }
  return when (key) {
    Key.DirectionUp -> marked.lastOrNull { it < selected } ?: selected
    Key.DirectionDown -> marked.firstOrNull { it > selected } ?: selected
    Key.MoveHome -> marked.firstOrNull() ?: selected
    Key.MoveEnd -> marked.lastOrNull() ?: selected
    else -> null
  }
}

/** The names of the columns, which every row says itself to a screen reader. */
@Composable
private fun Headings(texts: HighscoreTexts, columns: HighscoreColumns) {
  val style = MicropolisTheme.type.label
  val color = MaterialTheme.colorScheme.onSurfaceVariant
  Row(
    Modifier.fillMaxWidth()
      .padding(horizontal = MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs)
      .padding(bottom = MicropolisTheme.spacing.xs)
      .clearAndSetSemantics {},
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
  ) {
    Text(texts.rank, Modifier.width(columns.rank), color, style = style, textAlign = TextAlign.End)
    Text(
      texts.value,
      Modifier.width(columns.value),
      color,
      style = style,
      textAlign = TextAlign.End,
    )
    Text(texts.city, Modifier.weight(1f), color, style = style)
    Text(texts.date, Modifier.width(columns.date), color, style = style, textAlign = TextAlign.End)
  }
}
