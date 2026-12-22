package micropolisj.presentation.compose.chronicle

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.foundation.map.CityLocation
import micropolisj.gameplay.CityListener
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.gameplay.event.Sound
import micropolisj.gameplay.statistics.Chronicle
import micropolisj.gameplay.statistics.ChronicleEntry
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.chronicle.ChronicleLine
import micropolisj.presentation.client.chronicle.ChronicleLines
import micropolisj.presentation.client.text.HousingWording
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.report.copyText
import micropolisj.presentation.compose.theme.MicropolisTheme

// wide enough for the month and year in every language, so that the texts form a column
private val DATE_WIDTH = 96.dp

/**
 * The moments of [chronicle], newest first, each with its date. It is one stop of the Tab key: the
 * arrows, Home and End select a moment and bring it into view, and Ctrl or Command with C hands its
 * text to [copy]. The text can be selected with the mouse as well. It follows what [events]
 * reports.
 */
@Composable
internal fun ChronicleScreen(
  chronicle: Chronicle,
  events: CityEventSource,
  housing: HousingWording,
  copy: (String) -> Unit = ::copyText,
) {
  val entries by rememberEntries(chronicle, events)
  val shortage by rememberShortage(housing, events)
  val locale = LocalGuiLocale.current
  val lines = remember(entries, shortage, locale) { ChronicleLines.newestFirst(entries, housing) }
  if (lines.isEmpty()) {
    Text(guiText("chronicle.empty"), style = MicropolisTheme.type.caption)
  } else {
    ChronicleList(lines, copy)
  }
}

/**
 * How many moments [chronicle] holds, for the header of the panel, so that it shows when folded.
 */
@Composable
internal fun ChronicleCount(chronicle: Chronicle, events: CityEventSource) {
  val entries by rememberEntries(chronicle, events)
  Text(guiText("chronicle.count", entries.size), style = MicropolisTheme.type.caption)
}

@Composable
private fun rememberShortage(housing: HousingWording, events: CityEventSource): State<Boolean> =
  rememberModelState(housing, { it.isShortage }) { _, changed ->
    val listener = RedrawOnMoment(changed)
    events.subscribe(listener)
    val detach: () -> Unit = { events.unsubscribe(listener) }
    detach
  }

@Composable
private fun rememberEntries(
  chronicle: Chronicle,
  events: CityEventSource,
): State<List<ChronicleEntry>> =
  rememberModelState(chronicle, { it.entries }) { _, changed ->
    val listener = RedrawOnMoment(changed)
    events.subscribe(listener)
    val detach: () -> Unit = { events.unsubscribe(listener) }
    detach
  }

@Composable
private fun ChronicleList(lines: List<ChronicleLine>, copy: (String) -> Unit) {
  var chosen by remember { mutableIntStateOf(0) }
  var focused by remember { mutableStateOf(false) }
  // a shorter chronicle of another city must not leave the choice behind its end
  val selected = chosen.coerceAtMost(lines.lastIndex)
  SelectionContainer {
    Column(
      Modifier.fillMaxWidth()
        .testTag("chronicle")
        .focusRing(MicropolisTheme.shapes.control)
        .onFocusChanged { focused = it.isFocused }
        .onKeyEvent { onKey(it, selected, lines, copy) { index -> chosen = index } }
        .focusable()
    ) {
      lines.forEachIndexed { index, line ->
        if (index > 0) {
          HorizontalDivider()
        }
        Moment(line, index == selected, focused)
      }
    }
  }
}

private fun onKey(
  event: KeyEvent,
  selected: Int,
  lines: List<ChronicleLine>,
  copy: (String) -> Unit,
  select: (Int) -> Unit,
): Boolean {
  if (event.type != KeyEventType.KeyDown) {
    return false
  }
  val copies = event.key == Key.C && (event.isCtrlPressed || event.isMetaPressed)
  if (copies) {
    copy(lines[selected].plainText())
    return true
  }
  val target =
    when (event.key) {
      Key.DirectionUp -> selected - 1
      Key.DirectionDown -> selected + 1
      Key.MoveHome -> 0
      Key.MoveEnd -> lines.lastIndex
      else -> return false
    }
  select(target.coerceIn(0, lines.lastIndex))
  return true
}

@Composable
private fun Moment(line: ChronicleLine, isSelected: Boolean, listFocused: Boolean) {
  val place = remember { BringIntoViewRequester() }
  val marked = isSelected && listFocused
  LaunchedEffect(marked) {
    if (marked) {
      place.bringIntoView()
    }
  }
  val background = if (marked) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent
  Row(
    Modifier.fillMaxWidth()
      .bringIntoViewRequester(place)
      .background(background)
      .semantics(mergeDescendants = true) { selected = isSelected }
      .padding(MicropolisTheme.spacing.xs),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(
      line.date(),
      Modifier.width(DATE_WIDTH),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Column(Modifier.weight(1f)) {
      Text(line.text())
      if (line.detail().isNotEmpty()) {
        Text(line.detail(), color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

private class RedrawOnMoment(private val changed: () -> Unit) : CityListener {
  override fun cityMessage(message: MicropolisMessage, loc: CityLocation?) = changed()

  override fun censusChanged() = changed()

  // a loaded city reports its evaluation
  override fun evaluationChanged() = changed()

  override fun citySound(sound: Sound, loc: CityLocation) = Unit

  override fun fundsChanged() = Unit

  // the words about the housing problem follow a rule
  override fun optionsChanged() = changed()
}
