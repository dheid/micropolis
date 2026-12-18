package micropolisj.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private val GAP = 8.dp
private val WIDE_GAP = 16.dp
private val SMALL_GAP = 4.dp
private val ICON_SIZE = 48.dp
private const val LINK_ARROW = " ↗"

/**
 * The content of the About dialog: version, links, credits and licenses. [onOpen] opens an address
 * in the browser and tells whether one started; [onCopy] puts [report] on the clipboard; [onClose]
 * closes the dialog, also on Escape.
 */
@Composable
public fun AboutContent(
  texts: AboutTexts,
  report: String,
  onOpen: (String) -> Boolean,
  onCopy: (String) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageBitmap? = null,
) {
  // without a focused control the window has no one to send Escape to
  val focus = remember { FocusRequester() }
  LaunchedEffect(Unit) { focus.requestFocus() }
  Column(
    modifier =
      modifier
        .fillMaxSize()
        .onPreviewKeyEvent { event ->
          val escape = event.type == KeyEventType.KeyUp && event.key == Key.Escape
          if (escape) onClose()
          escape
        }
        .padding(start = WIDE_GAP, top = WIDE_GAP, end = WIDE_GAP, bottom = GAP),
    verticalArrangement = Arrangement.spacedBy(GAP),
  ) {
    AboutHeader(texts, report, icon, onCopy)
    AboutTabs(texts, onOpen, Modifier.weight(1f))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
      Button(onClick = onClose, modifier = Modifier.focusRequester(focus)) { Text(texts.close) }
    }
  }
}

@Composable
private fun AboutHeader(
  texts: AboutTexts,
  report: String,
  icon: ImageBitmap?,
  onCopy: (String) -> Unit,
) {
  var copied by remember { mutableStateOf(false) }
  Row(horizontalArrangement = Arrangement.spacedBy(WIDE_GAP)) {
    if (icon != null) {
      Image(icon, contentDescription = null, modifier = Modifier.size(ICON_SIZE))
    }
    Column(verticalArrangement = Arrangement.spacedBy(SMALL_GAP)) {
      GameTitle(texts.title)
      Text(texts.version)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(GAP),
      ) {
        OutlinedButton(
          onClick = {
            onCopy(report)
            copied = true
          }
        ) {
          Text(texts.copy)
        }
        if (copied) Text(texts.copied)
      }
      Text(texts.copyright, style = MaterialTheme.typography.bodySmall)
    }
  }
}

@Composable
private fun AboutTabs(texts: AboutTexts, onOpen: (String) -> Boolean, modifier: Modifier) {
  var selected by remember { mutableStateOf(0) }
  val titles = listOf(texts.infoTab, texts.creditsTab, texts.licensesTab)
  Column(modifier) {
    PrimaryTabRow(selectedTabIndex = selected) {
      titles.forEachIndexed { index, title ->
        Tab(selected = selected == index, onClick = { selected = index }, text = { Text(title) })
      }
    }
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = GAP)) {
      when (selected) {
        0 -> InfoTab(texts, onOpen)
        1 -> SelectableText(texts.credits)
        else -> SelectableText(texts.licenses)
      }
    }
  }
}

@Composable
private fun SelectableText(text: String) {
  SelectionContainer { Text(text) }
}

@Composable
private fun InfoTab(texts: AboutTexts, onOpen: (String) -> Boolean) {
  var failed by remember { mutableStateOf<String?>(null) }
  Column(verticalArrangement = Arrangement.spacedBy(GAP)) {
    texts.info.forEach { Text(it) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(GAP)) {
      texts.links.forEach { link ->
        OutlinedButton(
          onClick = { failed = if (onOpen(link.address)) null else link.address },
          modifier = Modifier.semantics { contentDescription = link.description },
        ) {
          Text(link.label + LINK_ARROW)
        }
      }
    }
    failed?.let { SelectableText(texts.noBrowser + "\n" + it) }
  }
}
