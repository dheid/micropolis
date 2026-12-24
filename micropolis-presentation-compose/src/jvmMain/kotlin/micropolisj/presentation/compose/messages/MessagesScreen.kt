package micropolisj.presentation.compose.messages

import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.notification.MessageLine
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.PlacedMessage
import micropolisj.presentation.compose.focus.buttonFocusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

/** How high the list of messages grows, about seven lines, before it scrolls. */
internal val MESSAGES_MAX_HEIGHT: Dp = 150.dp

private val DOT = 8.dp

// the dot sits on the middle of the first line of its text
private val DOT_TOP = 6.dp

/**
 * The messages of [log] as a list of its own, newest first, at most [MESSAGES_MAX_HEIGHT] high with
 * a thin scroll bar for the older ones. Each has an icon of its kind, its text, which wraps, and
 * the date of the city when it came. A line about a place shows a pin, and [onShow] takes the
 * player there on a click or Enter. Repeats show their count. New lines are announced to screen
 * readers as a polite live region.
 */
@Composable
public fun MessagesScreen(log: MessageLog, onShow: (PlacedMessage) -> Unit = {}) {
  val lines: List<MessageLine> by
    rememberModelState(log, read = { it.lines().reversed() }, attach = ::listenTo)
  val listState = rememberLazyListState()
  LaunchedEffect(lines.size) {
    if (lines.isNotEmpty()) {
      // scrollToItem measures at once, which throws if a layout is running
      listState.requestScrollToItem(0)
    }
  }
  // the scroll bar takes the height of the list, which a parent size would stretch to the limit
  val density = LocalDensity.current
  var listHeight by remember { mutableStateOf(0.dp) }
  Box(Modifier.fillMaxWidth().heightIn(max = MESSAGES_MAX_HEIGHT)) {
    LazyColumn(
      state = listState,
      modifier =
        Modifier.fillMaxWidth()
          .onSizeChanged { listHeight = with(density) { it.height.toDp() } }
          .semantics { liveRegion = LiveRegionMode.Polite },
      verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    ) {
      if (lines.isEmpty()) {
        item { EmptyMessages() }
      }
      items(lines) { line -> MessageEntry(line, onShow) }
    }
    VerticalScrollbar(
      rememberScrollbarAdapter(listState),
      Modifier.align(Alignment.CenterEnd).height(listHeight),
    )
  }
}

/** Stands in the live region until the first message, so that screen readers read it once. */
@Composable
private fun EmptyMessages() {
  Text(guiText("messages.empty"), style = MicropolisTheme.type.caption)
}

@Composable
private fun MessageEntry(line: MessageLine, onShow: (PlacedMessage) -> Unit) {
  val place = line.place()
  val show = guiText("messages.show_place")
  val leadsThere =
    if (place == null) Modifier
    else
      Modifier.buttonFocusRing()
        .clickable(onClickLabel = show, role = Role.Button, onClick = clicking { onShow(place) })
  Row(
    Modifier.fillMaxWidth().then(leadsThere).padding(end = MicropolisTheme.spacing.s),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    KindIcon(line.kind())
    Box(Modifier.weight(1f)) { MessageText(line) }
    if (place != null) {
      PlaceIcon(show)
    }
    if (line.date().isNotEmpty()) {
      Text(line.date(), style = MicropolisTheme.type.caption, maxLines = 1)
    }
  }
}

@Composable
internal fun MessageText(line: MessageLine) {
  val text =
    if (line.count() > 1) {
      guiText("messages.repeated", line.text(), line.count())
    } else {
      line.text()
    }
  Text(text)
}

private fun listenTo(log: MessageLog, changed: () -> Unit): () -> Unit {
  val detach = log.subscribe { changed() }
  return { detach.run() }
}
