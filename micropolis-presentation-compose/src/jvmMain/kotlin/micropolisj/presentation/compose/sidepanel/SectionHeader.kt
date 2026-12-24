package micropolisj.presentation.compose.sidepanel

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

// the room between the fold button and the controls at the end of the header
private val CONTROLS_ROOM = 12.dp

/**
 * The header of a part of the side panel: an arrow that shows whether it is open, and its name,
 * with [trailing] controls or values at its end. The arrow and the name fold the part, and screen
 * readers can jump from header to header.
 */
@Composable
internal fun SectionHeader(
  key: String,
  folded: Boolean,
  onClick: () -> Unit,
  trailing: @Composable RowScope.() -> Unit = {},
) {
  // controls that would squeeze the name move below it, so that no word of it is broken
  FlowRow(Modifier.fillMaxWidth(), itemVerticalAlignment = Alignment.CenterVertically) {
    // the bar is only as wide as its arrow and name, so that its hover tint stays off the controls
    Box(Modifier.weight(1f).padding(end = CONTROLS_ROOM)) { FoldBar(key, folded, onClick) }
    Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
  }
}

@Composable
private fun FoldBar(key: String, folded: Boolean, onClick: () -> Unit) {
  val name = guiText(key)
  val state = guiText(if (folded) "side.folded" else "side.open")
  Row(
    Modifier.heightIn(min = MicropolisTheme.sizes.target)
      .testTag("fold.$key")
      .focusRing(MicropolisTheme.shapes.control)
      .clip(MicropolisTheme.shapes.control)
      .semantics {
        heading()
        role = Role.Button
        stateDescription = state
        // the desktop hands no state description to screen readers
        contentDescription = "$name, $state"
      }
      .clickable(onClick = clicking(onClick))
      .padding(horizontal = MicropolisTheme.spacing.xs),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(if (folded) "▸" else "▾", color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(name, style = MicropolisTheme.type.section)
  }
}
