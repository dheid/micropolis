package micropolisj.presentation.compose.status

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import micropolisj.presentation.compose.PixelImage
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.focus.insideFocusRing
import micropolisj.presentation.compose.selection.SELECTION_BAR_GAP
import micropolisj.presentation.compose.selection.SELECTION_BAR_SPACE
import micropolisj.presentation.compose.selection.SelectionBar
import micropolisj.presentation.compose.theme.MicropolisTheme
import micropolisj.presentation.compose.tooltip.HoverTip

private val BUTTON_WIDTH = 38.dp

// the picture of a speed at 100 %, in the units of the Swing icon it replaces
private const val ICON_WIDTH = 22f
private const val ICON_HEIGHT = 12f
private const val CHEVRON_WIDTH = 4f
private const val CHEVRON_STEP = 4f
private const val CHEVRON_STROKE = 1.5f
private const val BAR_WIDTH = 4f
private val PAUSE_BAR_STARTS = listOf(6f, 13f)

/** The texts of the status bar: values, their labels and the descriptions screen readers say. */
public data class StatusTexts(
  /** The name of the city, empty for none. */
  val cityName: String,
  val dateLabel: String,
  val date: String,
  val fundsLabel: String,
  val funds: String,
  val fundsDescription: String,
  val cashFlow: String,
  val cashFlowDescription: String,
  val populationLabel: String,
  val population: String,
  val openBudget: String,
  val speedLabel: String,
  val slots: StatusSlots,
)

/**
 * One speed button: its [name] (also what a screen reader says), the [chevrons] of its picture (0
 * is the pause), whether it is the [selected] one, and what a click does.
 */
public class SpeedChoice(
  public val name: String,
  public val chevrons: Int,
  public val selected: Boolean,
  public val onChoose: () -> Unit,
)

/**
 * The row above the map in groups parted by dividers: name, date, funds with their change,
 * population, then the budget icon and the [speeds] as a group of radio buttons. A click on the
 * funds or on the [budgetIcon] calls [onOpenBudget]; [modifier] is for the caller. The demand
 * display on the left is not part of it.
 */
@Composable
public fun StatusBarContent(
  texts: StatusTexts,
  speeds: List<SpeedChoice>,
  budgetIcon: ImageBitmap,
  modifier: Modifier = Modifier,
  onOpenBudget: () -> Unit,
) {
  Row(
    modifier.fillMaxWidth().padding(horizontal = MicropolisTheme.spacing.s),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // measured after the buttons, so that a bar that is too narrow cuts values and not buttons
    Row(Modifier.weight(1f).clipToBounds(), verticalAlignment = Alignment.CenterVertically) {
      Values(texts, onOpenBudget)
    }
    GroupDivider()
    BarControl(texts.openBudget, texts.openBudget, outline = null, onOpenBudget) {
      PixelImage(
        budgetIcon,
        // the art stays sharp: one pixel of it covers as many screen pixels as the interface is
        // scaled
        LocalDensity.current.density.roundToInt().coerceAtLeast(1),
      )
    }
    Row(
      Modifier.padding(start = MicropolisTheme.spacing.xs).selectableGroup().semantics {
        contentDescription = texts.speedLabel
      },
      horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    ) {
      speeds.forEach { SpeedButton(it) }
    }
  }
}

@Composable
private fun RowScope.Values(texts: StatusTexts, onOpenBudget: () -> Unit) {
  if (texts.cityName.isNotEmpty()) {
    // the window title has the name too, so it gives way before a value is cut
    Text(
      texts.cityName,
      Modifier.weight(1f, fill = false),
      fontWeight = FontWeight.SemiBold,
      overflow = TextOverflow.Ellipsis,
      maxLines = 1,
    )
    GroupDivider()
  }
  Labeled(texts.dateLabel) { SlotText(texts.date, texts.slots.dates, TextAlign.Start) }
  GroupDivider()
  Funds(texts, onOpenBudget)
  GroupDivider()
  Labeled(texts.populationLabel) {
    SlotText(texts.population, texts.slots.populations, TextAlign.End)
  }
}

@Composable
private fun Funds(texts: StatusTexts, onOpenBudget: () -> Unit) {
  Labeled(texts.fundsLabel) {
    BarControl(
      texts.openBudget,
      texts.fundsDescription,
      BorderStroke(MicropolisTheme.sizes.divider, MaterialTheme.colorScheme.outline),
      onOpenBudget,
    ) {
      SlotText(texts.funds, texts.slots.funds, TextAlign.End)
      // only a picture of "this opens something", which the role of the button already says
      Text("▸", Modifier.clearAndSetSemantics {})
    }
  }
  SlotText(
    texts.cashFlow,
    texts.slots.cashFlows,
    TextAlign.End,
    Modifier.padding(start = MicropolisTheme.spacing.s).semantics {
      contentDescription = texts.cashFlowDescription
    },
  )
}

@Composable
private fun GroupDivider() {
  VerticalDivider(
    Modifier.padding(horizontal = MicropolisTheme.spacing.s).height(MicropolisTheme.sizes.target),
    thickness = MicropolisTheme.sizes.divider,
    color = MaterialTheme.colorScheme.outlineVariant,
  )
}

@Composable
private fun Labeled(label: String, value: @Composable () -> Unit) {
  // one node, so that a screen reader reads the value with its name
  Row(
    Modifier.semantics(mergeDescendants = true) {},
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, Modifier.padding(end = MicropolisTheme.spacing.xs), maxLines = 1)
    value()
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpeedButton(speed: SpeedChoice) {
  val scheme = MaterialTheme.colorScheme
  val fill = if (speed.selected) scheme.primary else Color.Transparent
  val color = if (speed.selected) scheme.onPrimary else LocalContentColor.current
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(SELECTION_BAR_GAP),
  ) {
    HoverTip(speed.name, TooltipAnchorPosition.Below) { tipFocus ->
      Box(
        tipFocus
          .size(BUTTON_WIDTH, MicropolisTheme.sizes.control - SELECTION_BAR_SPACE)
          .focusRing()
          .semantics { contentDescription = speed.name }
          .selectable(selected = speed.selected, role = Role.RadioButton, onClick = speed.onChoose)
          .insideFocusRing()
          .background(fill),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(Modifier.size(ICON_WIDTH.dp, ICON_HEIGHT.dp)) { drawSpeed(speed.chevrons, color) }
      }
    }
    SelectionBar(speed.selected, ICON_WIDTH.dp)
  }
}

private fun DrawScope.drawSpeed(chevrons: Int, color: Color) {
  val unit = size.width / ICON_WIDTH
  if (chevrons == 0) {
    PAUSE_BAR_STARTS.forEach {
      drawRect(
        color,
        Offset(it * unit, 0f),
        androidx.compose.ui.geometry.Size(BAR_WIDTH * unit, size.height),
      )
    }
    return
  }
  val width = (chevrons - 1) * CHEVRON_STEP + CHEVRON_WIDTH
  val left = (ICON_WIDTH - width) / 2f
  repeat(chevrons) { index ->
    val start = left + index * CHEVRON_STEP
    val chevron =
      Path().apply {
        moveTo(start * unit, unit)
        lineTo((start + CHEVRON_WIDTH) * unit, ICON_HEIGHT / 2f * unit)
        lineTo(start * unit, (ICON_HEIGHT - 1f) * unit)
      }
    drawPath(chevron, color, style = Stroke(CHEVRON_STROKE * unit))
  }
}
