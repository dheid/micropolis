package micropolisj.presentation.compose.effect

import micropolisj.presentation.client.maplook.terrain.SoftBorders
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.SHEET_TILE
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.Shader

private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/**
 * Gives the tile shader in [builder] what it needs to bend the borders of natural ground: the mask
 * of [layer] when [bent], else [unused], which the shader never reads, so that the mask picture is
 * not made while the effect is off, and the sizes in pixels of the tile pictures.
 */
internal fun bindSoftBorders(
  builder: RuntimeShaderBuilder,
  layer: MapLayer,
  bent: Boolean,
  unused: Shader,
) {
  val mask =
    if (bent) {
      layer.groundMask().makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, nearest, null)
    } else {
      unused
    }
  builder.child("soft", mask)
  builder.uniform("softBorders", if (bent) 1f else 0f)
  builder.uniform("softShift", SoftBorders.MAX_SHIFT * SHEET_TILE)
  builder.uniform("softWave", SoftBorders.WAVE_TILES * SHEET_TILE)
  builder.uniform("softBlend", SoftBorders.BLEND * SHEET_TILE)
}
