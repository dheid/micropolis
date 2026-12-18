package micropolisj.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.dialog.ScrollingForm
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

private val ICON_SIZE = 48.dp
private val LOW_HEIGHT = 360.dp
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
  DialogButtons(
    primary = DialogAction(texts.close, onClose),
    modifier =
      modifier
        .fillMaxSize()
        .padding(
          start = MicropolisTheme.spacing.m,
          top = MicropolisTheme.spacing.m,
          end = MicropolisTheme.spacing.m,
          bottom = MicropolisTheme.spacing.s,
        ),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    BoxWithConstraints(Modifier.weight(1f)) {
      // a low window scrolls as a whole, because the text below the header would have no room
      if (maxHeight < LOW_HEIGHT) {
        ScrollingForm(Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
          AboutHeader(texts, report, icon, onCopy)
          AboutTabs(texts, onOpen, modifier = Modifier)
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
          AboutHeader(texts, report, icon, onCopy)
          val state = rememberScrollState()
          AboutTabs(texts, onOpen, modifier = Modifier.weight(1f).verticalScroll(state))
        }
      }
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
  Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
    if (icon != null) {
      Image(icon, contentDescription = null, modifier = Modifier.size(ICON_SIZE))
    }
    Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs)) {
      GameTitle(texts.title)
      Text(texts.version)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
      ) {
        OutlinedButton(
          onClick = {
            onCopy(report)
            copied = true
          },
          modifier = Modifier.focusRing(),
        ) {
          Text(texts.copy)
        }
        if (copied) Text(texts.copied)
      }
      Text(texts.copyright, style = MicropolisTheme.type.caption)
    }
  }
}

@Composable
private fun ColumnScope.AboutTabs(
  texts: AboutTexts,
  onOpen: (String) -> Boolean,
  modifier: Modifier,
) {
  var selected by remember { mutableStateOf(0) }
  val titles = listOf(texts.infoTab, texts.creditsTab, texts.licensesTab)
  PrimaryTabRow(selectedTabIndex = selected) {
    titles.forEachIndexed { index, title ->
      Tab(
        selected = selected == index,
        onClick = { selected = index },
        modifier = Modifier.focusRing(),
        text = { Text(title) },
      )
    }
  }
  Column(modifier.padding(vertical = MicropolisTheme.spacing.s)) {
    when (selected) {
      0 -> InfoTab(texts, onOpen)
      1 -> SelectableText(texts.credits)
      else -> SelectableText(texts.licenses)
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
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
    texts.info.forEach { Text(it) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
      texts.links.forEach { link ->
        OutlinedButton(
          onClick = { failed = if (onOpen(link.address)) null else link.address },
          modifier = Modifier.focusRing().semantics { contentDescription = link.description },
        ) {
          Text(link.label + LINK_ARROW)
        }
      }
    }
    failed?.let { SelectableText(texts.noBrowser + "\n" + it) }
  }
}
