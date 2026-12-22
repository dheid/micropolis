package micropolisj.presentation.compose.film

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.Density
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import java.util.function.Consumer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import micropolisj.foundation.map.CityRect
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.foundation.timing.ScheduledTask
import micropolisj.foundation.timing.Scheduler
import micropolisj.foundation.view.MapSource
import micropolisj.gameplay.setting.GameMode
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.map.CityMap
import micropolisj.presentation.compose.map.CityMapState
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.map.withoutScrollBars
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo

/** The day light is asked once, at the time of the shot, so no timer needs to fire. */
private val NO_TIMER = Scheduler { _, _ -> ScheduledTask {} }

/**
 * A film of the large map of [city], drawn without a window by the composable of the game, with the
 * effects of a GPU always, because a film is worth the time. Its time is that of the film alone:
 * [roll] lets it pass and hands out the frames, so the same city and the same calls give the same
 * frames, however long the computer draws one. The city is never changed; whoever advances it
 * between two calls tells the film with [animated]. Use it on one thread and [close] it.
 */
@OptIn(ExperimentalCoroutinesApi::class)
public class MapFilm(city: MapSource, shot: FilmShot) : AutoCloseable {
  private val section = shot.section
  private val width = section.width * section.tileSize
  private val height = section.height * section.tileSize
  private val times = FrameTimes(shot.framesPerSecond)
  private val scheduler = TestCoroutineScheduler()
  private val state =
    CityMapState(
      city,
      section.tileSize,
      NO_TIMER,
      Clock.fixed(LocalDate.EPOCH.atTime(shot.time).toInstant(ZoneOffset.UTC), ZoneOffset.UTC),
      scheduler::currentTime,
    )
  private val scene =
    ImageComposeScene(width, height, Density(1f), StandardTestDispatcher(scheduler)) {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ROOT,
        LocalGpuRendering provides true,
      ) {
        MicropolisTheme(InterfaceTheme.LIGHT) {
          Box(Modifier.fillMaxSize().clipToBounds().withoutScrollBars()) { CityMap(state) }
        }
      }
    }
  private val pixels = ImageInfo(width, height, ColorType.BGRA_8888, ColorAlphaType.PREMUL)
  private var elapsedMillis = 0L
  private var framesShot = 0

  init {
    if (shot.mode == GameMode.MODERN) {
      state.graphics = GraphicsSet.modern()
    }
    // a film draws each frame for as long as it takes, which says nothing about the computer
    state.effects.setMeasuringFrames(false)
    state.effects.showOptions(shot.effects, /* reducedMotion= */ false, shot.mode)
    state.motion.tickPeriod(shot.tickMillis)
    // the first frame lays the map out, so that its size is known when the view is moved
    scene.render(0).close()
    state.view.scrollTo(section.x * section.tileSize, section.y * section.tileSize)
  }

  /**
   * The simulation animated the city once, whose citizens now give it [score]: the bolt of zones
   * without power blinks on, the lights follow the power and the colors the mood.
   */
  public fun animated(score: Int) {
    state.motion.ticked()
    state.showDate()
    state.showMood(score)
  }

  /** The city reached a size that is celebrated, with fireworks if they are switched on. */
  public fun celebrate() {
    state.celebrate()
  }

  /** [tool] was used on the tiles of [area], which dust and a bounce answer if switched on. */
  public fun built(tool: MicropolisTool, area: CityRect) {
    state.toolApplied(tool, area)
  }

  /**
   * Lets [millis] of the film pass and hands each frame that starts in them to [frames]: its pixels
   * row by row, four bytes each in the order blue, green, red and alpha. The array is the film's
   * own until the call returns.
   */
  public fun roll(millis: Int, frames: Consumer<ByteArray>) {
    elapsedMillis += millis
    val due = times.countBefore(elapsedMillis)
    while (framesShot < due) {
      passUntil(times.millisOf(framesShot))
      val image = scene.render(times.nanosOf(framesShot))
      // what a frame started goes on before the next one, as it does between two frames of a window
      scheduler.runCurrent()
      frames.accept(bytesOf(image))
      framesShot++
    }
    passUntil(elapsedMillis)
  }

  private fun passUntil(millis: Long) {
    scheduler.advanceTimeBy(millis - scheduler.currentTime)
    scheduler.runCurrent()
  }

  private fun bytesOf(image: Image): ByteArray = image.use {
    Bitmap.makeFromImage(it).use { bitmap ->
      checkNotNull(bitmap.readPixels(pixels, width * pixels.bytesPerPixel)) {
        "Skia read no pixels"
      }
    }
  }

  override fun close() {
    scene.close()
  }
}
