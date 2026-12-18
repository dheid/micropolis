package micropolisj.presentation.compose.graph

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.awt.ComposePanel
import java.awt.Dimension
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.statistics.HistoryView
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.forwardShortcuts

private const val HEIGHT = 176
private const val WIDTH = 480

/**
 * The graphs of a city in a Swing [panel], which the window folds below the map. Java cannot build
 * the composable lambda that `setContent` takes, so this class hosts it.
 */
public class GraphPanel(
  history: HistoryView,
  events: CityEventSource,
  theme: InterfaceTheme,
  zoom: Float,
) : Appearance {
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The state of the graphs; its `showCity` shows the history of another city. */
  public val board: GraphBoard = GraphBoard(history, events)

  /** The panel for the layout of the window. */
  public val panel: ComposePanel = ComposePanel()

  init {
    panel.setContent {
      InterfaceScale(currentZoom) { GraphScreen(board, currentTheme) }
    }
    forwardShortcuts(panel)
    setAppearance(theme, zoom)
  }

  /** Draws the graphs in the colors of [theme] and at the interface size [zoom]. */
  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
    panel.preferredSize = Dimension((WIDTH * zoom).toInt(), (HEIGHT * zoom).toInt())
    panel.revalidate()
  }
}
