package micropolisj.presentation.compose.status

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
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
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.theme.MicropolisTheme
import micropolisj.presentation.compose.tooltip.HoverTip

// a narrower bar leaves out the cash flow, which the budget shows, and moves its parts closer, so
// that the rest stays whole, with the wider fonts of some systems too
private val FULL_WIDTH = 1000.dp

// the progress to the next city class is extra, so it shows only where all values fit beside it
private val PROGRESS_BAR_WIDTH = 1240.dp

// The segments for the light give way to all else, as the settings have the same switches. All
// values
// are whole beside them from 1117 dp on with Noto Sans and from 1192 dp on with the wider DejaVu
// Sans,
// measured in every language.
private val LIGHT_BAR_WIDTH = 1200.dp

// what the light needs more while the bar shows the note that the game saves battery, which takes
// up
// to 190 dp with DejaVu Sans
private val LIGHT_NOTE_ROOM = 190.dp

// what the light needs more while the progress shows; it takes 173 dp in every font
private val LIGHT_PROGRESS_ROOM = 175.dp

// what the words for the wind need beside the light; a narrower bar shows the arrow alone, beside
// the caption of the date, where it takes no width, and its tooltip says them
private val WIND_WORDS_ROOM = 180.dp

// a fixed column, so that the values after it do not move when the numbers change
private val PROGRESS_WIDTH = 140.dp
private val PROGRESS_LINE = 3.dp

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
  /** The way the wind blows; null while it has no effect. */
  val wind: WindTexts? = null,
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

/**
 * The bar above the map on the window chrome: name with category and level, then date, funds, their
 * change in the last year and population, each a caption over its value, then the [demand], and at
 * the end the [speeds] as one segmented control, left of them that for the [light] of the map (null
 * for none). A click on the funds calls [onOpenBudget]; [modifier] is for the caller.
 */
@Composable
public fun StatusBarContent(
  texts: StatusTexts,
  speeds: List<SpeedChoice>,
  modifier: Modifier = Modifier,
  demand: @Composable () -> Unit = {},
  light: LightChoices? = null,
  onOpenBudget: () -> Unit,
) {
  BoxWithConstraints(modifier.fillMaxWidth().fillMaxHeight()) {
    val full = maxWidth >= FULL_WIDTH
    val edge = if (full) MicropolisTheme.spacing.m else MicropolisTheme.spacing.s
    val progress = texts.progress.takeIf { maxWidth >= PROGRESS_BAR_WIDTH }
    val noteRoom = if (texts.batterySaving.isEmpty()) 0.dp else LIGHT_NOTE_ROOM
    val progressRoom = if (progress == null) 0.dp else LIGHT_PROGRESS_ROOM
    val shownLight = light?.takeIf { maxWidth >= LIGHT_BAR_WIDTH + noteRoom + progressRoom }
    val windWords = maxWidth >= LIGHT_BAR_WIDTH + WIND_WORDS_ROOM + noteRoom + progressRoom
    Row(
      Modifier.fillMaxWidth()
        .fillMaxHeight()
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .padding(horizontal = edge),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // measured after the speeds, so that a bar that is too narrow cuts values and not buttons
      Row(Modifier.weight(1f).clipToBounds(), verticalAlignment = Alignment.CenterVertically) {
        Values(texts, full, progress, windWords, onOpenBudget)
        GroupDivider(edge)
        demand()
      }
      BatterySavingNote(texts.batterySaving)
      shownLight?.let { Lights(it) }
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
  windWords: Boolean,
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
  Dated(texts, windWords)
  Gap(gap)
  texts.wind
    ?.takeIf { windWords }
    ?.let {
      WindIndicator(it, texts.slots.winds, words = true)
      Gap(gap)
    }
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

// without room for words the arrow of the wind sits in the line of the caption, which the date
// below is wider than
@Composable
private fun Dated(texts: StatusTexts, windWords: Boolean) {
  Column(Modifier.semantics(mergeDescendants = true) {}) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(texts.dateLabel, style = MicropolisTheme.type.caption, maxLines = 1)
      texts.wind
        ?.takeIf { !windWords }
        ?.let {
          Gap(MicropolisTheme.spacing.xs)
          WindIndicator(it, texts.slots.winds, words = false)
        }
    }
    SlotText(texts.date, texts.slots.dates, TextAlign.Start)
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
  BarTrack(label) {
    speeds.forEach { speed ->
      BarSegment(speed.name, speed.selected, speed.onChoose) { color ->
        Canvas(Modifier.size(ICON_WIDTH.dp, ICON_HEIGHT.dp)) { drawSpeed(speed.chevrons, color) }
      }
    }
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
