package micropolisj.presentation.compose.about

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

// of one height for every tab, so that the dialog keeps its size when another one is chosen,
// and tall enough for the credits in every language (AboutCreditsFitTest), with a line to spare
// because Linux fonts wrap the Spanish trademark note into one more line than macOS fonts
private val TAB_BODY_HEIGHT = 360.dp
private val UNDERLINE = 2.dp
private val ROLE_WIDTH = 200.dp
private val LICENSE_SHAPE = RoundedCornerShape(6.dp)
private const val LINK_ARROW = " ↗"
private const val LINK_COLUMNS = 3

/** The tabs of the About dialog, underlined when chosen, above a body of one height for all. */
@Composable
internal fun AboutTabs(texts: AboutTexts, onOpen: (String) -> Boolean) {
  var selected by remember { mutableIntStateOf(0) }
  val titles = listOf(texts.infoTab, texts.creditsTab, texts.licensesTab)
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
    Column {
      Row(
        Modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
      ) {
        titles.forEachIndexed { index, title ->
          UnderlineTab(title, selected == index) { selected = index }
        }
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
    Box(Modifier.fillMaxWidth().height(TAB_BODY_HEIGHT)) {
      when (selected) {
        0 -> InfoTab(texts, onOpen)
        1 -> CreditsTab(texts)
        else -> LicensesTab(texts)
      }
    }
  }
}

@Composable
private fun UnderlineTab(title: String, selected: Boolean, onSelect: () -> Unit) {
  val scheme = MaterialTheme.colorScheme
  Column(
    Modifier.width(IntrinsicSize.Max)
      .focusRing()
      // the underline shows the press, so no ripple covers the tab
      .selectable(
        selected,
        interactionSource = null,
        indication = null,
        role = Role.Tab,
        onClick = clicking(onSelect),
      ),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      title,
      Modifier.padding(
        horizontal = MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs,
        vertical = MicropolisTheme.spacing.s,
      ),
      color = if (selected) scheme.primary else scheme.onSurfaceVariant,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
      style = MicropolisTheme.type.label,
    )
    // the bar shows the chosen tab also without color
    Box(
      Modifier.fillMaxWidth()
        .height(UNDERLINE)
        .background(if (selected) scheme.primary else Color.Transparent)
    )
  }
}

@Composable
private fun InfoTab(texts: AboutTexts, onOpen: (String) -> Boolean) {
  var failed by remember { mutableStateOf<String?>(null) }
  Column(
    Modifier.verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Text(texts.copyright, style = MicropolisTheme.type.body)
    texts.info.forEach { Text(it, style = MicropolisTheme.type.caption) }
    texts.links.chunked(LINK_COLUMNS).forEach { row ->
      Row(Modifier.fillMaxWidth()) {
        row.forEach { link ->
          Box(Modifier.weight(1f)) {
            Link(link) { failed = if (onOpen(link.address)) null else link.address }
          }
        }
        repeat(LINK_COLUMNS - row.size) { Box(Modifier.weight(1f)) }
      }
    }
    failed?.let { SelectionContainer { Text(texts.noBrowser + "\n" + it) } }
  }
}

@Composable
private fun Link(link: AboutLinkItem, onClick: () -> Unit) {
  Text(
    link.label + LINK_ARROW,
    Modifier.defaultMinSize(minHeight = MicropolisTheme.sizes.target)
      .focusRing()
      .clickable(role = Role.Button, onClick = clicking(onClick))
      .semantics { contentDescription = link.description }
      .padding(vertical = MicropolisTheme.spacing.xs),
    color = MaterialTheme.colorScheme.primary,
    style = MicropolisTheme.type.body,
  )
}

@Composable
private fun CreditsTab(texts: AboutTexts) {
  SelectionContainer {
    Column(
      Modifier.verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    ) {
      creditsOf(texts.credits).forEach { credit ->
        Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
          Text(credit.role, Modifier.width(ROLE_WIDTH), style = MicropolisTheme.type.caption)
          Text(credit.names, style = MicropolisTheme.type.body)
        }
      }
      Text(texts.trademark, style = MicropolisTheme.type.caption)
    }
  }
}

@Composable
private fun LicensesTab(texts: AboutTexts) {
  val notice = texts.licenseNotice.split("\n\n")
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
    notice.forEachIndexed { index, paragraph ->
      Text(
        paragraph,
        style = if (index == 0) MicropolisTheme.type.body else MicropolisTheme.type.caption,
      )
    }
    SelectionContainer(
      Modifier.weight(1f)
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.surfaceContainerLowest, LICENSE_SHAPE)
        .border(
          MicropolisTheme.sizes.divider,
          MaterialTheme.colorScheme.outlineVariant,
          LICENSE_SHAPE,
        )
    ) {
      Text(
        texts.licenses,
        Modifier.verticalScroll(rememberScrollState()).padding(MicropolisTheme.spacing.s),
        style = MicropolisTheme.type.caption.copy(color = MaterialTheme.colorScheme.onSurface),
      )
    }
  }
}
