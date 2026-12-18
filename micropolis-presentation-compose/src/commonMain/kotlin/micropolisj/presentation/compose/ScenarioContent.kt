package micropolisj.presentation.compose

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
private val DETAILS_HEIGHT = 480.dp

/** What the dialog shows of one scenario: [title] in the list, the rest beside the map. */
public data class ScenarioItem(
  val title: String,
  val facts: String,
  val goal: String,
  val briefing: String,
)

/** The texts of the scenario dialog around the scenarios. */
public data class ScenarioTexts(
  val list: String,
  val preview: String,
  val start: String,
  val cancel: String,
)

/**
 * The scenario dialog: the [items] in a list the arrow keys move through, the map of the chosen one
 * (drawn by [preview], which gets its index) with its facts, goal and briefing. Enter or a double
 * click reports the chosen index to [onStart], Escape and Cancel call [onCancel]. The first
 * scenario is chosen when the dialog opens.
 */
@Composable
public fun ScenarioContent(
  items: List<ScenarioItem>,
  texts: ScenarioTexts,
  onStart: (Int) -> Unit,
  onCancel: () -> Unit,
  preview: @Composable (Int) -> Unit,
) {
  var chosen by remember { mutableIntStateOf(0) }
  DialogButtons(
    primary = DialogAction(texts.start) { onStart(chosen) },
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
        Modifier.width(LIST_WIDTH).focusRing().focusable().selectableGroup().semantics {
          contentDescription = texts.list
        }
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
                detectTapGestures(onPress = { chosen = index }, onDoubleTap = { onStart(index) })
              }
              .padding(MicropolisTheme.spacing.s),
            color = if (selected) MaterialTheme.colorScheme.primary else Color.Unspecified,
            style = MicropolisTheme.type.body,
          )
        }
      }
      Details(items[chosen], texts.preview) { preview(chosen) }
    }
  }
}

@Composable
private fun Details(item: ScenarioItem, previewName: String, preview: @Composable () -> Unit) {
  Column(
    // of one height for every scenario, so that the dialog keeps its size while one is chosen
    Modifier.width(TEXT_WIDTH).height(DETAILS_HEIGHT).verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    Box(Modifier.semantics { contentDescription = previewName }) { preview() }
    Text(item.facts + "\n" + item.goal)
    Text(item.briefing)
  }
}
