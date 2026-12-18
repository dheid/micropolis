package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.minimap.ViewFrame
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.guiTextOrNull
import micropolisj.presentation.compose.loadGameImage
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

private val ZONES =
  listOf(
    MapState.ALL,
    MapState.RESIDENTIAL,
    MapState.COMMERCIAL,
    MapState.INDUSTRIAL,
    MapState.TRANSPORT,
  )
private val OVERLAYS =
  listOf(
    MapState.POPDEN_OVERLAY,
    MapState.GROWTHRATE_OVERLAY,
    MapState.LANDVALUE_OVERLAY,
    MapState.CRIME_OVERLAY,
    MapState.POLLUTE_OVERLAY,
    MapState.TRAFFIC_OVERLAY,
    MapState.POWER_OVERLAY,
    MapState.FIRE_OVERLAY,
    MapState.POLICE_OVERLAY,
  )
private val MENU_HEIGHT = 36.dp
private val NAME_HEIGHT = 22.dp
private val LEGEND_HEIGHT = 14.dp
private val LEGEND_WIDTH = 93.dp
private val FOCUS_WIDTH = 2.dp

/** What the small map shows right now; it changes with the state, the city and the frame. */
private data class Shown(val city: MapSource, val state: MapState, val frame: ViewFrame)

/**
 * The small map of [model]: menus to choose the zones or the overlay, the name of the map and its
 * legend, and the whole city with the frame of the main map. A click or a drag moves the main map
 * there, the arrow keys move it while the small map has the focus.
 */
@Composable
public fun MiniMapScreen(model: MiniMapModel) {
  val shown by
    rememberModelState(
      model,
      read = { Shown(it.city, it.state, it.frame()) },
      attach = { source, changed ->
        val stop = source.subscribe { changed() }
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  Column(Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
    Row(Modifier.height(MENU_HEIGHT)) {
      MiniMapMenu("menu.zones", ZONES, shown.state, model::select)
      MiniMapMenu("menu.overlays", OVERLAYS, shown.state, model::select)
    }
    Caption(shown.state)
    MiniMapView(model, shown)
  }
}

@Composable
private fun MiniMapMenu(
  key: String,
  states: List<MapState>,
  chosen: MapState,
  choose: (MapState) -> Unit,
) {
  var open by remember { mutableStateOf(false) }
  val title = guiText(key)
  val names = states.associateWith { guiText("$key.$it") }
  Box {
    TextButton(onClick = { open = true }, modifier = Modifier.height(MENU_HEIGHT)) { Text(title) }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
      for (state in states) {
        DropdownMenuItem(
          text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              RadioButton(selected = state == chosen, onClick = null)
              Text(names.getValue(state), Modifier.padding(start = MicropolisTheme.spacing.xs))
            }
          },
          onClick = {
            choose(state)
            open = false
          },
          modifier =
            Modifier.semantics {
              role = Role.RadioButton
              selected = state == chosen
            },
        )
      }
    }
  }
}

// the name of the map is the text of its menu item, and some maps have a legend of colors
@Composable
private fun Caption(state: MapState) {
  val name = guiText(if (state in ZONES) "menu.zones.$state" else "menu.overlays.$state")
  val legend = guiTextOrNull("legend_image.$state")
  val image = remember(legend) { legend?.let { loadGameImage(it) } }
  // the colors alone would tell what they mean only to who sees them
  val description =
    guiText(if (state == MapState.GROWTHRATE_OVERLAY) "legend_text.change" else "legend_text.level")
  Column(Modifier.padding(horizontal = MicropolisTheme.spacing.xs)) {
    Text(
      name,
      Modifier.height(NAME_HEIGHT),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      style = MicropolisTheme.type.caption,
    )
    Box(Modifier.height(LEGEND_HEIGHT)) {
      image?.let {
        Image(
          it,
          contentDescription = description,
          modifier = Modifier.size(LEGEND_WIDTH, LEGEND_HEIGHT),
          filterQuality = FilterQuality.None,
        )
      }
    }
  }
}

@Composable
private fun MiniMapView(model: MiniMapModel, shown: Shown) {
  val tiles = shown.city.tiles()
  val locale = LocalGuiLocale.current
  val panKeys = remember(locale) { PanKeys(locale) }
  val focus = remember { FocusRequester() }
  var focused by remember { mutableStateOf(false) }
  var size by remember { mutableStateOf(IntSize.Zero) }
  val ring =
    if (focused) Modifier.border(FOCUS_WIDTH, MaterialTheme.colorScheme.primary) else Modifier
  val name = guiText("side.mini_map")
  MiniMapPicture(
    city = shown.city,
    state = shown.state,
    frame = shown.frame,
    modifier =
      Modifier.fillMaxWidth()
        .aspectRatio(tiles.width.toFloat() / tiles.height)
        .onSizeChanged { size = it }
        // the key handler and the focus observer wrap the focusable node, so they see its events
        .onKeyEvent { panKeys.handle(it, model) }
        .onFocusChanged { focused = it.isFocused }
        .focusRequester(focus)
        .focusable()
        .pointerInput(model) {
          // a press moves the view at once and a drag keeps moving it, with the primary button
          awaitPointerEventScope {
            while (true) {
              val event = awaitPointerEvent(PointerEventPass.Main)
              val change = event.changes.firstOrNull() ?: continue
              if (event.buttons.isPrimaryPressed) {
                if (change.pressed && !change.previousPressed) {
                  focus.requestFocus()
                }
                centerOn(model, change.position.x, change.position.y, size, tiles.width)
                change.consume()
              }
            }
          }
        }
        .then(ring)
        .semantics { contentDescription = name },
  )
}

// the place under the pointer, in tiles of the small map
private fun centerOn(model: MiniMapModel, x: Float, y: Float, size: IntSize, tilesWide: Int) {
  if (size.width > 0) {
    val perTile = size.width.toFloat() / tilesWide
    model.centerOn((x / perTile).toDouble(), (y / perTile).toDouble())
  }
}
