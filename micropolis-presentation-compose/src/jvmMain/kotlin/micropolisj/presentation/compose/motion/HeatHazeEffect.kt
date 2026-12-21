package micropolisj.presentation.compose.motion

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import micropolisj.presentation.client.maplook.effect.HeatHaze
import micropolisj.presentation.compose.effect.MapPostEffect
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Image
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode

private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/** A picture without heat, which the effect reads until it has a look. */
private val cold: Image by lazy {
  Image.makeRaster(ImageInfo(1, 1, ColorType.ALPHA_8, ColorAlphaType.PREMUL), ByteArray(1), 1)
}

/**
 * Where the haze stands at one moment: the [heat] of the tiles, [tile] the pixels of the screen a
 * tile is large, [originX] and [originY] the place of the corner of the map on the screen in
 * pixels, and [millis] the time of the ripples.
 */
internal data class HazeLook(
  val heat: Image,
  val originX: Float,
  val originY: Float,
  val tile: Float,
  val millis: Int,
)

/**
 * The effect that bends the map over the hot tiles of [look]. A change of the look draws the layer
 * of the effect again without composing it again; without a look it keeps the picture.
 */
internal class HeatHazeEffect {
  var look: HazeLook? by mutableStateOf(null)

  val effect: MapPostEffect =
    MapPostEffect(
      HEAT_HAZE_EFFECT,
      uniforms = { builder, _ ->
        val place = look
        val tile = place?.tile ?: 1f
        // the picture has a pixel per tile, which the matrix lays over the pixels of the screen
        val onScreen =
          Matrix33(tile, 0f, place?.originX ?: 0f, 0f, tile, place?.originY ?: 0f, 0f, 0f, 1f)
        builder.child(
          "heat",
          (place?.heat ?: cold).makeShader(
            FilterTileMode.DECAL,
            FilterTileMode.DECAL,
            nearest,
            onScreen,
          ),
        )
        builder.uniform("tile", tile)
        builder.uniform("time", (place?.millis ?: 0).toFloat())
        builder.uniform("period", HeatHaze.RIPPLE_MILLIS.toFloat())
        builder.uniform("wave", HeatHaze.WAVE_TILES)
        builder.uniform("shift", if (place == null) 0f else HeatHaze.MAX_SHIFT)
        builder.uniform("rise", HeatHaze.RISE_TILES.toFloat())
      },
    )
}
