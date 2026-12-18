package micropolisj.presentation.compose.map

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.awt.ComposePanel
import java.awt.Dimension
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.foundation.timing.Scheduler
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.forwardKeys

/**
 * The large map of [city] in one Swing [panel], tiles [tileSize] pixels large, for the window. Its
 * [state] tells and moves what is shown; the keys the map does not use go on to the window.
 */
public class CityMapPanel(
  city: MapSource,
  tileSize: Int,
  scheduler: Scheduler,
  theme: InterfaceTheme,
  zoom: Float,
) : Appearance {
  /** What the map shows and how it reacts. */
  public val state: CityMapState = CityMapState(city, tileSize, scheduler)
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The panel that the window lays out. */
  public val panel: ComposePanel = ComposePanel()

  init {
    panel.setContent { MicropolisTheme(currentTheme) { CityMap(state, currentZoom) } }
    forwardKeys(panel)
    // Compose cannot measure a map that fills whatever it gets, so the window packs around the
    // whole map, as it did around the Swing drawing area, and its placement limits it to the screen
    val view = state.view
    panel.preferredSize = Dimension(view.columns * view.tileSize, view.rows * view.tileSize)
  }

  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
  }
}
