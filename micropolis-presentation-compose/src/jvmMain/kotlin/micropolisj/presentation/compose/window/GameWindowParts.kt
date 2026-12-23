package micropolisj.presentation.compose.window

import micropolisj.presentation.client.keys.GameKeys
import micropolisj.presentation.client.keys.MapDragKey
import micropolisj.presentation.client.layout.FoldingPart
import micropolisj.presentation.client.menu.MainMenu
import micropolisj.presentation.client.photo.PhotoMode
import micropolisj.presentation.client.tutorial.Tutorial
import micropolisj.presentation.compose.demand.DemandGaugePanel
import micropolisj.presentation.compose.graph.GraphPanel
import micropolisj.presentation.compose.map.CityMapPanel
import micropolisj.presentation.compose.sidepanel.SidePanel
import micropolisj.presentation.compose.status.StatusBar
import micropolisj.presentation.compose.tools.ToolPalettePanel

/**
 * The parts that the main window lays out: the [status] bar at the top with the [demand] gauge in
 * it, the [tools] left of the [map], the [graphs] below it, folded at first, and the [side] panel
 * on the right. Each part draws in its own theme and interface size (`Appearance`). The [keys]
 * react to the keys of the window, the Space key held over the map ([drag]) drags it, the [menu] is
 * its menu bar. The [tutorial] shows its step on the map and marks a tool. A window may read the
 * [map], the [menu] and the [tutorial].
 */
public class GameWindowParts(
  internal val demand: DemandGaugePanel,
  internal val status: StatusBar,
  internal val tools: ToolPalettePanel,
  public val map: CityMapPanel,
  internal val graphs: GraphPanel,
  internal val side: SidePanel,
  internal val keys: GameKeys,
  internal val drag: MapDragKey,
  public val menu: MainMenu,
  public val tutorial: Tutorial,
) {
  internal val toolsFold: FoldingPart = side.views.tools
  internal val graphsFold: FoldingPart = side.views.graphs
  internal val sideFold: FoldingPart = side.views.side
  internal val photo: PhotoMode = side.views.photo
}
