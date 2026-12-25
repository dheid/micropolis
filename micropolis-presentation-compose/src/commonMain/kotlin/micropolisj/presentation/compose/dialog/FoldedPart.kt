package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

private const val EXPANDED = "  ▾"
private const val COLLAPSED = "  ▸"

/**
 * A part of a dialog that most players do not need: a button with the [label] unfolds [content]
 * below it and folds it again. Screen readers hear the state as [expandedState] or
 * [collapsedState].
 */
@Composable
internal fun FoldedPart(
  label: String,
  expandedState: String,
  collapsedState: String,
  content: @Composable () -> Unit,
) {
  var shown by remember { mutableStateOf(false) }
  FoldButton(label, expandedState, collapsedState, shown) { shown = !shown }
  if (shown) {
    content()
  }
}

/** The button of a [FoldedPart] whose content stands elsewhere and is [shown] or not. */
@Composable
internal fun FoldButton(
  label: String,
  expandedState: String,
  collapsedState: String,
  shown: Boolean,
  onToggle: () -> Unit,
) {
  // the desktop hands no state description to screen readers
  LinkButton(
    label,
    if (shown) EXPANDED else COLLAPSED,
    "$label, ${if (shown) expandedState else collapsedState}",
    onToggle,
  )
}
