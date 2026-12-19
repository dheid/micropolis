package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

private val ARROW_SIZE = 40.dp
private val ARROW_INSET = 8.dp
private val ARROW_SHADOW = 2.dp

/** The width an arrow takes from the edge of the preview. */
internal val ARROW_ROOM = ARROW_SIZE + ARROW_INSET * 2

// the chevron spans half the icon, drawn with a line of a twelfth of it
private const val CHEVRON_HALF = 0.25f
private const val CHEVRON_STROKE = 1f / 12

// a disabled arrow keeps its shape and outline, but its chevron is faded
private const val DISABLED_ALPHA = 0.45f

/** The way an arrow over the map preview pages. */
internal enum class ArrowDirection(val sign: Float) {
  PREVIOUS(-1f),
  NEXT(1f),
}

/**
 * A round button over the edge of the map preview that pages through the maps; a disabled one stays
 * in view with an outline and a faded chevron, so that the player sees that there is no earlier
 * map.
 */
@Composable
internal fun ArrowButton(
  direction: ArrowDirection,
  name: String,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scheme = MaterialTheme.colorScheme
  val chevron = if (enabled) scheme.onSurface else scheme.onSurface.copy(alpha = DISABLED_ALPHA)
  Box(
    modifier
      .padding(horizontal = ARROW_INSET)
      .size(ARROW_SIZE)
      .focusRing()
      .shadow(if (enabled) ARROW_SHADOW else 0.dp, CircleShape)
      .background(scheme.surfaceContainerLowest, CircleShape)
      .border(MicropolisTheme.sizes.divider, scheme.outlineVariant, CircleShape)
      .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
      .semantics { contentDescription = name },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(Modifier.size(MicropolisTheme.sizes.icon)) {
      val half = size.width * CHEVRON_HALF
      val tip = center + Offset(direction.sign * half / 2, 0f)
      val back = center + Offset(-direction.sign * half / 2, 0f)
      val stroke = size.width * CHEVRON_STROKE * 2
      drawLine(chevron, back + Offset(0f, -half), tip, stroke, StrokeCap.Round)
      drawLine(chevron, back + Offset(0f, half), tip, stroke, StrokeCap.Round)
    }
  }
}
