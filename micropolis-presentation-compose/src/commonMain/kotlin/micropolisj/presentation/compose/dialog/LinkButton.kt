package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.clicking

/**
 * A button that looks like a link, with a [mark] behind its [label] that shows what it does; a
 * screen reader hears [description] instead of both.
 */
@Composable
internal fun LinkButton(
  label: String,
  mark: String,
  description: String = label,
  onClick: () -> Unit,
) {
  val density = LocalDialogDensity.current
  TextButton(
    clicking(onClick),
    Modifier.offset(x = -density.linkOutset)
      .focusRing()
      .heightIn(min = density.linkHeight)
      .semantics { contentDescription = description },
    contentPadding = density.linkPadding,
  ) {
    Text(label)
    Text(mark, Modifier.clearAndSetSemantics {})
  }
}
