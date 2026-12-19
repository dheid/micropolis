package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints

/**
 * Lays [content] out above [footer]: as wide as the wider of the two, with the footer stretched to
 * that width, and the content given the height the footer leaves, so that the footer stays in view
 * and the content scrolls if it needs more. Unlike a column with an intrinsic width, it asks the
 * content for no intrinsic size, which long texts and some controls cannot give.
 */
@Composable
internal fun DialogBody(
  content: @Composable () -> Unit,
  footer: @Composable () -> Unit,
  modifier: Modifier = Modifier,
) {
  Layout(listOf(content, footer), modifier) { (contentPart, footerPart), constraints ->
    val buttons = footerPart.single()
    val buttonsWidth = buttons.maxIntrinsicWidth(Constraints.Infinity)
    val footerHeight = buttons.maxIntrinsicHeight(buttonsWidth)
    val left =
      if (constraints.hasBoundedHeight) (constraints.maxHeight - footerHeight).coerceAtLeast(0)
      else Constraints.Infinity
    val shown = contentPart.single().measure(constraints.copy(minHeight = 0, maxHeight = left))
    val width =
      maxOf(shown.width, buttonsWidth).coerceIn(constraints.minWidth, constraints.maxWidth)
    val bar = buttons.measure(Constraints.fixedWidth(width))
    val height = (shown.height + bar.height).coerceIn(constraints.minHeight, constraints.maxHeight)
    layout(width, height) {
      shown.place(0, 0)
      bar.place(0, height - bar.height)
    }
  }
}
