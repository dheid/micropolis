package micropolisj.presentation.compose.map.layers

import androidx.compose.runtime.staticCompositionLocalOf

/** Hears when the large map is composed and when the draw code of a group runs, for a test. */
internal interface MapProbe {
  fun composed() {}

  fun drew(group: MapGroup) {}

  fun kept(group: MapGroup) {}
}

internal val LocalMapProbe = staticCompositionLocalOf<MapProbe> { object : MapProbe {} }
