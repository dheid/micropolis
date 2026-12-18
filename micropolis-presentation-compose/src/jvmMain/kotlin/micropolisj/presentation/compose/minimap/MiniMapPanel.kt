package micropolisj.presentation.compose.minimap

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.awt.ComposePanel
import java.awt.Dimension
import kotlin.math.roundToInt
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.minimap.MiniMapLayout
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.forwardShortcuts

/**
 * The small map of [model] in a Swing [panel], for the side panel. Its width is that of the side
 * panel at the interface size [zoom], and its height follows the proportions of the city.
 */
public class MiniMapPanel(public val model: MiniMapModel, theme: InterfaceTheme, zoom: Float) :
  Appearance {
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The panel that the side panel lays out. */
  public val panel: ComposePanel = ComposePanel()

  init {
    panel.setContent {
      InterfaceScale(currentZoom) { MicropolisTheme(currentTheme) { MiniMapScreen(model) } }
    }
    forwardShortcuts(panel)
    setAppearance(theme, zoom)
  }

  /** Draws the map in the colors of [theme] and at the interface size [zoom]. */
  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
    val tiles = model.city.tiles()
    panel.preferredSize =
      Dimension(
        (MiniMapLayout.WIDTH * zoom).roundToInt(),
        (MiniMapLayout.heightFor(tiles.width, tiles.height) * zoom).roundToInt(),
      )
    panel.revalidate()
  }
}
