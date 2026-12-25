package micropolisj.presentation.compose.dialog

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.clicking

private const val EXPANDED = "  ▾"
private const val COLLAPSED = "  ▸"

/**
 * A part of a dialog that most players do not need: a button with the [label] unfolds [content]
 * below it and folds it again. Screen readers hear the state as [expandedState] or
 * [collapsedState]. It starts open if [unfolded].
 */
@Composable
internal fun FoldedPart(
  label: String,
  expandedState: String,
  collapsedState: String,
  unfolded: Boolean = false,
  content: @Composable () -> Unit,
) {
  var shown by remember { mutableStateOf(unfolded) }
  TextButton(
    onClick = clicking { shown = !shown },
    // the desktop hands no state description to screen readers
    Modifier.focusRing().semantics {
      contentDescription = "$label, ${if (shown) expandedState else collapsedState}"
    },
  ) {
    Text(label)
    // the state is in the description already
    Text(if (shown) EXPANDED else COLLAPSED, Modifier.clearAndSetSemantics {})
  }
  if (shown) {
    content()
  }
}
