package micropolisj.presentation.compose.demand

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.DemandView
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.demand.DemandBars
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.loadGameImage

private const val BACKGROUND = "/game-images/icons/demandg.png"

/**
 * The demand gauge, which the status bar shows. It draws the demand of the city given to [setCity]
 * and runs the action of [onActivate] when the player clicks it or presses Enter or Space.
 */
public class DemandGaugePanel(theme: InterfaceTheme, zoom: Float) : Appearance {
  private var onActivate by mutableStateOf<Runnable?>(null)
  private var shown by mutableStateOf<ShownDemand?>(null)
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The gauge, as the status bar lays it out. */
  @Composable
  internal fun Content() {
    val background = remember { loadGameImage(BACKGROUND) }
    InterfaceScale(currentZoom) {
      MicropolisTheme(currentTheme) {
        Box(Modifier.size(DemandBars.PICTURE_WIDTH.dp, DemandBars.PICTURE_HEIGHT.dp)) {
          shown?.let {
            DemandGauge(it, background, DemandColors.forTheme(currentTheme), { onActivate?.run() })
          }
        }
      }
    }
  }

  /** Shows the demand of another city; the gauge stops listening to the previous one. */
  public fun setCity(demand: DemandView, events: CityEventSource) {
    shown = ShownDemand(demand, events)
  }

  /** Runs [action] when the player clicks the gauge or presses Enter or Space on it. */
  public fun onActivate(action: Runnable) {
    onActivate = action
  }

  /** Draws the gauge in the colors of [theme] and at the interface size [zoom]. */
  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
  }
}
