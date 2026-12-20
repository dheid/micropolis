package micropolisj.presentation.compose.timetravel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.choice.ChoiceList
import micropolisj.presentation.compose.choice.MapFrame
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.theme.MicropolisTheme

private val LIST_WIDTH = 320.dp
private val DETAILS_WIDTH = 360.dp
private val LIST_HEIGHT = 420.dp
private val COLUMN_WIDTH = 120.dp

/** A number of the city at the chosen moment and now, such as its funds. */
public data class Comparison(val name: String, val then: String, val now: String)

/**
 * A kept moment: [title] in the list, the [comparisons] beside its map; a [discardable] one belongs
 * to a timeline that is not being played.
 */
public data class MomentItem(
  val title: String,
  val comparisons: List<Comparison>,
  val discardable: Boolean = false,
)

/** The texts of the time travel dialog around the moments. */
public data class TimeTravelTexts(
  val list: String,
  val preview: String,
  val then: String,
  val now: String,
  val go: String,
  val cancel: String,
  val discard: String,
)

/**
 * The time travel dialog: the moments of the [items] in a list the arrow keys move through, the map
 * of the chosen one (drawn by [preview], which gets its index) and how the city differed then from
 * now. Enter or a double click reports the chosen index to [onGo], Escape and Cancel call
 * [onCancel]. A discardable moment offers [onDiscard] for its timeline. The first moment is chosen
 * when the dialog opens.
 */
@Composable
public fun TimeTravelContent(
  items: List<MomentItem>,
  texts: TimeTravelTexts,
  onGo: (Int) -> Unit,
  onCancel: () -> Unit,
  onDiscard: (Int) -> Unit,
  preview: @Composable (Int) -> Unit,
) {
  var chosen by remember { mutableIntStateOf(0) }
  DialogButtons(
    primary = DialogAction(texts.go) { onGo(chosen) },
    cancel = DialogAction(texts.cancel, onCancel),
    secondary =
      if (items[chosen].discardable)
        listOf(DialogAction(texts.discard, destructive = true) { onDiscard(chosen) })
      else emptyList(),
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
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.l)) {
      ChoiceList(
        items.map { it.title },
        chosen,
        texts.list,
        LIST_HEIGHT,
        onChoose = { chosen = it },
        onActivate = onGo,
        modifier = Modifier.width(LIST_WIDTH),
      )
      Column(
        Modifier.width(DETAILS_WIDTH),
        verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
      ) {
        MapFrame(texts.preview) { preview(chosen) }
        ComparisonTable(items[chosen].comparisons, texts)
      }
    }
  }
}

@Composable
private fun ComparisonTable(comparisons: List<Comparison>, texts: TimeTravelTexts) {
  Column(verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s)) {
    TableRow("", texts.then, texts.now, FontWeight.SemiBold)
    comparisons.forEach { TableRow(it.name, it.then, it.now, FontWeight.Normal) }
  }
}

@Composable
private fun TableRow(name: String, then: String, now: String, weight: FontWeight) {
  Row {
    listOf(name, then, now).forEach {
      Text(
        it,
        Modifier.width(COLUMN_WIDTH),
        style = MicropolisTheme.type.body,
        fontWeight = weight,
      )
    }
  }
}
