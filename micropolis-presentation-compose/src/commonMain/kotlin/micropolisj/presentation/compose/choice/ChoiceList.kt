package micropolisj.presentation.compose.choice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.sound.clickingWith
import micropolisj.presentation.compose.theme.MicropolisTheme

private val ITEM_SHAPE = RoundedCornerShape(6.dp)
private val FRAME_SHAPE = RoundedCornerShape(8.dp)

// the tint of the chosen item, light enough that its accent text keeps 4.5 : 1
private const val CHOSEN_TINT = 0.12f

// the maps are 120 tiles wide and 100 high
private const val MAP_ASPECT_RATIO = 1.2f

/**
 * A list of [titles] under the heading [label], one stop of the Tab key, of which [chosen] is
 * marked by a tint, bold text and the accent color; a press chooses an item ([onChoose]), a double
 * click [onActivate]s it. The arrow keys are left to the dialog. It scrolls above [maxHeight].
 */
@Composable
public fun ChoiceList(
  titles: List<String>,
  chosen: Int,
  label: String,
  maxHeight: Dp,
  onChoose: (Int) -> Unit,
  onActivate: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val choose = clickingWith(onChoose)
  Column(modifier, verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
    Text(label, style = MicropolisTheme.type.section)
    Column(
      Modifier.heightIn(max = maxHeight)
        .verticalScroll(rememberScrollState())
        .focusRing()
        .focusable()
        .selectableGroup()
        .semantics { contentDescription = label },
      verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs / 2),
    ) {
      titles.forEachIndexed { index, title ->
        ChoiceItem(title, index == chosen, { choose(index) }, { onActivate(index) })
      }
    }
  }
}

@Composable
private fun ChoiceItem(
  title: String,
  chosen: Boolean,
  onChoose: () -> Unit,
  onActivate: () -> Unit,
) {
  val scheme = MaterialTheme.colorScheme
  val choose by rememberUpdatedState(onChoose)
  val activate by rememberUpdatedState(onActivate)
  Text(
    title,
    Modifier.fillMaxWidth()
      .semantics {
        role = Role.RadioButton
        selected = chosen
        onClick {
          onChoose()
          true
        }
      }
      // chosen on press, because a click that waits for a double click feels slow
      .pointerInput(title) {
        detectTapGestures(onPress = { choose() }, onDoubleTap = { activate() })
      }
      .clip(ITEM_SHAPE)
      .background(if (chosen) scheme.primary.copy(alpha = CHOSEN_TINT) else Color.Transparent)
      .padding(
        horizontal = MicropolisTheme.spacing.s,
        vertical = MicropolisTheme.spacing.xs + 2.dp,
      ),
    color = if (chosen) scheme.primary else scheme.onSurface,
    fontWeight = if (chosen) FontWeight.SemiBold else FontWeight.Normal,
    style = MicropolisTheme.type.body,
  )
}

/**
 * The frame of a map preview: as wide as its column and as high as the shape of a map needs,
 * rounded and outlined, named [name] for screen readers; [preview] fills it.
 */
@Composable
public fun MapFrame(name: String, preview: @Composable () -> Unit) {
  Box(
    Modifier.fillMaxWidth()
      .aspectRatio(MAP_ASPECT_RATIO)
      .clip(FRAME_SHAPE)
      .border(MicropolisTheme.sizes.divider, MaterialTheme.colorScheme.outlineVariant, FRAME_SHAPE)
      .semantics { contentDescription = name }
  ) {
    preview()
  }
}
