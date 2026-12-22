package micropolisj.presentation.compose.map.layers

import androidx.compose.runtime.staticCompositionLocalOf

/** Hears when the draw code of a group of the large map runs, for a test. */
internal interface MapProbe {
  fun drew(group: MapGroup) {}
}

internal val LocalMapProbe = staticCompositionLocalOf<MapProbe> { object : MapProbe {} }
