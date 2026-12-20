package micropolisj.presentation.compose.demand

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.setting.InterfaceColors
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.CityListener
import micropolisj.gameplay.DemandView
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.gameplay.event.Sound
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.demand.DemandBars
import micropolisj.presentation.client.demand.DemandZone
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme
import micropolisj.presentation.compose.tooltip.HoverTip

private const val OPAQUE = 0xFF000000.toInt()

/** The level that fills half the height of the bars, as long as the original draws the bars. */
private const val MAX_LEVEL = 16

private val BASELINE_WIDTH = 1.dp

/** The width of a bar. */
internal val DEMAND_BAR_WIDTH = 10.dp

/** The room between two bars. */
internal val DEMAND_BAR_GAP = 6.dp

/** The height of the bars' area: demand grows up from its middle, surplus down. */
internal val DEMAND_BARS_HEIGHT = 24.dp

/** The colors of the bars. */
public class DemandColors(
  public val residential: Color,
  public val commercial: Color,
  public val industrial: Color,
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
      )
    }
  }
}

/** The level of each zone of a demand, from the valves. */
internal data class DemandReading(val levels: List<Int>) {
  companion object {
    fun of(demand: DemandView): DemandReading {
      val valves = listOf(demand.resValve, demand.comValve, demand.indValve)
      return DemandReading(
        DemandZone.entries.zip(valves) { zone, valve -> DemandBars.level(zone, valve) }
      )
    }
  }
}

/** The demand of a city and the events that tell when it changed. */
internal class ShownDemand(val demand: DemandView, val events: CityEventSource)

/**
 * The demand of the status bar: a small bar for each zone with its letter below, which opens the
 * evaluation with [onClick]. A bar grows up for demand and down for surplus; screen readers hear
 * the level of each zone.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DemandGauge(shown: ShownDemand, colors: DemandColors, onClick: () -> Unit) {
  val reading by
    rememberModelState(shown, { DemandReading.of(it.demand) }) { model, changed ->
      val listener = RedrawOnDemand(changed)
      model.events.subscribe(listener)
      val detach: () -> Unit = { model.events.unsubscribe(listener) }
      detach
    }
  val names = DemandZone.entries.map { guiText("menu.zones.$it") }
  val levels = names.zip(reading.levels) { name, level -> "$name: $level" }.joinToString(", ")
  val name = guiText("main.demand_accessible")
  val tip = guiText("main.demand_tooltip")
  // the levels are read off the tip without telling the bars apart by their color
  HoverTip("$tip\n$levels", TooltipAnchorPosition.Below) { tipFocus ->
    DemandPicture(
      reading.levels,
      colors,
      tipFocus
        .pointerHoverIcon(PointerIcon.Hand)
        .focusRing()
        .clickable(role = Role.Button, onClick = onClick)
        .semantics {
          // the desktop hands no state description to screen readers
          contentDescription = "$name. $levels"
        },
    )
  }
}

/**
 * Draws a bar for each of the [levels] of the zones, each with the letter of its zone below, on the
 * chrome.
 */
@Composable
internal fun DemandPicture(levels: List<Int>, colors: DemandColors, modifier: Modifier = Modifier) {
  // on the chrome of the status bar, whatever surface the panel of the gauge lies on
  Row(
    modifier.background(MaterialTheme.colorScheme.surfaceContainer),
    horizontalArrangement = Arrangement.spacedBy(DEMAND_BAR_GAP),
  ) {
    DemandZone.entries.zip(levels) { zone, level ->
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val color = colors.of(zone)
        val baseline = MaterialTheme.colorScheme.onSurfaceVariant
        Canvas(Modifier.size(DEMAND_BAR_WIDTH, DEMAND_BARS_HEIGHT)) {
          val middle = size.height / 2
          val length = middle * level.coerceIn(-MAX_LEVEL, MAX_LEVEL) / MAX_LEVEL
          drawRect(color, Offset(0f, minOf(middle, middle - length)), Size(size.width, abs(length)))
          drawLine(baseline, Offset(0f, middle), Offset(size.width, middle), BASELINE_WIDTH.toPx())
        }
        Text(
          guiText("menu.zones.$zone.key"),
          Modifier.clearAndSetSemantics {},
          fontWeight = FontWeight.Bold,
          style = MicropolisTheme.type.caption.copy(color = MaterialTheme.colorScheme.onSurface),
        )
      }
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
