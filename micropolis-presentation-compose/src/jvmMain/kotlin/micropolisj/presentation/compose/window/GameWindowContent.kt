package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.graph.GRAPHS_HEIGHT
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.sidepanel.SIDE_PANEL_WIDTH
import micropolisj.presentation.compose.status.STATUS_BAR_HEIGHT
import micropolisj.presentation.compose.tools.PALETTE_WIDTH

/**
 * The content of the main window in the colors of [theme] at the interface size [zoom]: the
 * [menuBar] at the top, where the system has none of its own, the status bar below it, below it the
 * map between the tools and the side panel, with the graphs below it. The tools, the graphs and the
 * side panel fold away on their dividers.
 */
@Composable
internal fun GameWindowContent(
  parts: GameWindowParts,
  menuBar: @Composable () -> Unit,
  theme: InterfaceTheme,
  zoom: Float,
) {
  val toolsName = guiText("main.tools_caption")
  val graphsName = guiText("main.graphs")
  val sideName = guiText("side.panel")
  val divider = (DIVIDER_THICKNESS * zoom).dp
  MicropolisTheme(theme) {
    Column(Modifier.fillMaxSize()) {
      InterfaceScale(zoom) { menuBar() }
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        parts.demand.Content()
        Box(
          Modifier.weight(1f).height((STATUS_BAR_HEIGHT * zoom).dp),
          propagateMinConstraints = true,
        ) {
          parts.status.Content()
        }
      }
      Box(Modifier.weight(1f).fillMaxWidth(), propagateMinConstraints = true) {
        FoldingSplit(
          parts.sideFold,
          PartSide.RIGHT,
          (SIDE_PANEL_WIDTH * zoom).dp,
          sideName,
          divider,
          { parts.side.Content() },
        ) {
          FoldingSplit(
            parts.toolsFold,
            PartSide.LEFT,
            (PALETTE_WIDTH * zoom).dp,
            toolsName,
            divider,
            { parts.tools.Content() },
          ) {
            FoldingSplit(
              parts.graphsFold,
              PartSide.BOTTOM,
              (GRAPHS_HEIGHT * zoom).dp,
              graphsName,
              divider,
              { parts.graphs.Content() },
            ) {
              parts.map.Content()
            }
          }
        }
      }
    }
  }
}
