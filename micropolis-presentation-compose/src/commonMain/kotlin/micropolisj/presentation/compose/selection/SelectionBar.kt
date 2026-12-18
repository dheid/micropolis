package micropolisj.presentation.compose.selection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val BAR_HEIGHT = 2.dp

/** The room between a control and its [SelectionBar]. */
public val SELECTION_BAR_GAP: Dp = 1.dp

/** What a [SelectionBar] and its gap take from the height of a row. */
public val SELECTION_BAR_SPACE: Dp = SELECTION_BAR_GAP + BAR_HEIGHT

/**
 * The bar under a control, drawn while it is [selected]: a shape that shows the selection also in
 * grayscale, at least 3 : 1 against the surface (WCAG 2.2, 1.4.11). It takes its room either way,
 * so that nothing moves when the selection changes.
 */
@Composable
public fun SelectionBar(selected: Boolean, width: Dp) {
  val color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent
  Box(Modifier.size(width, BAR_HEIGHT).background(color))
}
