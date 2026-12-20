package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified

/**
 * Lays [content] out above [footer]: as wide as the wider of the two, with the footer stretched to
 * that width, and the content given the height the footer leaves, so that the footer stays in view
 * and the content scrolls if it needs more. Unlike a column with an intrinsic width, it asks the
 * content for no intrinsic size, which long texts and some controls cannot give. With a [width],
 * both are that wide, or as wide as the buttons of the footer need if that is more.
 */
@Composable
internal fun DialogBody(
  content: @Composable () -> Unit,
  footer: @Composable () -> Unit,
  modifier: Modifier = Modifier,
  width: Dp = Dp.Unspecified,
) {
  Layout(listOf(content, footer), modifier) { (contentPart, footerPart), constraints ->
    val buttons = footerPart.single()
    val buttonsWidth = buttons.maxIntrinsicWidth(Constraints.Infinity)
    val footerHeight = buttons.maxIntrinsicHeight(buttonsWidth)
    val left =
      if (constraints.hasBoundedHeight) (constraints.maxHeight - footerHeight).coerceAtLeast(0)
      else Constraints.Infinity
    val asked =
      if (width.isSpecified)
        maxOf(width.roundToPx(), buttonsWidth).coerceIn(constraints.minWidth, constraints.maxWidth)
      else null
    val shown =
      contentPart
        .single()
        .measure(
          constraints.copy(
            minWidth = asked ?: constraints.minWidth,
            maxWidth = asked ?: constraints.maxWidth,
            minHeight = 0,
            maxHeight = left,
          )
        )
    val shownWidth =
      maxOf(shown.width, buttonsWidth).coerceIn(constraints.minWidth, constraints.maxWidth)
    val bar = buttons.measure(Constraints.fixedWidth(shownWidth))
    val height = (shown.height + bar.height).coerceIn(constraints.minHeight, constraints.maxHeight)
    layout(shownWidth, height) {
      shown.place(0, 0)
      bar.place(0, height - bar.height)
    }
  }
}
