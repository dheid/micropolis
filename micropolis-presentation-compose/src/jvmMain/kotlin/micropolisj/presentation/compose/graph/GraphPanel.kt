package micropolisj.presentation.compose.graph

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.function.BooleanSupplier
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.statistics.HistoryView
import micropolisj.gameplay.view.CityEventSource
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.InterfaceScale

/** The height the graphs would like at an interface size of 100 %. */
internal const val GRAPHS_HEIGHT: Int = 176

/** The graphs of a city, which the window folds below the map, [GRAPHS_HEIGHT] high. */
public class GraphPanel(
  history: HistoryView,
  events: CityEventSource,
  modern: BooleanSupplier,
  theme: InterfaceTheme,
  zoom: Float,
) : Appearance {
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The state of the graphs; its `showCity` shows the history of another city. */
  public val board: GraphBoard = GraphBoard(history, events, modern)

  /** The graphs, as the window lays them out. */
  @Composable
  internal fun Content() {
    InterfaceScale(currentZoom) { GraphScreen(board, currentTheme) }
  }

  /** Draws the graphs in the colors of [theme] and at the interface size [zoom]. */
  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
  }
}
