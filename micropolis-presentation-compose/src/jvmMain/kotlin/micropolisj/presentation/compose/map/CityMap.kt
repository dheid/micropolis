package micropolisj.presentation.compose.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.HorizontalScrollbar
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import micropolisj.foundation.map.PlannedTilesView
import micropolisj.presentation.client.chalk.ChalkLine
import micropolisj.presentation.client.map.MapToolLayer
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.client.pie.PieMenu
import micropolisj.presentation.client.pie.PieView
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
  val chalk =
    rememberModelState(
      state.chalk,
      read = { if (it.isShown) it.lines() else emptyList() },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  val pixelScale = LocalDensity.current.density
  val pie = state.input?.pie
  val openPie = pie?.let { pieViewOf(it) }
  SideEffect { pie?.scaleTo(zoom.toDouble()) }
  // beside the map, not over it, so that they cover no tiles
  Column(Modifier.fillMaxSize()) {
    Row(Modifier.weight(1f)) {
      Box(Modifier.weight(1f).fillMaxHeight().clipToBounds()) {
        Canvas(
          Modifier.fillMaxSize()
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
          drawMap(sceneOf(state, layer, view, tools, chalk), state.pictures, pixelScale)
        }
        QueryOverlay(state.query, view.value, pixelScale)
        if (pie != null) {
          InterfaceScale(zoom) { PieMenuOverlay(pie, openPie, pixelScale) }
        }
      }
      // the scroll bars take the thin style of the theme (LocalScrollbarStyle)
      InterfaceScale(zoom) {
        Box(
          Modifier.width(SCROLLBAR_GUTTER)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceVariant),
          contentAlignment = Alignment.Center,
        ) {
          VerticalScrollbar(
            remember(state, view) { MapScrollbar(state.view, view, horizontal = false) },
            Modifier.fillMaxHeight(),
          )
        }
      }
    }
    InterfaceScale(zoom) {
      Box(
        Modifier.fillMaxWidth()
          .height(SCROLLBAR_GUTTER)
          .background(MaterialTheme.colorScheme.surfaceVariant)
          .padding(end = SCROLLBAR_GUTTER),
        contentAlignment = Alignment.Center,
      ) {
        HorizontalScrollbar(
          remember(state, view) { MapScrollbar(state.view, view, horizontal = true) },
          Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

/** The strip beside and below the map that holds its scroll bars, at an interface size of 100 %. */
internal val SCROLLBAR_GUTTER = 10.dp

@Composable
private fun inputOf(state: CityMapState, pixelScale: Float): Modifier {
  val input = state.input ?: return Modifier
  val locale = LocalGuiLocale.current
  val keys = remember(locale) { MapKeys(locale) }
  val pieKeys = remember(locale, input) { PieMenuKeys(locale, input.pie) }
  val focus = remember { FocusRequester() }
  val focusManager = LocalFocusManager.current
  val name = guiText("main.map")
  return Modifier.mapPointer(state, input, pixelScale) {
      // the next click on the map closes the answer of a query; a query opens the next one
      state.query.dismiss()
      focus.requestFocus()
    }
    // the key handler and the focus observer wrap the focusable node, so they see its events
    .onKeyEvent { event ->
      if (
        event.key == Key.Escape &&
          event.type == KeyEventType.KeyDown &&
          state.query.answer().isPresent
      ) {
        state.query.dismiss()
        return@onKeyEvent true
      }
      var used = false
      input.guard.accept {
        used = pieKeys.handle(event, state.view) || keys.handle(event, input.cursor, focusManager)
      }
      used
    }
    .onFocusChanged {
      if (it.isFocused) input.guard.accept(input.focused)
      else input.guard.accept { input.pie.cancel() }
    }
    .focusRequester(focus)
    .focusable()
    .semantics { contentDescription = name }
}

@Composable
private fun pieViewOf(menu: PieMenu): PieView? {
  val open by
    rememberModelState(
      menu,
      read = { it.view().orElse(null) },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  return open
}

private fun sceneOf(
  state: CityMapState,
  layer: MapLayer,
  view: State<ViewSnapshot>,
  tools: State<ToolSnapshot>,
  chalk: State<List<ChalkLine>>,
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
    chalk = chalk.value,
    filter = state.filterFor(shown.tileSize),
  )
}

private fun snapshotOf(tools: MapToolLayer): ToolSnapshot =
  ToolSnapshot(tools.cursor.orElse(null), tools.preview.orElse(null))

private fun attachTools(tools: MapToolLayer, changed: () -> Unit): () -> Unit {
  val stop = tools.subscribe(changed)
  return { stop.run() }
}
