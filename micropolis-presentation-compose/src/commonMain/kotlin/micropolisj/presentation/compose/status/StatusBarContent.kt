package micropolisj.presentation.compose.status

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import micropolisj.presentation.compose.PixelImage
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.focus.insideFocusRing
import micropolisj.presentation.compose.selection.SELECTION_BAR_GAP
import micropolisj.presentation.compose.selection.SELECTION_BAR_SPACE
import micropolisj.presentation.compose.selection.SelectionBar
import micropolisj.presentation.compose.theme.MicropolisTheme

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
 * The row above the map: name, date, funds, change of the funds and population, then the budget
 * icon and the [speeds] as a group of radio buttons. A click on the funds or on the [budgetIcon]
 * calls [onOpenBudget]; [modifier] is for the caller. The demand display on the left is not part of
 * it.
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
    if (texts.cityName.isNotEmpty()) {
      Text(texts.cityName, fontWeight = FontWeight.SemiBold)
    }
    Labeled(texts.dateLabel) { Text(texts.date) }
    Labeled(texts.fundsLabel) {
      Text(
        texts.funds,
        Modifier.focusRing()
          .semantics { contentDescription = texts.fundsDescription }
          .clickable(role = Role.Button, onClick = onOpenBudget),
      )
    }
    Text(
      texts.cashFlow,
      Modifier.padding(start = MicropolisTheme.spacing.xs).semantics {
        contentDescription = texts.cashFlowDescription
      },
    )
    Labeled(texts.populationLabel) { Text(texts.population) }
    Spacer(Modifier.weight(1f))
    PixelImage(
      budgetIcon,
      // the art stays sharp: one pixel of it covers as many screen pixels as the interface is
      // scaled
      LocalDensity.current.density.roundToInt().coerceAtLeast(1),
      Modifier.padding(horizontal = MicropolisTheme.spacing.xs)
        .focusRing()
        .semantics { contentDescription = texts.openBudget }
        .clickable(role = Role.Button, onClick = onOpenBudget),
    )
    Row(
      Modifier.selectableGroup().semantics { contentDescription = texts.speedLabel },
      horizontalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.xs),
    ) {
      speeds.forEach { SpeedButton(it) }
    }
  }
}

@Composable
private fun Labeled(label: String, value: @Composable () -> Unit) {
  // one node, so that a screen reader reads the value with its name
  Row(
    Modifier.padding(start = MicropolisTheme.spacing.m).semantics(mergeDescendants = true) {},
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, Modifier.padding(end = MicropolisTheme.spacing.xs))
    value()
  }
}

@Composable
private fun SpeedButton(speed: SpeedChoice) {
  val scheme = MaterialTheme.colorScheme
  val fill = if (speed.selected) scheme.primary else Color.Transparent
  val color = if (speed.selected) scheme.onPrimary else LocalContentColor.current
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(SELECTION_BAR_GAP),
  ) {
    Box(
      Modifier.size(BUTTON_WIDTH, MicropolisTheme.sizes.control - SELECTION_BAR_SPACE)
        .focusRing()
        .semantics { contentDescription = speed.name }
        .selectable(selected = speed.selected, role = Role.RadioButton, onClick = speed.onChoose)
        .insideFocusRing()
        .background(fill),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(Modifier.size(ICON_WIDTH.dp, ICON_HEIGHT.dp)) { drawSpeed(speed.chevrons, color) }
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
