package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.theme.MicropolisTheme

private val PADDING = PaddingValues(horizontal = 12.dp, vertical = 4.dp)

// a downward triangle, which shows that a menu opens, without an icon library
private const val OPENS = "▾"

// what Material gives a disabled text
private const val DISABLED_ALPHA = 0.38f

/**
 * A low button with a [label] that opens a menu; a screen reader hears [description]. The [menu] is
 * given what closes it, and is open from the start if [opened].
 */
@Composable
internal fun MenuButton(
  label: String,
  description: String = label,
  enabled: Boolean = true,
  opened: Boolean = false,
  menu: @Composable ColumnScope.(close: () -> Unit) -> Unit,
) {
  var expanded by remember { mutableStateOf(opened) }
  Box {
    OutlinedButton(
      onClick = clicking { expanded = true },
      Modifier.focusRing().heightIn(min = MicropolisTheme.sizes.control).semantics {
        contentDescription = description
      },
      enabled = enabled,
      shape = MicropolisTheme.shapes.control,
      colors =
        ButtonDefaults.outlinedButtonColors(
          containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
          contentColor = MaterialTheme.colorScheme.onSurface,
        ),
      contentPadding = PADDING,
    ) {
      Text(label, style = MicropolisTheme.type.label)
      Spacer(Modifier.width(MicropolisTheme.spacing.s))
      Text(OPENS, Modifier.clearAndSetSemantics {}, style = MicropolisTheme.type.label)
    }
    DropdownMenu(expanded, onDismissRequest = { expanded = false }) { menu { expanded = false } }
  }
}

/** An entry of the menu of a [MenuButton]; a [destructive] one is drawn in the error color. */
@Composable
internal fun MenuEntry(
  label: String,
  modifier: Modifier = Modifier,
  destructive: Boolean = false,
  enabled: Boolean = true,
  onClick: () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val color = if (destructive) scheme.error else scheme.onSurface
  Box(
    modifier
      .fillMaxWidth()
      .focusRing()
      .clickable(enabled, role = Role.Button, onClick = clicking(onClick))
      .heightIn(min = MicropolisTheme.sizes.control)
      .padding(PADDING),
    contentAlignment = Alignment.CenterStart,
  ) {
    Text(
      label,
      color = if (enabled) color else color.copy(alpha = DISABLED_ALPHA),
      style = MicropolisTheme.type.label,
    )
  }
}
