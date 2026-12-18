package micropolisj.presentation.compose.sidepanel

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * The header of a part of the side panel: an arrow that shows whether it is open, and its name. The
 * whole bar folds the part, and screen readers can jump from header to header.
 */
@Composable
internal fun SectionHeader(key: String, folded: Boolean, onClick: () -> Unit) {
  val name = guiText(key)
  val state = guiText(if (folded) "side.folded" else "side.open")
  Row(
    Modifier.fillMaxWidth()
      .background(MaterialTheme.colorScheme.surfaceVariant)
      .heightIn(min = MicropolisTheme.sizes.target)
      .testTag("fold.$key")
      .focusRing()
      .semantics {
        heading()
        role = Role.Button
        stateDescription = state
        // the desktop hands no state description to screen readers
        contentDescription = "$name, $state"
      }
      .clickable(onClick = onClick)
      .padding(horizontal = MicropolisTheme.spacing.s),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Text(if (folded) "▸" else "▾", color = color)
    Text(name, color = color, style = MicropolisTheme.type.section)
  }
  HorizontalDivider(
    thickness = MicropolisTheme.sizes.divider,
    color = MaterialTheme.colorScheme.outlineVariant,
  )
}
