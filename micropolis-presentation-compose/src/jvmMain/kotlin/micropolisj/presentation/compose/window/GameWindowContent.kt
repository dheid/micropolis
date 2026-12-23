package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.layout.WindowLayout
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.flow.TrafficMapWatch
import micropolisj.presentation.compose.graph.GRAPHS_HEIGHT
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.photo.PhotoBar
import micropolisj.presentation.compose.sidepanel.SIDE_PANEL_WIDTH
import micropolisj.presentation.compose.status.STATUS_BAR_HEIGHT
import micropolisj.presentation.compose.status.STATUS_BAR_WIDTH
import micropolisj.presentation.compose.theme.DEFAULT_SIZES
import micropolisj.presentation.compose.title.TitleScreen
import micropolisj.presentation.compose.tools.PALETTE_WIDTH
import micropolisj.presentation.compose.tutorial.TutorialCard

/** The room the parts of the window need, with or without a menu bar of its own. */
internal fun windowLayout(menuBar: Boolean): WindowLayout =
  WindowLayout(
    if (menuBar) DEFAULT_SIZES.control.value.toInt() else 0,
    STATUS_BAR_HEIGHT,
    STATUS_BAR_WIDTH,
    PALETTE_WIDTH,
    SIDE_PANEL_WIDTH,
    GRAPHS_HEIGHT,
    DIVIDER_THICKNESS,
  )

/**
 * The content of the main window in the colors of [theme] at the interface size [zoom]: the
 * [menuBar] at the top, where the system has none of its own, and the [parts] below it, as
 * [GameWindowLayout] lays them out. The [title] city, if given, shows over the map.
 */
@Composable
internal fun GameWindowContent(
  parts: GameWindowParts,
  menuBar: @Composable () -> Unit,
  layout: WindowLayout,
  theme: InterfaceTheme,
  zoom: Float,
  picture: WindowPicture = remember { WindowPicture() },
  title: TitleScreen? = null,
) {
  MicropolisTheme(theme) {
    picture.PlainWhileTaken {
      PhotoSwitch(
        parts.photo,
        PhotoSlots(
          map = { parts.map.Content() },
          bar = { InterfaceScale(zoom) { PhotoBar(parts.photo, parts.photo::save) } },
        ),
        onShown = {
          parts.map.state.framing = it
          // the keys of the framed map and its arrow keys act at once
          if (it) parts.map.state.takeFocus()
        },
      ) {
        TrafficMapWatch(parts.side.views.miniMap, parts.map.state)
        GameWindowLayout(
          WindowSlots(
            menuBar = { InterfaceScale(zoom) { menuBar() } },
            status = { parts.status.Content { parts.demand.Content() } },
            tools = { parts.tools.Content(parts.map.state.graphics, parts.tutorial) },
            map = {
              Box(propagateMinConstraints = true) {
                MapWithNotice(
                  { parts.map.Content() },
                  { parts.side.Notice(parts.map.state.graphics, parts.map.state::takeFocus) },
                  {
                    InterfaceScale(zoom) {
                      TutorialCard(
                        parts.tutorial,
                        { theme },
                        onClosed = parts.map.state::takeFocus,
                        onGoOn = parts.map.state::takeFocus,
                      )
                    }
                  },
                )
                // the living city behind the welcome dialog, over the still empty map
                title?.Content()
              }
            },
            graphs = { parts.graphs.Content() },
            side = {
              parts.side.Content(
                parts.map.state.graphics,
                parts.map.state.smoothOverlay,
                parts.map.state.miniMapLook(),
              )
            },
          ),
          WindowFolds(parts.toolsFold, parts.graphsFold, parts.sideFold),
          layout,
          zoom,
          Modifier.pictured(picture, MaterialTheme.colorScheme.surface),
        )
      }
    }
  }
}

/**
 * The status bar below the menu bar, below it the map between the tools and the side panel, with
 * the graphs below it. The tools, the graphs and the side panel fold away on their dividers; in a
 * window that is too small for all of them, as [layout] says, the side panel and the graphs make
 * room.
 */
@Composable
internal fun GameWindowLayout(
  slots: WindowSlots,
  folds: WindowFolds,
  layout: WindowLayout,
  zoom: Float,
  modifier: Modifier = Modifier,
) {
  val toolsName = guiText("main.tools_caption")
  val graphsName = guiText("main.graphs")
  val sideName = guiText("side.panel")
  val divider = (DIVIDER_THICKNESS * zoom).dp
  BoxWithConstraints(modifier.fillMaxSize()) {
    // before the splits read them; fitting again with the same size changes nothing
    folds.side.fitWindow(layout.crowdsSidePanel(maxWidth.value.roundToInt(), zoom))
    folds.graphs.fitWindow(layout.crowdsGraphs(maxHeight.value.roundToInt(), zoom))
    Column(Modifier.fillMaxSize()) {
      slots.menuBar()
      ChromeDivider()
      Box(
        Modifier.fillMaxWidth().height((STATUS_BAR_HEIGHT * zoom).dp),
        propagateMinConstraints = true,
      ) {
        slots.status()
      }
      ChromeDivider()
      Box(Modifier.weight(1f).fillMaxWidth(), propagateMinConstraints = true) {
        FoldingSplit(
          folds.side,
          PartSide.RIGHT,
          (SIDE_PANEL_WIDTH * zoom).dp,
          sideName,
          divider,
          slots.side,
        ) {
          FoldingSplit(
            folds.tools,
            PartSide.LEFT,
            (PALETTE_WIDTH * zoom).dp,
            toolsName,
            divider,
            slots.tools,
          ) {
            FoldingSplit(
              folds.graphs,
              PartSide.BOTTOM,
              (GRAPHS_HEIGHT * zoom).dp,
              graphsName,
              divider,
              slots.graphs,
              slots.map,
            )
          }
        }
      }
    }
  }
}

/** The line between the bars at the top of the window and what lies below them. */
@Composable
private fun ChromeDivider() {
  HorizontalDivider(
    thickness = DEFAULT_SIZES.divider,
    color = MaterialTheme.colorScheme.outlineVariant,
  )
}
