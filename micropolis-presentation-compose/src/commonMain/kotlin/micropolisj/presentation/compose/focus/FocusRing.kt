package micropolisj.presentation.compose.focus

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

private val GAP = 1.dp

/**
 * A ring of the accent color around a control while it or a part of it has the focus, for those
 * that are not a Material button or show the focus too faintly, while the keyboard is used
 * ([KeyboardFocusIndication]). It goes before the modifier that makes the control focusable;
 * [shape] follows the corners of the control, so that the ring does not run square around round
 * ones.
 */
public fun Modifier.focusRing(shape: Shape = RectangleShape): Modifier = composed {
  var focused by remember { mutableStateOf(false) }
  val ring =
    if (focused && LocalShowsFocusRing.current)
      Modifier.border(MicropolisTheme.sizes.focusRing, MaterialTheme.colorScheme.primary, shape)
    else Modifier
  onFocusChanged { focused = it.hasFocus }.then(ring)
}

/**
 * Insets what follows by the [focusRing] and a gap, for a control filled with the accent color: a
 * ring of the same color on its edge would not show (WCAG 2.2, 1.4.11).
 */
public fun Modifier.insideFocusRing(): Modifier = composed {
  padding(MicropolisTheme.sizes.focusRing + GAP)
}
