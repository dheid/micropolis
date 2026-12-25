package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.choice.SegmentedChoice
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.slider.ValueSlider
import micropolisj.presentation.compose.sound.clicking
import micropolisj.presentation.compose.sound.toggling
import micropolisj.presentation.compose.theme.MicropolisTheme

// the smallest width of every control, so that the controls of a section line up in one column
private val CONTROL_WIDTH = 200.dp

// the height of a row with one line of text, with room around its control, so that the longest
// section still fits 760 pixels at twice the interface size
private val ROW_MIN_HEIGHT = 40.dp

// room for "100 %" beside a slider, so that the slider keeps its length while the value changes
private val VALUE_WIDTH = 48.dp

/** An option that is on or off: its label at the left, a switch at the right. */
@Composable
internal fun SwitchRow(
  key: String,
  checked: Boolean,
  hintKey: String? = null,
  enabled: Boolean = true,
  onChange: (Boolean) -> Unit,
) {
  Row(
    Modifier.fillMaxWidth()
      .defaultMinSize(minHeight = ROW_MIN_HEIGHT)
      .focusRing()
      .toggleable(
        checked,
        enabled = enabled,
        role = Role.Switch,
        onValueChange = toggling(onChange),
      ),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Label(guiText(key), hintKey?.let { guiText(it) }, Modifier.weight(1f))
    Spacer(Modifier.width(MicropolisTheme.spacing.m))
    Switch(checked, onCheckedChange = null, enabled = enabled)
  }
}

/**
 * A number out of [range]: its label at the left, a slider and the value as [valueText] writes it
 * at the right. The arrow keys move it by one. [onRelease] is called once the player lets go.
 */
@Composable
internal fun SliderRow(
  key: String,
  value: Int,
  range: IntRange,
  valueText: (Int) -> String,
  enabled: Boolean = true,
  onRelease: () -> Unit = {},
  onChange: (Int) -> Unit,
) {
  val label = guiText(key)
  val text = valueText(value)
  LabeledRow(label, hint = null) {
    Row(Modifier.width(CONTROL_WIDTH), verticalAlignment = Alignment.CenterVertically) {
      ValueSlider(
        label,
        value,
        range,
        text,
        steps = 0,
        onChange,
        Modifier.weight(1f),
        enabled,
        onRelease,
      )
      Text(
        text,
        Modifier.width(VALUE_WIDTH).clearAndSetSemantics {},
        style = MicropolisTheme.type.label,
        textAlign = TextAlign.End,
      )
    }
  }
}

/**
 * Something the player can ask for: a button at the right, and at the left what it will do once it
 * was pressed, which a screen reader says at once. The button stays, so that it keeps the focus.
 */
@Composable
internal fun ActionRow(
  key: String,
  pending: String?,
  enabled: Boolean = true,
  onClick: () -> Unit,
) {
  Row(
    Modifier.fillMaxWidth().defaultMinSize(minHeight = ROW_MIN_HEIGHT),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      Modifier.weight(1f).padding(end = MicropolisTheme.spacing.m).semantics {
        liveRegion = LiveRegionMode.Polite
      }
    ) {
      if (pending != null) {
        Text(
          pending,
          style = MicropolisTheme.type.caption,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    OutlinedButton(
      clicking(onClick),
      Modifier.defaultMinSize(minWidth = CONTROL_WIDTH)
        .heightIn(min = MicropolisTheme.sizes.control)
        .focusRing(),
      enabled = enabled,
      shape = MicropolisTheme.shapes.control,
    ) {
      Text(guiText(key), style = MicropolisTheme.type.label)
    }
  }
}

/**
 * A choice among two to four [choices]: its label at the left, a segmented control at the right.
 */
@Composable
internal fun <T> SegmentedRow(
  key: String,
  current: T,
  choices: List<T>,
  name: (T) -> String,
  enabled: Boolean = true,
  hintKey: String? = null,
  onChoose: (T) -> Unit,
) {
  val label = guiText(key)
  LabeledRow(label, hintKey?.let { guiText(it) }) {
    SegmentedChoice(
      choices,
      current,
      name,
      label,
      Modifier.widthIn(min = CONTROL_WIDTH),
      enabled,
      onChoose,
    )
  }
}

/** A choice among many [choices]: its label at the left, a drop-down button at the right. */
@Composable
internal fun <T> DropdownRow(
  key: String,
  current: T,
  choices: List<T>,
  name: (T) -> String,
  enabled: Boolean = true,
  hintKey: String? = null,
  onChoose: (T) -> Unit,
) {
  val label = guiText(key)
  val hint = hintKey?.let { guiText(it) }
  // the button, which a screen reader stops at, says both
  val description = if (hint == null) label else "$label. $hint"
  var expanded by remember { mutableStateOf(false) }
  LabeledRow(label, hint) {
    Box {
      OutlinedButton(
        onClick = clicking { expanded = true },
        Modifier.defaultMinSize(minWidth = CONTROL_WIDTH)
          .heightIn(min = MicropolisTheme.sizes.control)
          .focusRing()
          .semantics { contentDescription = description },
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
            onClick =
              clicking {
                expanded = false
                onChoose(choice)
              },
          )
        }
      }
    }
  }
}

/**
 * A label at the left, which wraps where it is long, and its control at the right; the [hint] has
 * the whole width below both, because a narrow column beside the control broke its words.
 */
@Composable
private fun LabeledRow(label: String, hint: String?, control: @Composable () -> Unit) {
  Column(Modifier.fillMaxWidth()) {
    BesideOrBelow(Modifier.fillMaxWidth().defaultMinSize(minHeight = ROW_MIN_HEIGHT)) {
      Text(label, style = MicropolisTheme.type.label)
      control()
    }
    if (hint != null) {
      Text(
        hint,
        Modifier.fillMaxWidth().padding(bottom = MicropolisTheme.spacing.xs),
        style = MicropolisTheme.type.caption,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

/**
 * The label and the control that [content] places in this order: side by side, or the control below
 * the label where a wide control leaves less room than the longest word of the label needs, because
 * the label would break within its words or vanish. The control stays at the right in both cases,
 * so that the controls of a section line up.
 */
@Composable
private fun BesideOrBelow(modifier: Modifier, content: @Composable () -> Unit) {
  val gap = MicropolisTheme.spacing.m
  val lineGap = MicropolisTheme.spacing.xs
  Layout(content, modifier) { (label, control), constraints ->
    val loose = constraints.copy(minWidth = 0, minHeight = 0)
    val controlBox = control.measure(loose)
    val room = constraints.maxWidth - controlBox.width - gap.roundToPx()
    val beside = label.minIntrinsicWidth(Constraints.Infinity) <= room
    val labelBox = label.measure(if (beside) loose.copy(maxWidth = room) else loose)
    val controlTop = if (beside) 0 else labelBox.height + lineGap.roundToPx()
    val needed =
      if (beside) maxOf(labelBox.height, controlBox.height) else controlTop + controlBox.height
    val height = constraints.constrainHeight(needed)
    layout(constraints.maxWidth, height) {
      val labelTop = if (beside) (height - labelBox.height) / 2 else 0
      labelBox.placeRelative(0, labelTop)
      controlBox.placeRelative(
        constraints.maxWidth - controlBox.width,
        if (beside) (height - controlBox.height) / 2 else controlTop,
      )
    }
  }
}

/** The name of a setting with its [hint] below, read by a screen reader as one. */
@Composable
private fun Label(label: String, hint: String?, modifier: Modifier) {
  // room above and below, so that a hint does not run into the next row
  val room = if (hint == null) 0.dp else MicropolisTheme.spacing.xs
  Column(modifier.padding(vertical = room)) {
    Text(label, style = MicropolisTheme.type.label)
    if (hint != null) {
      Text(
        hint,
        style = MicropolisTheme.type.caption,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
