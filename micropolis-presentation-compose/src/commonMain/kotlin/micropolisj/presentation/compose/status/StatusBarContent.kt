package micropolisj.presentation.compose.status

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.focus.insideFocusRing
import micropolisj.presentation.compose.selection.SELECTION_BAR_GAP
import micropolisj.presentation.compose.selection.SELECTION_BAR_SPACE
import micropolisj.presentation.compose.selection.SelectionBar
import micropolisj.presentation.compose.theme.MicropolisTheme
import micropolisj.presentation.compose.tooltip.HoverTip

private val BUTTON_WIDTH = 38.dp
private val TRACK_PADDING = 3.dp
private val SEGMENT_GAP = 2.dp
private val TRACK_SHAPE = RoundedCornerShape(8.dp)
private val SEGMENT_SHAPE = RoundedCornerShape(6.dp)

// a narrower bar leaves out the cash flow, which the budget shows, and moves its parts closer, so
// that the rest stays whole, with the wider fonts of some systems too
private val FULL_WIDTH = 1000.dp

// the progress to the next city class is extra, so it shows only where all values fit beside it
private val PROGRESS_BAR_WIDTH = 1240.dp

// a fixed column, so that the values after it do not move when the numbers change
private val PROGRESS_WIDTH = 140.dp
private val PROGRESS_LINE = 3.dp

// how much of the text color tints the track of the speeds, so that it sets off from the bar
private const val TRACK_TINT = 0.07f

// the picture of a speed at 100 %, in the units of the Swing icon it replaces
private const val ICON_WIDTH = 22f
private const val ICON_HEIGHT = 12f
private const val CHEVRON_WIDTH = 4f
private const val CHEVRON_STEP = 4f
private const val CHEVRON_STROKE = 1.5f
private const val BAR_WIDTH = 4f
private val PAUSE_BAR_STARTS = listOf(6f, 13f)

/** The texts of the status bar: values, their captions and the descriptions screen readers say. */
public data class StatusTexts(
  /** The name of the city, empty for none. */
  val cityName: String,
  /** The category of the city and the game level, shown below the name. */
  val cityRank: String,
  val dateLabel: String,
  val date: String,
  val fundsLabel: String,
  val funds: String,
  val fundsDescription: String,
  val cashFlowLabel: String,
  val cashFlow: String,
  val cashFlowDescription: String,
  val populationLabel: String,
  val population: String,
  val openBudget: String,
  val speedLabel: String,
  val slots: StatusSlots,
  /** Tells that the game saves battery and so moves less smoothly; empty while it does not. */
  val batterySaving: String = "",
  /** The way to the next city class; null while it is switched off or there is no target. */
  val progress: ProgressTexts? = null,
)

/**
 * The progress to the next city class: caption and value, the whole sentence for the tooltip and
 * screen readers, and the [share] of the way, from 0 to 1.
 */
public data class ProgressTexts(
  val label: String,
  val value: String,
  val description: String,
  val share: Float,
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

/** The track behind the speeds in [scheme]: the chrome, tinted a little with the text color. */
internal fun speedTrack(scheme: ColorScheme): Color =
  scheme.onSurface.copy(alpha = TRACK_TINT).compositeOver(scheme.surfaceContainer)

/**
 * The bar above the map on the window chrome: name with category and level, then date, funds, their
 * change in the last year and population, each a caption over its value, then the [demand], and at
 * the end the [speeds] as one segmented control. A click on the funds calls [onOpenBudget];
 * [modifier] is for the caller.
 */
@Composable
public fun StatusBarContent(
  texts: StatusTexts,
  speeds: List<SpeedChoice>,
  modifier: Modifier = Modifier,
  demand: @Composable () -> Unit = {},
  onOpenBudget: () -> Unit,
) {
  BoxWithConstraints(modifier.fillMaxWidth().fillMaxHeight()) {
    val full = maxWidth >= FULL_WIDTH
    val edge = if (full) MicropolisTheme.spacing.m else MicropolisTheme.spacing.s
    val progress = texts.progress.takeIf { maxWidth >= PROGRESS_BAR_WIDTH }
    Row(
      Modifier.fillMaxWidth()
        .fillMaxHeight()
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .padding(horizontal = edge),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // measured after the speeds, so that a bar that is too narrow cuts values and not buttons
      Row(Modifier.weight(1f).clipToBounds(), verticalAlignment = Alignment.CenterVertically) {
        Values(texts, full, progress, onOpenBudget)
        GroupDivider(edge)
        demand()
      }
      BatterySavingNote(texts.batterySaving)
      Speeds(texts.speedLabel, speeds)
    }
  }
}

// words and not only a color, so that the player sees why the picture moves less smoothly
@Composable
private fun BatterySavingNote(note: String) {
  if (note.isNotEmpty()) {
    Text(
      note,
      Modifier.padding(start = MicropolisTheme.spacing.m),
      style = MicropolisTheme.type.caption,
      maxLines = 1,
    )
  }
}

@Composable
private fun RowScope.Values(
  texts: StatusTexts,
  full: Boolean,
  progress: ProgressTexts?,
  onOpenBudget: () -> Unit,
) {
  val edge = if (full) MicropolisTheme.spacing.m else MicropolisTheme.spacing.s
  val gap = if (full) MicropolisTheme.spacing.l else MicropolisTheme.spacing.m
  if (texts.cityName.isNotEmpty()) {
    // the window title has the name too, so it gives way before a value is cut
    Column(Modifier.weight(1f, fill = false).semantics(mergeDescendants = true) {}) {
      Text(
        texts.cityName,
        fontWeight = FontWeight.Bold,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
      )
      Text(
        texts.cityRank,
        style = MicropolisTheme.type.caption,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
      )
    }
    GroupDivider(edge)
  }
  if (progress != null) {
    Progress(progress)
    GroupDivider(edge)
  }
  Captioned(texts.dateLabel) { SlotText(texts.date, texts.slots.dates, TextAlign.Start) }
  Gap(gap)
  Funds(texts, onOpenBudget)
  Gap(gap)
  if (full) {
    CashFlow(texts)
    Gap(gap)
  }
  Captioned(texts.populationLabel) {
    SlotText(texts.population, texts.slots.populations, TextAlign.End)
  }
}

// focusable, so that the keyboard reaches the tooltip with the whole sentence too
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Progress(progress: ProgressTexts) {
  val scheme = MaterialTheme.colorScheme
  HoverTip(progress.description, TooltipAnchorPosition.Below) { tipFocus ->
    Column(
      tipFocus.width(PROGRESS_WIDTH).focusRing().focusable().semantics(mergeDescendants = true) {
        contentDescription = progress.description
      }
    ) {
      Text(
        progress.label,
        style = MicropolisTheme.type.caption,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
      )
      Text(
        progress.value,
        fontWeight = FontWeight.Bold,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
      )
      // only a picture of the value above it, so it has no semantics of its own
      Canvas(Modifier.fillMaxWidth().height(PROGRESS_LINE)) {
        drawRect(scheme.outlineVariant)
        drawRect(scheme.primary, size = size.copy(width = size.width * progress.share))
      }
    }
  }
}

@Composable
private fun CashFlow(texts: StatusTexts) {
  Captioned(
    texts.cashFlowLabel,
    Modifier.semantics { contentDescription = texts.cashFlowDescription },
  ) {
    SlotText(texts.cashFlow, texts.slots.cashFlows, TextAlign.End)
  }
}

@Composable
private fun Funds(texts: StatusTexts, onOpenBudget: () -> Unit) {
  val scheme = MaterialTheme.colorScheme
  BarControl(
    texts.openBudget,
    texts.fundsDescription,
    onOpenBudget,
  ) {
    // the accent color marks the value that opens something, as it marks links
    Captioned(texts.fundsLabel) {
      SlotText(texts.funds, texts.slots.funds, TextAlign.End, color = scheme.primary)
    }
    // only a picture of "this opens something", which the role of the button already says
    Text(
      "›",
      Modifier.clearAndSetSemantics {},
      color = scheme.primary,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun Gap(width: Dp) {
  Box(Modifier.size(width, MicropolisTheme.spacing.xs))
}

@Composable
private fun GroupDivider(padding: Dp) {
  VerticalDivider(
    Modifier.padding(horizontal = padding).height(MicropolisTheme.sizes.control),
    thickness = MicropolisTheme.sizes.divider,
    color = MaterialTheme.colorScheme.outlineVariant,
  )
}

@Composable
private fun Captioned(
  caption: String,
  modifier: Modifier = Modifier,
  value: @Composable () -> Unit,
) {
  // one node, so that a screen reader reads the value with its caption
  Column(modifier.semantics(mergeDescendants = true) {}) {
    Text(caption, style = MicropolisTheme.type.caption, maxLines = 1)
    value()
  }
}

@Composable
private fun Speeds(label: String, speeds: List<SpeedChoice>) {
  Row(
    Modifier.padding(start = MicropolisTheme.spacing.m)
      .clip(TRACK_SHAPE)
      .background(speedTrack(MaterialTheme.colorScheme))
      .padding(TRACK_PADDING)
      .selectableGroup()
      .semantics { contentDescription = label },
    horizontalArrangement = Arrangement.spacedBy(SEGMENT_GAP),
  ) {
    speeds.forEach { SpeedButton(it) }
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
          .background(fill, SEGMENT_SHAPE),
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
