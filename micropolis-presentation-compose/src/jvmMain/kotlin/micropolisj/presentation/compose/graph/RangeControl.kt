package micropolisj.presentation.compose.graph

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import micropolisj.presentation.client.graph.TimePeriod
import micropolisj.presentation.compose.focus.insideFocusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme

private val RANGES =
  listOf(TimePeriod.TEN_YEARS to "ten_years", TimePeriod.ONETWENTY_YEARS to "onetwenty_years")

/**
 * The range of the graphs as a segmented control. It is one stop of the Tab key, the arrow keys
 * move the choice, and the focus ring goes around the whole of it, clear of the filled segment.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RangeControl(chosen: TimePeriod, onChoose: (TimePeriod) -> Unit) {
  val requesters = remember { RANGES.map { FocusRequester() } }
  val chosenIndex = RANGES.indexOfFirst { it.first == chosen }
  var focused by remember { mutableStateOf(false) }
  var movedByKey by remember { mutableStateOf(false) }
  // the focus follows the choice once the new segment can take it
  LaunchedEffect(chosenIndex) {
    if (movedByKey) requesters[chosenIndex].requestFocus()
    movedByKey = false
  }
  val scheme = MaterialTheme.colorScheme
  val ring = if (focused) scheme.primary else Color.Transparent
  SingleChoiceSegmentedButtonRow(
    Modifier.fillMaxWidth()
      .height(MicropolisTheme.sizes.control)
      .onFocusChanged { focused = it.hasFocus }
      .border(MicropolisTheme.sizes.focusRing, ring)
      .insideFocusRing()
      .onPreviewKeyEvent { event ->
        val step =
          when (event.key) {
            Key.DirectionLeft -> -1
            Key.DirectionRight -> 1
            else -> 0
          }
        if (step != 0 && event.type == KeyEventType.KeyDown) {
          val next = (chosenIndex + step).coerceIn(RANGES.indices)
          if (next != chosenIndex) {
            movedByKey = true
            onChoose(RANGES[next].first)
          }
        }
        step != 0
      }
  ) {
    RANGES.forEachIndexed { index, (period, key) ->
      SegmentedButton(
        selected = index == chosenIndex,
        onClick = { onChoose(period) },
        shape = SegmentedButtonDefaults.itemShape(index, RANGES.size),
        colors =
          SegmentedButtonDefaults.colors(
            activeContainerColor = scheme.primary,
            activeContentColor = scheme.onPrimary,
          ),
        // the padding of Material would cut off the words in a row of this height
        contentPadding = PaddingValues(horizontal = MicropolisTheme.spacing.s),
        modifier =
          Modifier.focusRequester(requesters[index]).focusProperties {
            canFocus = index == chosenIndex
          },
        label = { Text(guiText(key), maxLines = 1) },
      )
    }
  }
}
