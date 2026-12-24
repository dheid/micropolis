package micropolisj.presentation.compose.choice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.toggling
import micropolisj.presentation.compose.theme.MicropolisTheme

private val TRACK_PADDING = 3.dp
private val FOCUS_GAP = 2.dp
private val TRACK_SHAPE = RoundedCornerShape(8.dp)
private val SEGMENT_SHAPE = RoundedCornerShape(6.dp)

// the opacity of a disabled control of Material 3
private const val DISABLED_ALPHA = 0.38f

/**
 * A segmented control for two to four exclusive [choices], named by [name], of which [chosen] is
 * shown as a raised card with bold text and an outline, so that the choice shows without color too;
 * high contrast inverts that card. It is one stop of the Tab key and the arrow keys move the
 * choice, as in a group of radio buttons; [label] names the group for screen readers. A control
 * that is not [enabled] is drawn pale and keeps its choice.
 */
@Composable
public fun <T> SegmentedChoice(
  choices: List<T>,
  chosen: T,
  name: (T) -> String,
  label: String,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  onChoose: (T) -> Unit,
) {
  val requesters = remember(choices) { choices.map { FocusRequester() } }
  val chosenIndex = choices.indexOf(chosen)
  var movedByKey by remember { mutableStateOf(false) }
  // the focus follows the choice once the new segment can take it
  LaunchedEffect(chosenIndex) {
    if (movedByKey) requesters[chosenIndex].requestFocus()
    movedByKey = false
  }
  val choose = toggling(onChoose)
  SegmentRow(
    modifier
      .alpha(if (enabled) 1f else DISABLED_ALPHA)
      .semantics { contentDescription = label }
      .selectableGroup()
      .background(MaterialTheme.colorScheme.surfaceContainer, TRACK_SHAPE)
      .border(MicropolisTheme.sizes.divider, MaterialTheme.colorScheme.outlineVariant, TRACK_SHAPE)
      .padding(TRACK_PADDING)
      .onPreviewKeyEvent { event ->
        val step = arrowStep(event.key)
        if (step != 0 && event.type == KeyEventType.KeyDown) {
          val next = (chosenIndex + step).coerceIn(choices.indices)
          if (next != chosenIndex) {
            movedByKey = true
            choose(choices[next])
          }
        }
        step != 0
      }
  ) {
    choices.forEachIndexed { index, choice ->
      Segment(
        name(choice),
        selected = index == chosenIndex,
        enabled,
        Modifier.focusRequester(requesters[index]).focusProperties {
          canFocus = index == chosenIndex
        },
      ) {
        choose(choice)
      }
    }
  }
}

private fun arrowStep(key: Key): Int =
  when (key) {
    Key.DirectionLeft,
    Key.DirectionUp -> -1
    Key.DirectionRight,
    Key.DirectionDown -> 1
    else -> 0
  }

@Composable
private fun Segment(
  text: String,
  selected: Boolean,
  enabled: Boolean,
  modifier: Modifier,
  onSelect: () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val fill = if (selected) scheme.secondaryContainer else Color.Transparent
  val edge = if (selected) scheme.onSurfaceVariant else Color.Transparent
  Box(
    modifier
      .defaultMinSize(minHeight = MicropolisTheme.sizes.target + MicropolisTheme.spacing.xs)
      .focusRing()
      .background(fill, SEGMENT_SHAPE)
      .border(MicropolisTheme.sizes.divider, edge, SEGMENT_SHAPE)
      .invertedChoiceGap(selected, SEGMENT_SHAPE)
      .selectable(selected, enabled, Role.RadioButton, onClick = onSelect)
      .padding(horizontal = MicropolisTheme.spacing.m - MicropolisTheme.spacing.xs),
    contentAlignment = Alignment.Center,
  ) {
    // the bold text keeps its room unseen, so that the segments do not move with the choice
    Text(
      text,
      Modifier.clearAndSetSemantics {},
      style = MicropolisTheme.type.label,
      fontWeight = FontWeight.SemiBold,
      color = Color.Transparent,
      maxLines = 1,
    )
    Text(
      text,
      style = MicropolisTheme.type.label,
      fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
      color = if (selected) scheme.onSecondaryContainer else scheme.onSurface,
      maxLines = 1,
    )
  }
}

/**
 * High contrast fills the chosen segment of a segmented control with the text color
 * (`secondaryContainer`); this draws a gap of the ground inside its edge, so that the focus ring,
 * which is of the same color, stays apart from the fill (WCAG 2.2, 1.4.11). It goes after the
 * [focusRing].
 */
@Composable
public fun Modifier.invertedChoiceGap(selected: Boolean, shape: Shape): Modifier {
  val scheme = MaterialTheme.colorScheme
  return if (selected && scheme.secondaryContainer == scheme.onSurface) {
    border(MicropolisTheme.sizes.focusRing + FOCUS_GAP, scheme.surface, shape)
  } else {
    this
  }
}

/**
 * The segments side by side, [TRACK_PADDING] apart; where the row is given more room than they
 * need, each grows by the same amount, so that controls of one width line up in a form. Where they
 * need more room than there is, they stand in several lines, in columns of one width.
 */
@Composable
private fun SegmentRow(modifier: Modifier, content: @Composable () -> Unit) {
  Layout(content, modifier) { segments, constraints ->
    val gap = TRACK_PADDING.roundToPx()
    val natural = segments.map { it.maxIntrinsicWidth(Constraints.Infinity) }
    val needed = natural.sum() + gap * (segments.size - 1)
    val columns =
      if (needed <= constraints.maxWidth) segments.size
      else columnsThatFit(segments.size, natural.max(), gap, constraints.maxWidth)
    val extra = (constraints.minWidth - needed).coerceAtLeast(0) / segments.size.coerceAtLeast(1)
    val lines =
      segments
        .mapIndexed { index, segment ->
          val width =
            if (columns == segments.size) natural[index] + extra
            else (constraints.maxWidth - gap * (columns - 1)) / columns
          segment.measure(Constraints.fixedWidth(width).copy(maxHeight = constraints.maxHeight))
        }
        .chunked(columns.coerceAtLeast(1))
    val heights = lines.map { line -> line.maxOf { it.height } }
    val width = lines.maxOfOrNull { line -> line.sumOf { it.width } + gap * (line.size - 1) } ?: 0
    val height = heights.sum() + gap * (lines.size - 1).coerceAtLeast(0)
    layout(width.coerceIn(constraints.minWidth, constraints.maxWidth), height) {
      var y = 0
      lines.forEachIndexed { index, line ->
        var x = 0
        line.forEach {
          it.place(x, y + (heights[index] - it.height) / 2)
          x += it.width + gap
        }
        y += heights[index] + gap
      }
    }
  }
}

/**
 * How many columns of the [widest] of [count] segments fit [room], fewer than all and at least one.
 */
private fun columnsThatFit(count: Int, widest: Int, gap: Int, room: Int): Int =
  ((room + gap) / (widest + gap)).coerceIn(1, (count - 1).coerceAtLeast(1))
