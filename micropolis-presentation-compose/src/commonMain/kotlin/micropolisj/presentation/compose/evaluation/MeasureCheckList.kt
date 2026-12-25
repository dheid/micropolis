package micropolisj.presentation.compose.evaluation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.toggling
import micropolisj.presentation.compose.theme.MicropolisTheme

private val CHOICE_WIDTH = 360.dp

/**
 * A check box of the list.
 *
 * @param onChange hears whether the box is wanted now, and tells whether that was done
 */
internal class MeasureBox(
  val name: String,
  val chosen: Boolean,
  val onChange: (Boolean) -> Boolean,
)

/**
 * The check boxes of the measures. A change that is refused shows [refusal], until one is done.
 * Each change counts at once, so the only button closes.
 */
@Composable
internal fun MeasureCheckList(
  boxes: List<MeasureBox>,
  refusal: String,
  close: DialogAction,
) {
  var refused by remember { mutableStateOf(false) }
  DialogButtons(close, width = CHOICE_WIDTH) {
    boxes.forEach { box ->
      MeasureCheck(box.name, box.chosen) { wanted -> refused = !box.onChange(wanted) }
    }
    // always there, so that screen readers hear its text arrive and the dialog keeps its size
    Text(
      if (refused) refusal else "",
      Modifier.padding(top = MicropolisTheme.spacing.s).semantics {
        liveRegion = LiveRegionMode.Polite
      },
      style = MicropolisTheme.type.label,
    )
  }
}

@Composable
private fun MeasureCheck(name: String, chosen: Boolean, onChange: (Boolean) -> Unit) {
  Row(
    Modifier.fillMaxWidth()
      .focusRing()
      .toggleable(chosen, role = Role.Checkbox, onValueChange = toggling(onChange))
      .padding(vertical = MicropolisTheme.spacing.s),
    horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(chosen, onCheckedChange = null)
    Text(name, Modifier.weight(1f), style = MicropolisTheme.type.label)
  }
}
