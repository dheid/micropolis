package micropolisj.presentation.compose.messages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposePanel
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import java.util.function.Supplier
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.notification.MessageLine
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.forwardShortcuts
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState

/**
 * A Swing panel with the [MessagesScreen] of [log], for the side panel. [theme] is asked whenever
 * the panel is painted again; [zoom] is the interface size (see `InterfaceScale`). Java cannot
 * build the composable lambda that `setContent` takes, so this function hosts it.
 */
public fun messagesPanel(
  log: MessageLog,
  theme: Supplier<InterfaceTheme>,
  zoom: Float,
): ComposePanel {
  val panel = ComposePanel()
  panel.setContent { InterfaceScale(zoom) { MessagesScreen(log) { theme.get() } } }
  forwardShortcuts(panel)
  return panel
}

/**
 * The messages of [log], oldest first, the newest at the bottom, in the colors of the [theme] at
 * the time. Repeats show their count. New lines are announced to screen readers as a polite live
 * region.
 */
@Composable
public fun MessagesScreen(log: MessageLog, theme: () -> InterfaceTheme) {
  val lines: List<MessageLine> by
    rememberModelState(log, read = { it.lines() }, attach = ::listenTo)
  val listState = rememberLazyListState()
  LaunchedEffect(lines.size) {
    if (lines.isNotEmpty()) {
      listState.scrollToItem(lines.size - 1)
    }
  }
  MicropolisTheme(theme()) {
    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    ) {
      items(lines) { line -> MessageText(line) }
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
