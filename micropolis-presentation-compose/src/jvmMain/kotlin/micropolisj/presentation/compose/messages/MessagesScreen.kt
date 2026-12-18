package micropolisj.presentation.compose.messages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.notification.MessageLine
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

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
      // scrollToItem measures at once, which throws if a layout is running
      listState.requestScrollToItem(lines.size - 1)
    }
  }
  MicropolisTheme(theme()) {
    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    ) {
      if (lines.isEmpty()) {
        item { EmptyMessages() }
      }
      items(lines) { line -> MessageText(line) }
    }
  }
}

/** Stands in the live region until the first message, so that screen readers read it once. */
@Composable
private fun EmptyMessages() {
  Text(
    guiText("messages.empty"),
    Modifier.padding(MicropolisTheme.spacing.s),
    style = MicropolisTheme.type.caption,
  )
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
