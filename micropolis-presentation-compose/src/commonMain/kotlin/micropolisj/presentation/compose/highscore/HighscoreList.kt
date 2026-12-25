package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.FormScrollbar
import micropolisj.presentation.compose.sound.clickingWith
import micropolisj.presentation.compose.theme.MicropolisTheme

// between the rows and the edge, where the scroll bar stands
private val SCROLLBAR_ROOM = 8.dp

/**
 * The table of the results, always [visibleRows] high, so that nothing moves when another list is
 * chosen; a longer one scrolls and opens at the marked row. It is one stop of the Tab key, at the
 * marked row; the arrow keys, Home and End move the mark, and the focus follows it. With [follows]
 * the window scrolls to the marked row too.
 */
@Composable
internal fun HighscoreList(
  texts: HighscoreTexts,
  rows: List<HighscoreRowState>,
  selected: Int,
  questionsAnswered: Int,
  onSelect: (Int) -> Unit,
  visibleRows: Int,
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
  Column(
    Modifier.fillMaxWidth()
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
    Headings(texts, columns)
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    ScrollingRows(ROW_HEIGHT * visibleRows, rows) { onMarkedPlaced ->
      rows.forEachIndexed { index, row ->
        HighscoreLine(
          row,
          texts.thisCity,
          columns,
          selected = index == selected,
          requesters[index],
          follows,
          onMarkedPlaced,
        ) {
          select(index)
        }
      }
    }
  }
}

/**
 * The rows in a part of the window of its own, [height] high, which scrolls to the marked row. The
 * [rows] are given what to tell the place of that row, from the top of the first one.
 */
@Composable
private fun ScrollingRows(
  height: Dp,
  list: List<HighscoreRowState>,
  rows: @Composable (onMarkedPlaced: (IntRange) -> Unit) -> Unit,
) {
  val scroll = remember(list.size) { ScrollState(0) }
  var marked by remember(scroll) { mutableStateOf<IntRange?>(null) }
  var opened by remember(scroll) { mutableStateOf(false) }
  val view = scroll.viewportSize
  LaunchedEffect(marked, view) {
    marked?.let {
      scroll.scrollTo(scrolledTo(it, scroll.value.takeIf { opened }, view))
      opened = true
    }
  }
  Box(Modifier.fillMaxWidth().height(height)) {
    Column(Modifier.fillMaxWidth().verticalScroll(scroll).padding(end = SCROLLBAR_ROOM)) {
      rows { marked = it }
    }
    if (scroll.canScrollForward || scroll.canScrollBackward) {
      FormScrollbar(scroll, Modifier.matchParentSize(), Alignment.CenterEnd)
    }
  }
}

/**
 * Where a list [view] high that is scrolled to [now] has the [marked] row in sight: as little
 * further as it takes, or with the row in the middle if it was far away or the list just opens and
 * is not scrolled to anywhere yet.
 */
internal fun scrolledTo(marked: IntRange, now: Int?, view: Int): Int {
  val height = marked.last - marked.first
  val middle = maxOf(0, marked.first - (view - height) / 2)
  if (now == null) return middle
  val above = now - marked.first
  val below = marked.last - (now + view)
  return when {
    above <= 0 && below <= 0 -> now
    maxOf(above, below) > height -> middle
    above > 0 -> marked.first
    else -> marked.last - view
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
      .padding(end = SCROLLBAR_ROOM)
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
    if (columns.online > 0.dp)
      Text(texts.online, Modifier.width(columns.online), color, style = style)
    Text(texts.date, Modifier.width(columns.date), color, style = style, textAlign = TextAlign.End)
  }
}
