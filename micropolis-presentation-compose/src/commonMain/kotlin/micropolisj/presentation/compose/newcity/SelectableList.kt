package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.sound.clickingWith
import micropolisj.presentation.compose.theme.MicropolisTheme

private val ROW_SHAPE = RoundedCornerShape(6.dp)

// the tint of the selected entry, light enough that its text keeps 4.5 : 1
private const val SELECTED_TINT = 0.12f

/**
 * A list of [size] entries of which one is [selected]; the arrow keys move the selection, and the
 * focus follows it. [entry] draws the one of its index with the modifier it is given.
 */
@Composable
internal fun SelectableList(
  size: Int,
  selected: Int,
  onSelect: (Int) -> Unit,
  entry: @Composable (Int, Modifier) -> Unit,
) {
  val requesters = remember(size) { List(size) { FocusRequester() } }
  var movedByKey by remember { mutableStateOf(false) }
  // the focus follows the selection once the arrow keys moved it
  LaunchedEffect(selected) {
    if (movedByKey) requesters.getOrNull(selected)?.requestFocus()
    movedByKey = false
  }
  val choose = clickingWith(onSelect)
  Column(
    Modifier.selectableGroup().onPreviewKeyEvent { event ->
      val step =
        when (event.key) {
          Key.DirectionUp -> -1
          Key.DirectionDown -> 1
          else -> 0
        }
      if (step != 0 && event.type == KeyEventType.KeyDown) {
        val next = (selected + step).coerceIn(0, size - 1)
        if (next != selected) {
          movedByKey = true
          choose(next)
        }
      }
      step != 0
    },
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    repeat(size) { index -> entry(index, Modifier.focusRequester(requesters[index])) }
  }
}

/**
 * An entry of the list, marked by the accent while [selected]: a click calls [onSelect], a double
 * click and Enter [onActivate].
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SelectableRow(
  selected: Boolean,
  modifier: Modifier,
  onSelect: () -> Unit,
  onActivate: () -> Unit,
  content: @Composable RowScope.() -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val select = clicking(onSelect)
  val activate = clicking(onActivate)
  Row(
    modifier
      .fillMaxWidth()
      .focusRing()
      .background(
        if (selected) scheme.primary.copy(alpha = SELECTED_TINT) else Color.Transparent,
        ROW_SHAPE,
      )
      .border(
        MicropolisTheme.sizes.divider,
        if (selected) scheme.primary else Color.Transparent,
        ROW_SHAPE,
      )
      .onPreviewKeyEvent { event ->
        val enter = event.key == Key.Enter || event.key == Key.NumPadEnter
        if (enter && event.type == KeyEventType.KeyUp) activate()
        enter
      }
      .semantics { this.selected = selected }
      .combinedClickable(role = Role.Button, onDoubleClick = activate, onClick = select)
      .padding(horizontal = MicropolisTheme.spacing.s, vertical = MicropolisTheme.spacing.s),
    horizontalArrangement =
      Arrangement.spacedBy(MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs),
    verticalAlignment = Alignment.CenterVertically,
    content = content,
  )
}
