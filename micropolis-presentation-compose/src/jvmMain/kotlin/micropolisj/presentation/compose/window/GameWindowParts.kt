package micropolisj.presentation.compose.window

import micropolisj.presentation.client.layout.FoldingPart
import micropolisj.presentation.compose.demand.DemandGaugePanel
import micropolisj.presentation.compose.graph.GraphPanel
import micropolisj.presentation.compose.map.CityMapPanel
import micropolisj.presentation.compose.sidepanel.SidePanel
import micropolisj.presentation.compose.status.StatusBar
import micropolisj.presentation.compose.tools.ToolPalettePanel

/**
 * The parts that the main window lays out: the [demand] gauge and the [status] bar at the top, the
 * [tools] left of the [map], the [graphs] below it, folded at first, and the [side] panel on the
 * right. Each part draws in its own theme and interface size (`Appearance`).
 */
public class GameWindowParts(
  internal val demand: DemandGaugePanel,
  internal val status: StatusBar,
  internal val tools: ToolPalettePanel,
  internal val map: CityMapPanel,
  internal val graphs: GraphPanel,
  internal val side: SidePanel,
) {
  internal val toolsFold: FoldingPart = FoldingPart.fixedSize()
  internal val graphsFold: FoldingPart = FoldingPart.foldedAtFirst()
  internal val sideFold: FoldingPart = FoldingPart.resizable()
}
