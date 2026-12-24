package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.MapState
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.ZoneFilter
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.minimap.MiniMapShade
import micropolisj.presentation.client.minimap.ViewFrame
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * What the small map shows right now; it changes with the state, the filter, the city and the
 * frame.
 */
private data class Shown(
  val city: MapSource,
  val state: MapState,
  val filter: ZoneFilter,
  val frame: ViewFrame,
  val vehicles: Boolean,
  val mode: GameMode,
  val yearKnown: Boolean,
  val districts: List<MiniMapShade>,
  val weakPoints: List<CityLocation>,
)

/**
 * The small map of [model]: a chip with the name of the map that opens the maps of its group (the
 * group is chosen with [MiniMapGroups]), the legend, and the whole city with the frame of the main
 * map; with a [look] (the modern mode) and a GPU a shader draws the picture. A click or a drag
 * moves the main map there, the arrow keys move it while the small map has the focus. The zone
 * filter map has its sliders below it.
 */
@Composable
public fun MiniMapScreen(
  model: MiniMapModel,
  graphics: GraphicsSet = GraphicsSet.classic(),
  smoothOverlay: Boolean = false,
  look: MiniMapLook? = null,
) {
  val shown by
    rememberModelState(
      model,
      read = {
        Shown(
          it.city,
          it.state,
          it.filter,
          it.viewport.frame(),
          it.isShowingVehicles,
          it.mode,
          it.yearStart.isKnown,
          it.searches.districts.found,
          it.searches.weakPoints.found,
        )
      },
      attach = { source, changed ->
        val stop = source.subscribe { changed() }
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  Column(
    Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MicropolisTheme.spacing.s),
  ) {
    MapChoice(shown.state, shown.mode, shown.yearKnown, model::select)
    Box {
      MiniMapView(model, shown, graphics, smoothOverlay, look)
      if (shown.vehicles) {
        VehicleLayer(shown.city, Modifier.matchParentSize(), look)
      }
    }
    if (shown.vehicles) {
      VehicleLegend()
    }
    if (shown.state == MapState.FILTER_OVERLAY) {
      ZoneFilterPanel(shown.filter) { model.filter = it }
    }
  }
}

@Composable
private fun MiniMapView(
  model: MiniMapModel,
  shown: Shown,
  graphics: GraphicsSet,
  smoothOverlay: Boolean,
  look: MiniMapLook?,
) {
  val tiles = shown.city.tiles()
  val locale = LocalGuiLocale.current
  val panKeys = remember(locale) { PanKeys(locale) }
  val focus = remember { FocusRequester() }
  var focused by remember { mutableStateOf(false) }
  var size by remember { mutableStateOf(IntSize.Zero) }
  val ring =
    if (focused) Modifier.border(MicropolisTheme.sizes.focusRing, MaterialTheme.colorScheme.primary)
    else Modifier
  val name = guiText("side.mini_map")
  MiniMapPicture(
    city = shown.city,
    state = shown.state,
    frame = shown.frame,
    filter = shown.filter,
    graphics = graphics,
    smoothOverlay = smoothOverlay,
    look = look,
    yearStart = model.yearStart,
    yearKnown = shown.yearKnown,
    districts = shown.districts,
    weakPoints = shown.weakPoints,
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
        .semantics {
          role = Role.Image
          contentDescription = name
        },
  )
}

// the place under the pointer, in tiles of the small map
private fun centerOn(model: MiniMapModel, x: Float, y: Float, size: IntSize, tilesWide: Int) {
  if (size.width > 0) {
    val perTile = size.width.toFloat() / tilesWide
    model.centerOn((x / perTile).toDouble(), (y / perTile).toDouble())
  }
}
