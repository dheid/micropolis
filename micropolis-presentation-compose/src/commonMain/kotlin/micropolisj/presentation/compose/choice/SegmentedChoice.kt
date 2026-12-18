package micropolisj.presentation.compose.choice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

private val TRACK_PADDING = 3.dp
private val TRACK_SHAPE = RoundedCornerShape(8.dp)
private val SEGMENT_SHAPE = RoundedCornerShape(6.dp)

/**
 * A segmented control for two to four exclusive [choices], named by [name], of which [chosen] is
 * shown as a raised card with bold text and an outline, so that the choice shows without color too.
 * It is one stop of the Tab key and the arrow keys move the choice, as in a group of radio buttons;
 * [label] names the group for screen readers.
 */
@Composable
public fun <T> SegmentedChoice(
  choices: List<T>,
  chosen: T,
  name: (T) -> String,
  label: String,
  modifier: Modifier = Modifier,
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
  Row(
    modifier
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
            onChoose(choices[next])
          }
        }
        step != 0
      },
    horizontalArrangement = Arrangement.spacedBy(TRACK_PADDING),
  ) {
    choices.forEachIndexed { index, choice ->
      Segment(
        name(choice),
        selected = index == chosenIndex,
        Modifier.focusRequester(requesters[index]).focusProperties {
          canFocus = index == chosenIndex
        },
      ) {
        onChoose(choice)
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
private fun Segment(text: String, selected: Boolean, modifier: Modifier, onSelect: () -> Unit) {
  val scheme = MaterialTheme.colorScheme
  val fill = if (selected) scheme.surfaceContainerLowest else Color.Transparent
  val edge = if (selected) scheme.onSurfaceVariant else Color.Transparent
  Box(
    modifier
      .defaultMinSize(minHeight = MicropolisTheme.sizes.target + MicropolisTheme.spacing.xs)
      .focusRing()
      .background(fill, SEGMENT_SHAPE)
      .border(MicropolisTheme.sizes.divider, edge, SEGMENT_SHAPE)
      .selectable(selected, role = Role.RadioButton, onClick = onSelect)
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
      color = scheme.onSurface,
      maxLines = 1,
    )
  }
}
