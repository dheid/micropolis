package micropolisj.presentation.compose.demand

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.CityListener
import micropolisj.gameplay.DemandView
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.gameplay.event.Sound
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.demand.DemandBar
import micropolisj.presentation.client.demand.DemandBars
import micropolisj.presentation.client.demand.DemandZone
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

private const val OPAQUE = 0xFF000000.toInt()

/** The colors of the bars and their outline, as the Swing look defines them. */
public class DemandColors(
  public val residential: Color,
  public val commercial: Color,
  public val industrial: Color,
  public val outline: Color,
) {
  internal fun of(zone: DemandZone): Color =
    when (zone) {
      DemandZone.RESIDENTIAL -> residential
      DemandZone.COMMERCIAL -> commercial
      DemandZone.INDUSTRIAL -> industrial
    }

  public companion object {
    /** The demand colors of [theme] ([InterfaceColors]). */
    public fun forTheme(theme: InterfaceTheme): DemandColors {
      val colors = InterfaceColors.forTheme(theme)

      fun color(key: String): Color = Color(OPAQUE or colors.getValue(key))
      return DemandColors(
        residential = color("Micropolis.demand.residential"),
        commercial = color("Micropolis.demand.commercial"),
        industrial = color("Micropolis.demand.industrial"),
        outline = color("Micropolis.demand.outline"),
      )
    }
  }
}

/** What the gauge shows of a demand: the bars and the level of each zone, from the valves. */
internal data class DemandReading(val bars: List<DemandBar>, val levels: List<Int>) {
  companion object {
    fun of(demand: DemandView): DemandReading {
      val valves = listOf(demand.resValve, demand.comValve, demand.indValve)
      return DemandReading(
        DemandBars.barsOf(demand),
        DemandZone.entries.zip(valves) { zone, valve -> DemandBars.level(zone, valve) },
      )
    }
  }
}

/** The demand of a city and the events that tell when it changed. */
internal class ShownDemand(val demand: DemandView, val events: CityEventSource)

/**
 * The demand gauge of the status bar: the picture [background] with a bar for each zone, which
 * opens the evaluation with [onClick]. A bar grows up for demand and down for surplus, and the
 * zones are named by the picture; screen readers hear the level of each zone.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DemandGauge(
  shown: ShownDemand,
  background: ImageBitmap,
  colors: DemandColors,
  onClick: () -> Unit,
) {
  val reading by
    rememberModelState(shown, { DemandReading.of(it.demand) }) { model, changed ->
      val listener = RedrawOnDemand(changed)
      model.events.subscribe(listener)
      val detach: () -> Unit = { model.events.unsubscribe(listener) }
      detach
    }
  val names = DemandZone.entries.map { guiText("menu.zones.$it") }
  val levels = names.zip(reading.levels) { name, level -> "$name: $level" }.joinToString(", ")
  val tip = guiText("main.demand_tooltip")
  TooltipBox(
    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
    tooltip = { PlainTooltip { Text(tip) } },
    state = rememberTooltipState(),
  ) {
    var focused by remember { mutableStateOf(false) }
    val ring =
      if (focused)
        Modifier.border(MicropolisTheme.sizes.focusRing, MaterialTheme.colorScheme.primary)
      else Modifier
    val name = guiText("main.demand_accessible")
    DemandPicture(
      reading.bars,
      background,
      colors,
      ring
        .pointerHoverIcon(PointerIcon.Hand)
        .onFocusChanged { focused = it.isFocused }
        .clickable(role = Role.Button, onClick = onClick)
        .semantics {
          // the desktop hands no state description to screen readers
          contentDescription = "$name. $levels"
        },
    )
  }
}

/** Draws the picture and the bars of the gauge at one density pixel per picture pixel. */
@Composable
internal fun DemandPicture(
  bars: List<DemandBar>,
  background: ImageBitmap,
  colors: DemandColors,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier.size(background.width.dp, background.height.dp)) {
    val unit = size.width / background.width
    drawImage(
      background,
      dstOffset = IntOffset.Zero,
      dstSize = IntSize(size.width.toInt(), size.height.toInt()),
      filterQuality = FilterQuality.None,
    )
    for (bar in bars) {
      val topLeft = Offset(bar.left() * unit, bar.top() * unit)
      val extent = Size(bar.width() * unit, bar.height() * unit)
      drawRect(colors.of(bar.zone()), topLeft, extent)
      // Swing draws the outline through the centers of the pixels, one pixel beyond the fill
      val outline = topLeft + Offset(unit / 2, unit / 2)
      drawRect(colors.outline, outline, extent, style = Stroke(unit))
    }
  }
}

/** Tells the gauge to read the demand again. */
private class RedrawOnDemand(private val changed: () -> Unit) : CityListener {
  override fun demandChanged() = changed()

  override fun cityMessage(message: MicropolisMessage, loc: CityLocation?) = Unit

  override fun citySound(sound: Sound, loc: CityLocation) = Unit

  override fun fundsChanged() = Unit

  override fun optionsChanged() = Unit
}
