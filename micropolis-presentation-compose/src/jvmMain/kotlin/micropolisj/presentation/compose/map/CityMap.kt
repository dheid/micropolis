package micropolisj.presentation.compose.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.HorizontalScrollbar
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.foundation.map.PlannedTilesView
import micropolisj.presentation.client.map.MapToolLayer
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.rememberModelState

/** The cursor and the preview of the tools at one moment; every change of them is a new one. */
private class ToolSnapshot(val cursor: ToolMark?, val preview: PlannedTilesView?)

/**
 * The large map of [state]: the tiles of the city with the sprites and the cursor of the tool, with
 * scroll bars sized for the interface size [zoom]. The mouse, the wheel and the keys act through
 * the input of [state]. A pixel of the map is a pixel of the screen at the display scale, like a
 * pixel of the Swing map, so that the zoom levels keep their size.
 */
@Composable
public fun CityMap(state: CityMapState, zoom: Float = 1f) {
  val city = state.city
  val layer = remember(city) { state.layerOf(city) }
  DisposableEffect(layer) {
    city.events().subscribe(layer)
    onDispose {
      city.events().unsubscribe(layer)
      state.release(layer)
    }
  }
  DisposableEffect(state) {
    state.motion.start()
    onDispose { state.motion.stop() }
  }
  val view =
    rememberModelState(
      state.view,
      read = ViewSnapshot::of,
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  val tools = rememberModelState(state.tools, read = ::snapshotOf, attach = ::attachTools)
  val shake =
    rememberModelState(
      state.motion,
      read = { it.shakeStep },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  val pixelScale = LocalDensity.current.density
  // beside the map, not over it, so that they cover no tiles
  Column(Modifier.fillMaxSize()) {
    Row(Modifier.weight(1f)) {
      Canvas(
        Modifier.weight(1f)
          .fillMaxHeight()
          .clipToBounds()
          .testTag("map")
          .onSizeChanged {
            state.view.resize((it.width / pixelScale).toInt(), (it.height / pixelScale).toInt())
          }
          .then(inputOf(state, pixelScale))
      ) {
        // read here, so that a change draws the map again without composing it again
        layer.tilesVersion
        layer.spritesVersion
        shake.value
        drawMap(sceneOf(state, layer, view, tools), state.pictures, pixelScale)
      }
      InterfaceScale(zoom) {
        VerticalScrollbar(
          remember(state, view) { MapScrollbar(state.view, view, horizontal = false) },
          Modifier.fillMaxHeight().background(MaterialTheme.colorScheme.surfaceVariant),
          style = mapScrollbarStyle(MaterialTheme.colorScheme),
        )
      }
    }
    InterfaceScale(zoom) {
      HorizontalScrollbar(
        remember(state, view) { MapScrollbar(state.view, view, horizontal = true) },
        Modifier.fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceVariant)
          .padding(end = SCROLLBAR_THICKNESS),
        style = mapScrollbarStyle(MaterialTheme.colorScheme),
      )
    }
  }
}

/** How thick the scroll bars of the map are at an interface size of 100 %. */
internal val SCROLLBAR_THICKNESS = 14.dp

private const val HOVER_DURATION_MILLIS = 300

/** Opaque scroll bars that stand out from their track, in the colors of [scheme]. */
internal fun mapScrollbarStyle(scheme: ColorScheme): ScrollbarStyle =
  ScrollbarStyle(
    minimalHeight = SCROLLBAR_THICKNESS * 2,
    thickness = SCROLLBAR_THICKNESS,
    shape = RectangleShape,
    hoverDurationMillis = HOVER_DURATION_MILLIS,
    unhoverColor = scheme.onSurfaceVariant,
    hoverColor = scheme.primary,
  )

@Composable
private fun inputOf(state: CityMapState, pixelScale: Float): Modifier {
  val input = state.input ?: return Modifier
  val locale = LocalGuiLocale.current
  val keys = remember(locale) { MapKeys(locale) }
  val focus = remember { FocusRequester() }
  val focusManager = LocalFocusManager.current
  val name = guiText("main.map")
  return Modifier.mapPointer(state, input, pixelScale) { focus.requestFocus() }
    // the key handler and the focus observer wrap the focusable node, so they see its events
    .onKeyEvent { event ->
      var used = false
      input.guard.accept { used = keys.handle(event, input.cursor, focusManager) }
      used
    }
    .onFocusChanged { if (it.isFocused) input.guard.accept(input.focused) }
    .focusRequester(focus)
    .focusable()
    .semantics { contentDescription = name }
}

private fun sceneOf(
  state: CityMapState,
  layer: MapLayer,
  view: State<ViewSnapshot>,
  tools: State<ToolSnapshot>,
): MapScene {
  val shown = view.value
  return MapScene(
    layer = layer,
    sprites = layer.city.sprites().get(),
    originX = shown.originX,
    originY = shown.originY,
    tileSize = shown.tileSize,
    rowOffset = state.motion::rowOffset,
    cursor = tools.value.cursor,
    preview = tools.value.preview,
    filter = state.filterFor(shown.tileSize),
  )
}

private fun snapshotOf(tools: MapToolLayer): ToolSnapshot =
  ToolSnapshot(tools.cursor.orElse(null), tools.preview.orElse(null))

private fun attachTools(tools: MapToolLayer, changed: () -> Unit): () -> Unit {
  val stop = tools.subscribe(changed)
  return { stop.run() }
}
