package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

/** The height of a row whose texts need one line. */
internal val ROW_HEIGHT: Dp = 28.dp

private val ROW_SHAPE = RoundedCornerShape(6.dp)

// the bar at the side of a row of the city being played
private val OWN_BAR = 4.dp

// the tint of the marked row, light enough that its text keeps 4.5 : 1
private const val SELECTED_TINT = 0.12f

/**
 * One result, read by a screen reader as one sentence. A result of the city being played says so in
 * words and has a bar at its side, so that it does not rest on color.
 */
@Composable
internal fun HighscoreLine(
  row: HighscoreRowState,
  thisCity: String,
  columns: HighscoreColumns,
  selected: Boolean,
  focus: FocusRequester,
  follows: Boolean,
  onMarkedPlaced: (IntRange) -> Unit,
  onSelect: () -> Unit,
) {
  if (row.gap) {
    LeftOut(row.spoken)
    return
  }
  val scheme = MaterialTheme.colorScheme
  val view = remember { BringIntoViewRequester() }
  // a list that follows opens with the marked row in view, once the row has its place
  var place by remember { mutableStateOf<IntRange?>(null) }
  LaunchedEffect(selected, place, follows) {
    val here = place
    if (selected && here != null) {
      onMarkedPlaced(here)
      if (follows) view.bringIntoView()
    }
  }
  val bar = scheme.onSurface
  Row(
    Modifier.fillMaxWidth()
      .bringIntoViewRequester(view)
      .onPlaced {
        val top = it.positionInParent().y.roundToInt()
        place = top..top + it.size.height
      }
      .defaultMinSize(minHeight = ROW_HEIGHT)
      .focusRing()
      .background(
        if (selected) scheme.primary.copy(alpha = SELECTED_TINT) else Color.Transparent,
        ROW_SHAPE,
      )
      .border(
        MicropolisTheme.sizes.divider,
        if (selected) scheme.primary else Color.Transparent,
        ROW_SHAPE,
      )
      .drawBehind {
        if (row.thisCity) drawRect(bar, size = Size(OWN_BAR.toPx(), size.height))
      }
      .focusRequester(focus)
      .focusProperties { canFocus = selected }
      .semantics(mergeDescendants = true) { contentDescription = row.spoken }
      .selectable(selected, onClick = onSelect)
      .padding(horizontal = MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    val style = MicropolisTheme.type.value
    Text(row.rank, Modifier.width(columns.rank), style = style, textAlign = TextAlign.End)
    Text(
      row.value,
      Modifier.width(columns.value),
      style = style,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.End,
    )
    FlowRow(
      Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    ) {
      Text(row.city, Modifier.alignByBaseline(), style = style)
      if (row.thisCity && thisCity.isNotEmpty()) {
        Text(thisCity, Modifier.alignByBaseline(), style = MicropolisTheme.type.caption)
      }
      if (row.online.isNotEmpty() && columns.online == 0.dp) {
        Text(row.online, Modifier.alignByBaseline(), style = MicropolisTheme.type.caption)
      }
    }
    if (columns.online > 0.dp) Text(row.online, Modifier.width(columns.online), style = style)
    Text(row.date, Modifier.width(columns.date), style = style, textAlign = TextAlign.End)
  }
}

/** Where rows of a long list are left out, which a screen reader says in words. */
@Composable
private fun LeftOut(spoken: String) {
  Text(
    "⋯",
    Modifier.fillMaxWidth().height(ROW_HEIGHT).clearAndSetSemantics { contentDescription = spoken },
    textAlign = TextAlign.Center,
    style = MicropolisTheme.type.value,
  )
}
