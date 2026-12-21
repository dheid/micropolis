package micropolisj.presentation.compose.title

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Constraints
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import micropolisj.foundation.timing.ScheduledTask
import micropolisj.foundation.timing.Scheduler
import micropolisj.foundation.view.MapSource
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.title.TitleDrift
import micropolisj.presentation.client.title.TitleTour
import micropolisj.presentation.compose.map.CityMap
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.map.SCROLLBAR_GUTTER

/** The size of a tile on the title screen, in pixels of the map. */
private const val TILE_SIZE = 16

/** How long the picture takes to fade in once the city is read. */
private const val FADE_MILLIS = 800

/** How often the view moves; the drift is so slow that more steps would only cost energy. */
private const val DRIFT_STEP_MILLIS = 100L

/**
 * How much of the title city the scrim hides: even the brightest pixel stays dark enough that white
 * text over it keeps the contrast of 4.5:1 (docs/UI_GUIDELINES.md).
 */
internal const val TITLE_SCRIM_ALPHA = 0.6f

/** Nothing on the title screen blinks, so the map needs no timer. */
private val NO_TIMER = Scheduler { _, _ -> ScheduledTask {} }

/**
 * The title city of [screen]: nothing until it is read, then a still or drifting picture of it with
 * the effects of [setup]. No input reaches it and no simulation runs on it; the frames it draws are
 * those of the effects and of the drift, and none while [setup] says the picture is still.
 */
@Composable
internal fun TitleBackdrop(screen: TitleScreen, setup: TitleSetup) {
  // off the UI thread; a result that arrives after the title went away is dropped with the effect
  val read by
    produceState<MapSource?>(null, screen) {
      value = withContext(screen.loadOn) { screen.loader.get() }
    }
  val city = read ?: return
  val gpu = LocalGpuRendering.current
  val state = remember(city) { titleMapOf(city) }
  DisposableEffect(screen, state) {
    screen.shownMap = state
    onDispose { screen.shownMap = null }
  }
  SideEffect { showOptions(state, setup, screen.watched) }
  val drift = TitleDrift(gpu, setup.reducedMotion, setup.batterySaving, screen.watched)
  Drift(state, drift)
  val fade = remember(state) { Animatable(if (setup.reducedMotion) 1f else 0f) }
  LaunchedEffect(state) { fade.animateTo(1f, tween(FADE_MILLIS)) }
  Box(Modifier.fillMaxSize().clipToBounds().graphicsLayer { alpha = fade.value }.testTag("title")) {
    Box(Modifier.fillMaxSize().withoutScrollBars()) { CityMap(state) }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = TITLE_SCRIM_ALPHA)))
  }
}

private fun titleMapOf(city: MapSource): CityMapState =
  CityMapState(city, TILE_SIZE, NO_TIMER).apply { graphics = GraphicsSet.modern() }

private fun showOptions(state: CityMapState, setup: TitleSetup, watched: Boolean) {
  state.setReducedMotion(setup.reducedMotion)
  state.effects.showOptions(setup.effects, setup.reducedMotion, GameMode.MODERN)
  state.effects.showWatching(true, watched)
  state.effects.showBatterySaving(setup.batterySaving)
}

/**
 * The map is laid out larger than its box by the room of its scroll bars, which the box then clips,
 * so that the title screen shows tiles only.
 */
private fun Modifier.withoutScrollBars(): Modifier = layout { measurable, constraints ->
  val extra = SCROLLBAR_GUTTER.roundToPx()
  val placeable =
    measurable.measure(
      Constraints.fixed(constraints.maxWidth + extra, constraints.maxHeight + extra)
    )
  layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(0, 0) }
}

/**
 * Puts the view of [state] on its tour once the map is laid out, and moves it along while [drift]
 * says so. While it does not, nothing is scheduled at all.
 */
@Composable
private fun Drift(state: CityMapState, drift: TitleDrift) {
  val tour = remember(state) { TitleTour.over(state.view.columns, state.view.rows) }
  val elapsed = remember(state) { LongArray(1) }
  LaunchedEffect(state, drift.isDrifting) {
    // the first frames lay the map out, so that its size is known
    repeat(LAYOUT_FRAMES) { withFrameMillis {} }
    placeOn(state, tour, elapsed[0])
    var last = withFrameMillis { it }
    while (drift.isDrifting && isActive) {
      delay(DRIFT_STEP_MILLIS)
      withFrameMillis { now ->
        elapsed[0] += now - last
        last = now
      }
      placeOn(state, tour, elapsed[0])
    }
  }
}

private const val LAYOUT_FRAMES = 2

/** Centers the view of [state] on the place of [tour] after [elapsedMillis]. */
private fun placeOn(state: CityMapState, tour: TitleTour, elapsedMillis: Long) {
  val view = state.view
  val at = tour.positionAfter(elapsedMillis)
  view.scrollTo(
    (at.x() * view.tileSize - view.width / 2.0).roundToInt(),
    (at.y() * view.tileSize - view.height / 2.0).roundToInt(),
  )
}
