package micropolisj.presentation.compose.status

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme
import micropolisj.presentation.compose.tooltip.HoverTip

/**
 * A button of the status bar around [content] on a card: it fills under the pointer and while
 * pressed, rings while focused and explains itself with [tip]. [outline] makes a value look like a
 * button.
 */
// how much of the accent tints a pressed control
private const val PRESSED_TINT = 0.16f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BarControl(
  tip: String,
  description: String,
  outline: BorderStroke?,
  onClick: () -> Unit,
  content: @Composable RowScope.() -> Unit,
) {
  val interaction = remember { MutableInteractionSource() }
  val hovered by interaction.collectIsHoveredAsState()
  val pressed by interaction.collectIsPressedAsState()
  val scheme = MaterialTheme.colorScheme
  val fill =
    when {
      pressed ->
        scheme.primary.copy(alpha = PRESSED_TINT).compositeOver(scheme.surfaceContainerLowest)
      hovered -> scheme.surfaceVariant
      else -> scheme.surfaceContainerLowest
    }
  val shape = MicropolisTheme.shapes.control
  val border = if (outline == null) Modifier else Modifier.border(outline, shape)
  HoverTip(tip, TooltipAnchorPosition.Below) { tipFocus ->
    Row(
      tipFocus
        .focusRing()
        .semantics { contentDescription = description }
        .clickable(
          interactionSource = interaction,
          indication = null,
          role = Role.Button,
          onClick = onClick,
        )
        .background(fill, shape)
        .then(border)
        .padding(horizontal = MicropolisTheme.spacing.s, vertical = MicropolisTheme.spacing.xs),
      horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
      verticalAlignment = Alignment.CenterVertically,
      content = content,
    )
  }
}
