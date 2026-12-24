package micropolisj.presentation.compose.status

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.focus.insideFocusRing
import micropolisj.presentation.compose.selection.SELECTION_BAR_GAP
import micropolisj.presentation.compose.selection.SELECTION_BAR_SPACE
import micropolisj.presentation.compose.selection.SelectionBar
import micropolisj.presentation.compose.sound.toggling
import micropolisj.presentation.compose.theme.MicropolisTheme
import micropolisj.presentation.compose.tooltip.HoverTip

private val SEGMENT_WIDTH = 38.dp
private val TRACK_PADDING = 3.dp
private val SEGMENT_GAP = 2.dp
private val TRACK_SHAPE = RoundedCornerShape(8.dp)
private val SEGMENT_SHAPE = RoundedCornerShape(6.dp)
private val SELECTION_BAR_WIDTH = 22.dp

// how much of the text color tints a track, so that it sets off from the bar
private const val TRACK_TINT = 0.07f

/** The track behind the segments in [scheme]: the chrome, tinted a little with the text color. */
internal fun segmentTrack(scheme: ColorScheme): Color =
  scheme.onSurface.copy(alpha = TRACK_TINT).compositeOver(scheme.surfaceContainer)

/** A segmented control of the status bar: the group [label] around its [segments]. */
@Composable
internal fun BarTrack(label: String, segments: @Composable RowScope.() -> Unit) {
  Row(
    Modifier.padding(start = MicropolisTheme.spacing.m)
      .clip(TRACK_SHAPE)
      .background(segmentTrack(MaterialTheme.colorScheme))
      .padding(TRACK_PADDING)
      .selectableGroup()
      .semantics { contentDescription = label },
    horizontalArrangement = Arrangement.spacedBy(SEGMENT_GAP),
    content = segments,
  )
}

/**
 * One segment of a [BarTrack]: its [name] is the tooltip and what a screen reader says, [picture]
 * draws it in the color it gets. While [unavailable] is not empty, the segment is disabled, has no
 * accent fill and a muted picture, and [unavailable] is its tooltip; the keyboard still reaches it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BarSegment(
  name: String,
  selected: Boolean,
  onClick: () -> Unit,
  unavailable: String = "",
  picture: @Composable (Color) -> Unit,
) {
  val choose = toggling<Unit> { onClick() }
  val scheme = MaterialTheme.colorScheme
  val enabled = unavailable.isEmpty()
  val fill = if (enabled && selected) scheme.primary else Color.Transparent
  val color =
    when {
      !enabled -> scheme.onSurfaceVariant
      selected -> scheme.onPrimary
      else -> LocalContentColor.current
    }
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(SELECTION_BAR_GAP),
  ) {
    HoverTip(unavailable.ifEmpty { name }, TooltipAnchorPosition.Below) { tipFocus ->
      Box(
        tipFocus
          .size(SEGMENT_WIDTH, MicropolisTheme.sizes.control - SELECTION_BAR_SPACE)
          .focusRing()
          .semantics { contentDescription = name }
          .selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = { choose(Unit) },
          )
          // a disabled segment takes the focus too, so that the keyboard reaches the reason
          .then(if (enabled) Modifier else Modifier.focusable())
          .insideFocusRing()
          .background(fill, SEGMENT_SHAPE),
        contentAlignment = Alignment.Center,
      ) {
        picture(color)
      }
    }
    SelectionBar(selected, SELECTION_BAR_WIDTH)
  }
}
