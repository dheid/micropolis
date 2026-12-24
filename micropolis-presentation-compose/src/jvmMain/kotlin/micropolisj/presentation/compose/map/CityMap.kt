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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.PlannedTilesView
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.chalk.ChalkLine
import micropolisj.presentation.client.forecast.NoPreview
import micropolisj.presentation.client.map.MapToolLayer
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.client.maplook.FlowLines
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.PanelGlint
import micropolisj.presentation.client.maplook.RotorSpin
import micropolisj.presentation.client.maplook.RouteLine
import micropolisj.presentation.client.maplook.StageLights
import micropolisj.presentation.client.maplook.StillPlume
import micropolisj.presentation.client.maplook.TrafficFlow
import micropolisj.presentation.client.maplook.effect.HeatWatch
import micropolisj.presentation.client.maplook.light.Altitude
import micropolisj.presentation.client.maplook.motion.BlendWatch
import micropolisj.presentation.client.maplook.motion.FireWatch
import micropolisj.presentation.client.maplook.motion.RadiationWatch
import micropolisj.presentation.client.maplook.motion.WaterWatch
import micropolisj.presentation.client.maplook.terrain.TreeSway
import micropolisj.presentation.client.particle.ParticleSource
import micropolisj.presentation.client.pie.PieMenu
import micropolisj.presentation.client.pie.PieView
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.query.ZoneQueryBoard
import micropolisj.presentation.client.tool.ReachKind
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.effect.ColorGradeLoop
import micropolisj.presentation.compose.effect.FireworksLayer
import micropolisj.presentation.compose.effect.MapPostEffect
import micropolisj.presentation.compose.effect.ParticleLayer
import micropolisj.presentation.compose.effect.ShockWaveLoop
import micropolisj.presentation.compose.effect.rememberBlendClock
import micropolisj.presentation.compose.effect.rememberGlitterClock
import micropolisj.presentation.compose.effect.rememberLoopClock
import micropolisj.presentation.compose.effect.rememberSpriteGlide
import micropolisj.presentation.compose.effect.rememberTraffic
import micropolisj.presentation.compose.effect.renderEffectOf
import micropolisj.presentation.compose.effect.smogPicture
import micropolisj.presentation.compose.flow.flowPicture
import micropolisj.presentation.compose.forecast.ForecastOverlay
import micropolisj.presentation.compose.formatGuiText
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.light.PrepareLightAtlases
import micropolisj.presentation.compose.light.followedTo
import micropolisj.presentation.compose.light.rememberCloudClock
import micropolisj.presentation.compose.light.rememberWaterMirrorClock
import micropolisj.presentation.compose.light.rememberWindowFlicker
import micropolisj.presentation.compose.map.layers.KeptPicture
import micropolisj.presentation.compose.map.layers.LocalMapProbe
import micropolisj.presentation.compose.map.layers.MapGroup
import micropolisj.presentation.compose.motion.HazeLook
import micropolisj.presentation.compose.motion.HeatHazeLoop
import micropolisj.presentation.compose.motion.PanelGlints
import micropolisj.presentation.compose.motion.StageLightSweep
import micropolisj.presentation.compose.motion.ViewGlideLoop
import micropolisj.presentation.compose.motion.rememberFireClock
import micropolisj.presentation.compose.motion.rememberPanelGlintClock
import micropolisj.presentation.compose.motion.rememberPreviewClock
import micropolisj.presentation.compose.motion.rememberRadiationClock
import micropolisj.presentation.compose.motion.rememberRotorClock
import micropolisj.presentation.compose.motion.rememberStageLightClock
import micropolisj.presentation.compose.pie.PieMenuKeys
import micropolisj.presentation.compose.pie.PieMenuOverlay
import micropolisj.presentation.compose.query.PlacePicture
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.roadsign.RoadlessZones
import micropolisj.presentation.compose.route.RoutePath

/**
 * The cursor, the preview and the reach of the tools at one moment; every change of them is a new
 * one.
 */
internal class ToolSnapshot(
  val cursor: ToolMark?,
  val preview: PlannedTilesView?,
  val reach: Set<CityLocation> = emptySet(),
  val reachKind: ReachKind = ReachKind.ROADS,
)

/**
 * The large map of [state]: the tiles of the city with the sprites and the cursor of the tool, with
 * scroll bars sized for the interface size [zoom]. The mouse, the wheel and the keys act through
 * the input of [state]. A pixel of the map is a pixel of the screen at the display scale, like a
 * pixel of the Swing map, so that the zoom levels keep their size.
 */
@Composable
public fun CityMap(state: CityMapState, zoom: Float = 1f) {
  val city = state.city
  val probe = LocalMapProbe.current
  SideEffect { probe.composed() }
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
  val route = rememberRoute(state.query)
  val markColor = MaterialTheme.colorScheme.primary
  val pixelScale = LocalDensity.current.density
  val gpu = LocalGpuRendering.current
  // before the first frame, so that a map without a GPU never shows what the budget leaves out
  SideEffect { state.effects.showGpu(gpu) }
  // derived, so that a scroll that keeps the answer composes nothing
  val zoomedForCars by
    remember(view) { derivedStateOf { view.value.tileSize >= TrafficFlow.MIN_TILE_SIZE } }
  val carsShown =
    state.drivingCars && state.particlesRunning && !state.isMotionReduced && gpu && zoomedForCars
  val layer = rememberLayer(state, city, carsShown)
  val rotorsShown = state.turningRotors && !state.isMotionReduced && gpu
  SideEffect { layer.showTowers(rotorsShown) }
  PrepareLightAtlases(layer.lightAtlases) { if (gpu) state.dayLightMix else null }
  val roadless = remember(layer) { RoadlessZones(layer::zonesVersion) }
  val shownParticles =
    remember(
      state.particles,
      state.chimneySmoke && gpu,
      state.fireLight && gpu,
      state.spriteTrails && gpu,
      state.wildlife && gpu,
      state.buildFeedback && gpu,
      state.growthSparkles && gpu,
      state.disasterEffects && gpu,
    ) {
      state.particlesToShow(gpu)
    }
  val traffic =
    rememberTraffic(
      city,
      state.view,
      carsShown,
      changes = { Triple(view.value, layer.overlaysVersion, layer.zonesVersion) },
    )
  val smog =
    remember(layer, layer.overlaysVersion, state.smog) {
      if (state.smog) smogPicture(city.overlays().pollution()) else null
    }
  val flowShown = state.showsFlowLines(gpu)
  // the roads and the traffic change with the overlays, which the layer counts
  val flow =
    remember(layer, layer.overlaysVersion, flowShown) {
      if (flowShown) flowPicture(city.tiles(), city.overlays().trafficDensity()) else null
    }
  // the dashes run only while the game runs and stand still, as they are, otherwise
  val flowMillis =
    rememberLoopClock(
      lit = { flow != null },
      isOn = flowShown && state.particlesRunning,
      isReduced = state.isMotionReduced,
      framesPerSecond = FlowLines.FLOW_FRAMES_PER_SECOND,
      periodMillis = FLOW_PERIOD_MILLIS,
    )
  val glide =
    rememberSpriteGlide(
      layer,
      { layer.spritesVersion },
      state.smoothSprites && !state.isMotionReduced,
    )
  SideEffect { state.glidePermille = { glide.value } }
  // a sprite that appears starts the frames of the particles again after they settled
  val spritesLeaveTraces =
    remember(layer, state, gpu) {
      derivedStateOf {
        layer.spritesVersion
        gpu && state.spritesLeaveTraces()
      }
    }
  // a fire or chimney that comes into view, by a change or by scrolling, restarts the frames of
  // the particles after they settled; while they run the key stays the same, so they are not reset
  val disasterShown =
    remember(layer, state, gpu) {
      derivedStateOf {
        layer.spritesVersion
        if (gpu && state.disasterInSight()) 1 else 0
      }
    }
  val particleWake =
    remember(layer, shownParticles, view) {
      derivedStateOf {
        val changed = Pair(layer.tilesVersion, view.value)
        if (shownParticles?.isSettled() == false) null else changed
      }
    }
  val pie = state.input?.pie
  val openPie = pie?.let { pieViewOf(it) }
  ShockWaveLoop(
    state.shockWave,
    layer.explosions,
    state.view,
    isOn = state.shockWaves && !state.isMotionReduced && gpu,
    pixelScale,
    state::showShockWave,
  )
  ColorGradeLoop(
    state.colorGrade,
    isGradual = state.moodColors && gpu && state.particlesRunning && !state.isMotionReduced,
  )
  val rotorMillis = rememberRotors(state, layer, view, rotorsShown)
  val panelGlints = rememberPanelGlints(state, layer, view, gpu)
  val stageLights = rememberStageLights(state, layer, view, gpu)
  val fireMillis = rememberFireLight(state, layer, view, gpu)
  val mirrorMillis = rememberWaterMirror(state, layer, view, gpu)
  val radiationMillis = rememberRadiation(state, layer, view, gpu)
  HeatHazeLoop(
    state.heatHazeEffect,
    layer.heat,
    isOn = state.heatHaze && gpu && state.particlesRunning,
    isReduced = state.isMotionReduced,
    // a scroll, or a tile that turns hot or cold, asks again
    isHot = {
      view.value
      layer.heat.version
      layer.heat.hot > 0 && HeatWatch.isHazeInView(layer.city.tiles(), state.view)
    },
    lookOf = { heat, millis ->
      val shown = view.value
      HazeLook(
        heat,
        -shown.originX * pixelScale,
        -shown.originY * pixelScale,
        shown.tileSize * pixelScale,
        millis,
      )
    },
    show = state::showHeatHaze,
  )
  val previewMillis =
    rememberPreviewClock(
      shown = { tools.value.cursor != null },
      isOn = state.glowingPreview && gpu && state.particlesRunning,
      isReduced = state.isMotionReduced,
    )
  val glitterMillis = rememberGlitter(state, layer, view, gpu)
  ViewGlideLoop(state.glide, isOn = state.glidingView && gpu && !state.isMotionReduced)
  val cloudMillis = rememberClouds(state, gpu, view, pixelScale)
  val blendMillis = rememberBlend(state, layer, view, gpu)
  rememberWindowFlicker(
    layer.windows,
    isOn = state.darkWithoutPower && gpu && state.particlesRunning,
    isReduced = state.isMotionReduced,
  )
  SideEffect { pie?.scaleTo(zoom.toDouble()) }
  // beside the map, not over it, so that they cover no tiles
  Column(Modifier.fillMaxSize()) {
    Row(Modifier.weight(1f)) {
      Box(Modifier.weight(1f).fillMaxHeight().clipToBounds()) {
        MapCanvases(
          Modifier.fillMaxSize()
            .testTag("map")
            .onSizeChanged {
              state.view.resize((it.width / pixelScale).toInt(), (it.height / pixelScale).toInt())
            }
            .then(inputOf(state, pixelScale, tools)),
          // a software renderer interprets a shader far too slowly, so it gets no effect
          state.postEffects.takeIf { gpu }.orEmpty(),
          state.pictures,
          pixelScale,
          keeps = gpu,
          millis = state.millis,
          observe = { group ->
            probe.drew(group)
            // what the passes of the group read besides what the scene asks for while they draw
            shake.value
            when (group) {
              MapGroup.TILES -> {
                layer.tilesVersion
                layer.windows.version
              }
              MapGroup.GROUND -> layer.tilesVersion
              MapGroup.LIGHTS -> {
                layer.tilesVersion
                layer.lights.version
                layer.windows.version
                state.feedbackFrames
                state.plumeDates
                state.smokeTrailsEnded
              }
              MapGroup.MOVERS -> {
                layer.spritesVersion
                traffic?.moves?.intValue
                // a plant that is built or gets power shows its rotor
                if (layer.showsTowers) layer.tilesVersion
              }
              MapGroup.SHADE,
              MapGroup.PLANNED,
              MapGroup.SKY,
              MapGroup.MARKS -> {}
            }
          },
        ) {
          sceneOf(
            state,
            layer,
            view,
            tools,
            chalk,
            gpu,
            smog,
            glide::value,
            traffic?.flow,
            fireMillis::value,
            mirrorMillis::value,
            radiationMillis::value,
            previewMillis::value,
            glitterMillis::value,
            { state.clouds.followedTo(cloudMillis.value, state.city.wind().get()) },
            blendMillis::value,
            flow,
            flowMillis::value,
            route,
            markColor,
            { roadless.of(state.roadlessZones) },
            rotorMillis::value,
            panelGlints,
            stageLights,
            state.movingSmoke(gpu),
          )
        }
        MapParticles(
          state,
          shownParticles,
          view,
          spritesLeaveTraces,
          particleWake,
          disasterShown,
        )
        FireworksLayer(state.fireworks.takeIf { gpu }, { state.fireworks = null })
        QueryOverlay(state.query, view, pixelScale) {
          PlacePicture(it, state.city.tiles(), state.sheets)
        }
        state.previews?.let {
          ForecastOverlay(
            it,
            view,
            pixelScale,
            state.graphics,
            state.isMotionReduced,
            state::takeFocus,
          )
        }
        if (pie != null) {
          InterfaceScale(zoom) {
            PieMenuOverlay(pie, openPie, pixelScale, state.graphics, state.tuning)
          }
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

/**
 * The particles over the map. It alone reads the view and what wakes the particles, so that a
 * scroll composes it and not the whole map.
 */
@Composable
private fun MapParticles(
  state: CityMapState,
  field: ParticleSource?,
  view: State<ViewSnapshot>,
  spritesLeaveTraces: State<Boolean>,
  particleWake: State<Any?>,
  disasterShown: State<Int>,
) {
  ParticleLayer(
    field.takeUnless { state.isMotionReduced },
    state.particlesRunning,
    view.value.tileSize,
    wake =
      Triple(
        spritesLeaveTraces.value,
        particleWake.value,
        state.feedbackCalls + state.growthCalls + disasterShown.value,
      ),
    nowMillis = state.millis,
    onFrame = state.effects::showFrame,
    onRest = state.effects::showRest,
  )
}

/** The tiles of [city], whose changes reach them as long as they are shown. */
@Composable
private fun rememberLayer(state: CityMapState, city: MapSource, withoutCars: Boolean): MapLayer {
  val layer =
    remember(city, state.tint, state.graphics, withoutCars) { state.layerOf(city, withoutCars) }
  DisposableEffect(layer) {
    city.events().subscribe(layer)
    onDispose {
      city.events().unsubscribe(layer)
      state.release(layer)
    }
  }
  return layer
}

/**
 * The map of [scene] in a canvas for each [MapGroup], each with a graphics layer of its own, so
 * that what only one group reads redraws only that group. Such a layer keeps the recorded drawing
 * and is no offscreen picture, so a blend mode of a group still blends with the groups below.
 * [observe] is called when a group is drawn, with what it reads.
 *
 * With post [effects] the groups below them are in a parent that carries the effects; the planned
 * tiles and the marks lie above it, and they take no input, so every click still reaches
 * [modifier]. An empty layer would cost an offscreen picture, so the parent has none without an
 * effect. The software path draws the same way: it needs no second branch, and a recorded layer
 * costs nothing that one canvas would not.
 */
@Composable
internal fun MapCanvases(
  modifier: Modifier,
  effects: List<MapPostEffect>,
  pictures: MapPictures,
  pixelScale: Float,
  observe: (MapGroup) -> Unit = {},
  keeps: Boolean = false,
  millis: () -> Long = { 0L },
  scene: () -> MapScene,
) {
  val probe = LocalMapProbe.current
  val layered = effects.isNotEmpty()
  val effect =
    if (layered) Modifier.graphicsLayer { renderEffect = renderEffectOf(effects, size) }
    else Modifier
  val canvas: @Composable (MapGroup) -> Unit = { group ->
    key(group) {
      val picture = remember { KeptPicture() }
      Canvas(Modifier.fillMaxSize().graphicsLayer {}) {
        observe(group)
        val passes: DrawScope.() -> Unit = { drawGroup(group, scene(), pictures, pixelScale) }
        if (!keeps || !group.isKeepable) {
          passes()
        } else if (picture.draw(this, millis(), passes)) {
          probe.kept(group)
        }
      }
    }
  }
  // one call site for the node of [modifier], so that it keeps the focus when an effect comes
  Box(modifier) {
    Box(Modifier.fillMaxSize().then(effect)) {
      MapGroup.entries.filterNot { layered && it.isAboveEffects }.forEach { canvas(it) }
    }
    if (layered) {
      MapGroup.entries.filter { it.isAboveEffects }.forEach { canvas(it) }
    }
  }
}

/** The strip beside and below the map that holds its scroll bars, at an interface size of 100 %. */
internal val SCROLLBAR_GUTTER = 10.dp

/**
 * Lays the map out larger than its box by the room of its scroll bars, so that a box that clips
 * shows tiles only: the title screen and a film have no scroll bars.
 */
internal fun Modifier.withoutScrollBars(): Modifier = layout { measurable, constraints ->
  val extra = SCROLLBAR_GUTTER.roundToPx()
  val placeable =
    measurable.measure(
      Constraints.fixed(constraints.maxWidth + extra, constraints.maxHeight + extra)
    )
  layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(0, 0) }
}

@Composable
private fun inputOf(state: CityMapState, pixelScale: Float, tools: State<ToolSnapshot>): Modifier {
  val input = state.input ?: return Modifier
  val locale = LocalGuiLocale.current
  val keys = remember(locale) { MapKeys(locale) }
  val pieKeys = remember(locale, input) { PieMenuKeys(locale, input.pie) }
  val focus = remember { FocusRequester() }
  val focusManager = LocalFocusManager.current
  val name = guiText("main.map")
  var focused by remember { mutableStateOf(false) }
  LaunchedEffect(state.focusCalls) {
    if (state.focusCalls > 0) {
      focus.requestFocus()
    }
  }
  return Modifier.mapPointer(state, input, pixelScale) {
      focus.requestFocus()
    }
    // the key handler and the focus observer wrap the focusable node, so they see its events
    .onKeyEvent { event ->
      val escapes = event.key == Key.Escape && event.type == KeyEventType.KeyDown
      if (escapes && (state.query.escape() || closesPreview(state))) {
        return@onKeyEvent true
      }
      var used = false
      input.guard.accept {
        used =
          pieKeys.handle(event, state.view) ||
            keys.handle(event, input.cursor, focusManager, applies = !state.framing)
      }
      used
    }
    .onFocusChanged {
      focused = it.isFocused
      if (it.isFocused) input.guard.accept(input.focused)
      else input.guard.accept { input.pie.cancel() }
    }
    .focusRequester(focus)
    .focusable()
    .semantics {
      // a picture is the nearest role of a map; the description carries what it shows
      role = Role.Image
      contentDescription = describedMap(name, locale, state, tools.value, focused)
    }
}

/** Closes the card of a previewed building, if one is open, for the Escape key. */
private fun closesPreview(state: CityMapState): Boolean {
  val previews = state.previews?.takeIf { it.state !is NoPreview } ?: return false
  previews.dismiss()
  return true
}

/**
 * The [name] of the map, and while the keyboard has it, what lies under the cursor of the [tools]
 * and how many road tiles they reach, since a screen reader cannot see either. The mouse moves the
 * cursor too, so it speaks only while the map has the [focused] keys, and asks [answers] only then.
 */
private fun describedMap(
  name: String,
  locale: Locale,
  state: CityMapState,
  tools: ToolSnapshot,
  focused: Boolean,
): String {
  val answers = state.zoneAnswers
  val cursor = tools.cursor
  if (!focused || answers == null || cursor == null) return name
  val area = cursor.area()
  // a wide tool is centered on its tile, so at an edge its corner lies beyond the map
  val x = area.x().coerceAtLeast(0)
  val y = area.y().coerceAtLeast(0)
  // the mouse moves the cursor beside the map too, where no tile answers
  if (x >= state.view.columns || y >= state.view.rows) return name
  val answer = answers.answerAt(x, y)
  val place = formatGuiText(locale, "map.cursor", arrayOf<Any>(x, y, answer.spoken()))
  if (tools.reach.isEmpty()) return "$name. $place"
  val reach = formatGuiText(locale, tools.reachKind.textKey, arrayOf<Any>(tools.reach.size))
  return "$name. $place, $reach"
}

/**
 * The route of the trips of the zone whose card is open (#1279), as the path the map draws, or null
 * while no card is open or its zone has no route. The path is built when the answer changes only.
 */
@Composable
private fun rememberRoute(board: ZoneQueryBoard): RoutePath? {
  val tiles by
    rememberModelState(
      board,
      read = { it.answer().map(ZoneAnswer::route).orElse(emptyList()) },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  return remember(tiles) {
    tiles.takeIf { it.isNotEmpty() }?.let { RoutePath(RouteLine.through(it)) }
  }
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

/**
 * The time of the turning rotors: it runs while a powered wind power plant is in view, the rotors
 * are shown and the game runs, and asks for no frame otherwise.
 */
@Composable
private fun rememberRotors(
  state: CityMapState,
  layer: MapLayer,
  view: State<ViewSnapshot>,
  shown: Boolean,
): State<Int> {
  return rememberRotorClock(
    turning = {
      // a scroll or a change of the tiles asks again
      view.value
      layer.tilesVersion
      RotorSpin.isTurningInView(layer.city.tiles(), state.view)
    },
    isOn = shown && state.particlesRunning,
    isReduced = state.isMotionReduced,
  )
}

/**
 * The glints on the solar power plants, or null while they are left out: the switch is off, there
 * is no GPU, motion is reduced, the game is paused or it is night. Their clock runs only while a
 * powered plant is in view.
 */
@Composable
private fun rememberPanelGlints(
  state: CityMapState,
  layer: MapLayer,
  view: State<ViewSnapshot>,
  gpu: Boolean,
): PanelGlints? {
  val isOn =
    state.panelGlints &&
      gpu &&
      state.particlesRunning &&
      !state.isMotionReduced &&
      !state.isNight(gpu)
  val plants = {
    // a scroll or a change of the tiles asks again
    view.value
    layer.tilesVersion
    PanelGlint.litPlantsInView(layer.city.tiles(), state.view)
  }
  val millis = rememberPanelGlintClock(plants, isOn)
  return if (isOn) PanelGlints(plants) { millis.value } else null
}

/**
 * The beams over the open-air stages, or null while they are left out: the switch is off, there is
 * no GPU or it is day. Their clock runs only while a powered stage is in view, the game runs and
 * motion is not reduced.
 */
@Composable
private fun rememberStageLights(
  state: CityMapState,
  layer: MapLayer,
  view: State<ViewSnapshot>,
  gpu: Boolean,
): StageLightSweep? {
  val isOn = state.stageLights && gpu && state.isNight(gpu)
  val stages = {
    // a scroll or a change of the tiles asks again
    view.value
    layer.tilesVersion
    StageLights.litStagesInView(layer.city.tiles(), state.view)
  }
  val millis =
    rememberStageLightClock(
      stages,
      isSweeping = isOn && state.particlesRunning && !state.isMotionReduced,
      isStill = state.isMotionReduced,
    )
  return if (isOn) StageLightSweep(stages) { millis.value } else null
}

/**
 * The time of the flicker of the glow of fires: it runs while a fire lights the view, the glow is
 * on and the game runs, and asks for no frame otherwise.
 */
@Composable
private fun rememberFireLight(
  state: CityMapState,
  layer: MapLayer,
  view: State<ViewSnapshot>,
  gpu: Boolean,
): State<Int> {
  val watch = remember { FireWatch() }
  return rememberFireClock(
    burning = {
      // a scroll or a fire that starts or ends asks again
      view.value
      layer.fires.version
      layer.fires.burning > 0 && watch.isLightingView(layer.city.tiles(), state.view)
    },
    isOn = state.fireLight && gpu && state.particlesRunning,
    isReduced = state.isMotionReduced,
  )
}

/**
 * The time of the pulse of the radiation glow: it runs while the effect is on, a radioactive tile
 * is in view and the game runs, and asks for no frame otherwise; with reduced motion it stays at 0.
 */
@Composable
private fun rememberRadiation(
  state: CityMapState,
  layer: MapLayer,
  view: State<ViewSnapshot>,
  gpu: Boolean,
): State<Int> {
  val watch = remember { RadiationWatch() }
  return rememberRadiationClock(
    glowing = {
      // a tile that turns radioactive or clean, or a scroll, asks again
      view.value
      layer.radiation.version
      layer.radiation.glowing > 0 && watch.isGlowingInView(layer.city.tiles(), state.view)
    },
    isOn = state.disasterEffects && gpu && state.particlesRunning,
    isReduced = state.isMotionReduced,
  )
}

/**
 * The time of the waver of the reflection of the lights in the water: it runs while the mirror is
 * on, the lights burn, open water is in view and the game runs, and asks for no frame otherwise.
 */
@Composable
private fun rememberWaterMirror(
  state: CityMapState,
  layer: MapLayer,
  view: State<ViewSnapshot>,
  gpu: Boolean,
): State<Int> {
  val watch = remember { WaterWatch() }
  return rememberWaterMirrorClock(
    lit = {
      // a light that comes or goes, or a scroll, asks again
      view.value
      layer.lights.version
      layer.lights.lit > 0 &&
        state.lightLevel(gpu) > 0f &&
        watch.isWaterInView(layer.city.tiles(), state.view)
    },
    isOn = state.waterMirror && state.nightLights && gpu && state.particlesRunning,
    isReduced = state.isMotionReduced,
  )
}

/**
 * The time of the glitter on the water: it runs while the effect is on, it is day, water is in view
 * and the game runs, and asks for no frame otherwise.
 */
@Composable
private fun rememberGlitter(
  state: CityMapState,
  layer: MapLayer,
  view: State<ViewSnapshot>,
  gpu: Boolean,
): State<Int> {
  val watch = remember { WaterWatch() }
  return rememberGlitterClock(
    lit = {
      // a scroll or a change of the water asks again
      view.value
      layer.tilesVersion
      state.glitterLevel(gpu) > 0f && watch.isWaterInView(layer.city.tiles(), state.view)
    },
    isOn = state.waterDepth && gpu && state.particlesRunning,
    isReduced = state.isMotionReduced,
  )
}

internal fun sceneOf(
  state: CityMapState,
  layer: MapLayer,
  view: State<ViewSnapshot>,
  tools: State<ToolSnapshot>,
  chalk: State<List<ChalkLine>>,
  gpu: Boolean,
  smog: ImageBitmap?,
  glidePermille: () -> Int,
  cars: TrafficFlow?,
  fireMillis: () -> Int,
  mirrorMillis: () -> Int,
  radiationMillis: () -> Int,
  previewMillis: () -> Int,
  glitterMillis: () -> Int,
  cloudShift: () -> Offset,
  blendMillis: () -> Int = { 0 },
  flow: ImageBitmap? = null,
  flowMillis: () -> Int = { 0 },
  route: RoutePath? = null,
  markColor: Color = Color.Unspecified,
  roadlessZones: () -> List<CityLocation> = { emptyList() },
  rotorMillis: () -> Int = { 0 },
  panelGlints: PanelGlints? = null,
  stageLights: StageLightSweep? = null,
  movingSmoke: () -> (Int, Int) -> Boolean = { NO_MOVING_SMOKE },
): MapScene {
  val shown = view.value
  return MapScene(
    layer = layer,
    spriteSource = { layer.city.sprites().get() },
    originX = shown.originX,
    originY = shown.originY,
    tileSize = shown.tileSize,
    rowOffset = state.motion::rowOffset,
    cursorOf = { tools.value.cursor.takeUnless { state.framing } },
    previewOf = { tools.value.preview.takeUnless { state.framing } },
    chalkOf = { chalk.value },
    scaling = state.scaling,
    tilesByShader = gpu,
    smog = smog,
    smogByShader = gpu,
    cars = cars,
    night = state.isNight(gpu),
    light = if (gpu) state.dayLightMix else null,
    tint = state.tint,
    waterShimmer = state.waterShimmer,
    floodAnimation = state.floodAnimation,
    glideClock = glidePermille,
    spritePoses = state.spritePosesOf(layer),
    spriteHeightScale = state.spriteHeightScale && gpu,
    groundVariation = state.groundVariation && gpu,
    softBorders = state.softBorders && gpu,
    swayingTrees = state.swayingTrees && gpu,
    fireLight = state.fireLight && gpu,
    fireClock = fireMillis,
    nightLights = state.nightLights && gpu,
    lightLevel = state.lightLevel(gpu),
    waterMirror = state.waterMirror && gpu,
    spriteShadows = state.spriteShadow(gpu),
    mirrorClock = mirrorMillis,
    surf = state.surf && gpu,
    bounces = state.bouncesToShow(gpu),
    buildingShadows = state.buildingShadows && gpu,
    shadowLevel = state.shadowLevel(gpu),
    sunLight = state.sunLight(gpu),
    radiation = state.disasterEffects && gpu,
    radiationClock = radiationMillis,
    contactShadows = state.contactShadows && gpu,
    previewGlow = state.glowingPreview && gpu,
    previewClock = previewMillis,
    waterDepth = state.waterDepth && gpu,
    glitterLevel = state.glitterLevel(gpu),
    glitterClock = glitterMillis,
    cloudShadows = state.cloudShadows && gpu,
    cloudShiftOf = cloudShift,
    calmZoomOut = state.calmZoomOut && gpu,
    blendedAnimations = blendsAnimations(state, gpu),
    blendShareOf = {
      // the clock only says when the share has changed
      blendMillis()
      if (blendsAnimations(state, gpu)) layer.blendShare() else 0f
    },
    darkWindows = state.darkWithoutPower && gpu,
    highClouds = state.highClouds && gpu,
    smoothPixelArt = state.smoothPixelArt && gpu,
    flow = flow,
    flowPhaseOf = { flowMillis() / FLOW_PERIOD_MILLIS.toFloat() },
    route = route,
    markColor = markColor,
    reachOf = { if (state.framing) emptySet() else tools.value.reach },
    roadlessZonesOf = { if (state.framing) emptyList() else roadlessZones() },
    rotorClock = rotorMillis,
    panelGlints = panelGlints,
    stageLights = stageLights,
    stillPlumes = StillPlume.belongsTo(state.graphics),
    roofedCars = state.graphics == GraphicsSet.modern(),
    movingSmoke = movingSmoke,
    treeLeanOf = { TreeSway.leanOf(layer.city.wind().get()) },
  )
}

// the dashes of the flow lines are where they started again after this time
private const val FLOW_PERIOD_MILLIS = FlowLines.PERIOD_SECONDS * 1000

// the loops blend only while the game runs, so that a paused map shows the image it stopped at
internal fun blendsAnimations(state: CityMapState, gpu: Boolean): Boolean =
  state.blendedAnimations && gpu && state.particlesRunning && !state.isMotionReduced

/**
 * The frames between two steps of the loops: they run while the effect is on, the game runs and a
 * tile that blends is in view, and ask for no frame otherwise.
 */
@Composable
private fun rememberBlend(
  state: CityMapState,
  layer: MapLayer,
  view: State<ViewSnapshot>,
  gpu: Boolean,
): State<Int> {
  val watch = remember { BlendWatch() }
  return rememberBlendClock(
    lit = {
      // a scroll or a change of the tiles asks again
      view.value
      layer.tilesVersion
      watch.isBlendingInView(layer.city.tiles(), state.view)
    },
    isOn = blendsAnimations(state, gpu),
    isReduced = state.isMotionReduced,
  )
}

/**
 * The time of the drift of the clouds, which the cloud shadows and the clouds high up share: it
 * runs while one of them is on and shows (the sun shines for the shadows, the map is zoomed far out
 * for the clouds) and the game runs, and asks for no frame otherwise; with reduced motion it stays
 * at 0.
 */
@Composable
private fun rememberClouds(
  state: CityMapState,
  gpu: Boolean,
  view: State<ViewSnapshot>,
  pixelScale: Float,
): State<Int> =
  rememberCloudClock(
    // a change of the light or of the zoom asks again
    lit = {
      (state.cloudShadows && state.shadowLevel(gpu) > 0f) ||
        (state.highClouds && Altitude.strengthOf(view.value.tileSize * pixelScale) > 0f)
    },
    isOn = (state.cloudShadows || state.highClouds) && gpu && state.particlesRunning,
    isReduced = state.isMotionReduced,
  )

private fun snapshotOf(tools: MapToolLayer): ToolSnapshot =
  ToolSnapshot(tools.cursor.orElse(null), tools.preview.orElse(null), tools.reach, tools.reachKind)

private fun attachTools(tools: MapToolLayer, changed: () -> Unit): () -> Unit {
  val stop = tools.subscribe(changed)
  return { stop.run() }
}
