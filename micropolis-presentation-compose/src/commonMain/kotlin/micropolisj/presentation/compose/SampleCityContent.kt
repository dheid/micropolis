package micropolisj.presentation.compose

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme

private val LIST_WIDTH = 160.dp
private val TEXT_WIDTH = 320.dp
// a long list scrolls inside this height instead of making the dialog taller
private val LIST_HEIGHT = 400.dp

/** What the dialog shows of one sample city: [title] in the list, [description] beside the map. */
public data class SampleCityItem(val title: String, val description: String)

/** The texts of the sample city dialog around the cities. */
public data class SampleCityTexts(
  val list: String,
  val preview: String,
  val open: String,
  val cancel: String,
)

/**
 * The sample city dialog: the [items] in a list the arrow keys move through, the map of the chosen
 * one (drawn by [preview], which gets its index) with its description. Enter or a double click
 * reports the chosen index to [onOpen], Escape and Cancel call [onCancel]. The first city is chosen
 * when the dialog opens.
 */
@Composable
public fun SampleCityContent(
  items: List<SampleCityItem>,
  texts: SampleCityTexts,
  onOpen: (Int) -> Unit,
  onCancel: () -> Unit,
  preview: @Composable (Int) -> Unit,
) {
  var chosen by remember { mutableIntStateOf(0) }
  DialogButtons(
    primary = DialogAction(texts.open) { onOpen(chosen) },
    cancel = DialogAction(texts.cancel, onCancel),
    modifier =
      Modifier.onPreviewKeyEvent { event ->
        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
        when (event.key) {
          Key.DirectionDown -> chosen = (chosen + 1).coerceAtMost(items.lastIndex)
          Key.DirectionUp -> chosen = (chosen - 1).coerceAtLeast(0)
          else -> return@onPreviewKeyEvent false
        }
        true
      },
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.m)) {
      Column(
        Modifier.width(LIST_WIDTH)
          .heightIn(max = LIST_HEIGHT)
          .verticalScroll(rememberScrollState())
          .focusRing()
          .focusable()
          .selectableGroup()
          .semantics { contentDescription = texts.list }
      ) {
        items.forEachIndexed { index, item ->
          val selected = index == chosen
          Text(
            item.title,
            Modifier.fillMaxWidth()
              .semantics {
                role = Role.RadioButton
                this.selected = selected
                onClick {
                  chosen = index
                  true
                }
              }
              // chosen on press, because a click that waits for a double click feels slow
              .pointerInput(index) {
                detectTapGestures(onPress = { chosen = index }, onDoubleTap = { onOpen(index) })
              }
              .padding(MicropolisTheme.spacing.s),
            color = if (selected) MaterialTheme.colorScheme.primary else Color.Unspecified,
            style = MicropolisTheme.type.body,
          )
        }
      }
      Column(
        Modifier.width(TEXT_WIDTH),
        verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
      ) {
        Box(Modifier.semantics { contentDescription = texts.preview }) { preview(chosen) }
        Text(items[chosen].description)
      }
    }
  }
}
