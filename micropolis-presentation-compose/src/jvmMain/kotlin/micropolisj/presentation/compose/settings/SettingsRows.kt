package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.choice.SegmentedChoice
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme

// the smallest width of a drop-down button, so that the buttons of a section line up
private val DROPDOWN_MIN_WIDTH = 150.dp

// the height of a row with one line of text, as tall as its control, so that the longest section
// still fits 760 pixels at twice the interface size
private val ROW_MIN_HEIGHT = 32.dp

/** An option that is on or off: its label at the left, a switch at the right. */
@Composable
internal fun SwitchRow(key: String, checked: Boolean, onChange: (Boolean) -> Unit) {
  Row(
    Modifier.fillMaxWidth()
      .defaultMinSize(minHeight = ROW_MIN_HEIGHT)
      .focusRing()
      .toggleable(checked, role = Role.Switch, onValueChange = onChange),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(guiText(key), Modifier.weight(1f), style = MicropolisTheme.type.label)
    Spacer(Modifier.width(MicropolisTheme.spacing.m))
    Switch(checked, onCheckedChange = null)
  }
}

/**
 * A choice among two to four [choices]: its label at the left, a segmented control at the right, or
 * below the label where the row is too narrow for both.
 */
@Composable
internal fun <T> SegmentedRow(
  key: String,
  current: T,
  choices: List<T>,
  name: (T) -> String,
  onChoose: (T) -> Unit,
) {
  val label = guiText(key)
  LabeledRow(label) { SegmentedChoice(choices, current, name, label, onChoose = onChoose) }
}

/** A choice among many [choices]: its label at the left, a drop-down button at the right. */
@Composable
internal fun <T> DropdownRow(
  key: String,
  current: T,
  choices: List<T>,
  name: (T) -> String,
  enabled: Boolean = true,
  onChoose: (T) -> Unit,
) {
  val label = guiText(key)
  var expanded by remember { mutableStateOf(false) }
  LabeledRow(label) {
    Box {
      OutlinedButton(
        onClick = { expanded = true },
        Modifier.defaultMinSize(minWidth = DROPDOWN_MIN_WIDTH)
          .heightIn(min = MicropolisTheme.sizes.control)
          .focusRing()
          .semantics { contentDescription = label },
        enabled = enabled,
        shape = MicropolisTheme.shapes.control,
        contentPadding =
          PaddingValues(horizontal = MicropolisTheme.spacing.s + MicropolisTheme.spacing.xs),
      ) {
        Text(name(current), Modifier.weight(1f, fill = false), style = MicropolisTheme.type.label)
        Spacer(Modifier.width(MicropolisTheme.spacing.s))
        // a downward triangle, which shows that a menu opens, without an icon library
        Text("▾", style = MicropolisTheme.type.label, textAlign = TextAlign.Center)
      }
      DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
        choices.forEach { choice ->
          DropdownMenuItem(
            text = { Text(name(choice)) },
            onClick = {
              expanded = false
              onChoose(choice)
            },
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LabeledRow(label: String, control: @Composable () -> Unit) {
  FlowRow(
    Modifier.fillMaxWidth().defaultMinSize(minHeight = ROW_MIN_HEIGHT),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    itemVerticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      label,
      Modifier.padding(end = MicropolisTheme.spacing.m),
      style = MicropolisTheme.type.label,
    )
    control()
  }
}
