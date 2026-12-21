package micropolisj.presentation.compose.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.concurrent.TimeUnit
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.foundation.timing.Scheduler
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.photo.PhotoSource
import micropolisj.presentation.compose.Appearance
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.photo.MapPhotos

/**
 * The large map of [city] in the window, tiles [tileSize] pixels large. Its [state] tells and moves
 * what is shown.
 */
public class CityMapPanel(
  city: MapSource,
  tileSize: Int,
  scheduler: Scheduler,
  theme: InterfaceTheme,
  zoom: Float,
) : Appearance {
  /** What the map shows and how it reacts. */
  public val state: CityMapState = CityMapState(city, tileSize, scheduler)
  private var currentTheme by mutableStateOf(theme)
  private var currentZoom by mutableStateOf(zoom)

  /** The map, as the window lays it out. */
  @Composable
  internal fun Content() {
    MicropolisTheme(currentTheme) { CityMap(state, currentZoom) }
  }

  /** The pictures of the map for photo mode, which show the animated effects as they are now. */
  public fun photos(): PhotoSource =
    MapPhotos(state) { TimeUnit.NANOSECONDS.toMillis(System.nanoTime()).toInt() }

  override fun setAppearance(theme: InterfaceTheme, zoom: Float) {
    currentTheme = theme
    currentZoom = zoom
  }
}
