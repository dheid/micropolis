package micropolisj.presentation.compose.light

import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.maplook.light.ContactShade
import micropolisj.presentation.client.maplook.light.TileHeights
import micropolisj.presentation.compose.effect.bindSoftBorders
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.UNITS_PER_TILE
import micropolisj.presentation.compose.map.atlasShader
import micropolisj.presentation.compose.map.bindAtlasSize
import micropolisj.presentation.compose.map.bindNumbers
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// compiled once; the effect holds no state of a drawing
private val contactShadeEffect: RuntimeEffect = RuntimeEffect.makeForShader(CONTACT_SHADE_SHADER)

// a tile number or a flag is not blended
private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

private const val STEPS = TileHeights.MAX_HEIGHT.toFloat()

/**
 * Darkens the foot of everything that stands up in [heights] and the land along the water that the
 * tiles of [layer] draw (bent as the soft borders do when [bent]), where a tile is [tileSize]
 * pixels large. With a [shadowLevel] above 0 the building shadows are drawn in the same pass, at
 * most as dark as the greater of the two shades, so that they never add up. The shade is black over
 * the tiles, so it only darkens; it runs for the pixels on the screen only, so the map must clip to
 * its box.
 */
internal fun DrawScope.drawContactShadows(
  layer: MapLayer,
  bent: Boolean,
  tileSize: Int,
  shadowLevel: Float,
) {
  val pictured = layer.atlas.tileSize
  // the shader counts in the pixels of the atlas
  val s = tileSize / pictured.toFloat()
  val heights = layer.heights
  val builder = RuntimeShaderBuilder(contactShadeEffect)
  builder.child("ground", heights.steppedShader())
  val numbers = bindNumbers(builder, layer)
  builder.child("atlas", atlasShader(layer.atlas))
  bindAtlasSize(builder, layer)
  bindSoftBorders(builder, layer, bent, numbers)
  // without shadows the child is a placeholder that the shader does not read
  builder.child(
    "shadow",
    if (shadowLevel > 0f) {
      // which counts in sixteenths of a tile
      val perUnit = pictured / UNITS_PER_TILE.toFloat()
      buildingShadowShader(
        heights,
        shadowLevel,
        Matrix33(perUnit, 0f, 0f, 0f, perUnit, 0f, 0f, 0f, 1f),
      )
    } else {
      heights.steppedShader()
    },
  )
  builder.uniform("shadowOn", if (shadowLevel > 0f) 1f else 0f)
  builder.uniform("reach", ContactShade.REACH)
  builder.uniform("maxShade", ContactShade.MAX_SHADE)
  builder.uniform("fullAt", ContactShade.FULL_AT / STEPS)
  // halfway to the next step, so that no rounding of the byte counts a tree as standing up
  builder.uniform("flatUpTo", (ContactShade.FLAT_UP_TO + 0.5f) / STEPS)
  builder.uniform("shoreShade", ContactShade.shoreShade())
  val paint =
    Paint().apply {
      isAntiAlias = false
      shader = builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f)).asComposeShader()
    }
  drawIntoCanvas {
    it.drawRect(
      0f,
      0f,
      (heights.width * tileSize).toFloat(),
      (heights.height * tileSize).toFloat(),
      paint,
    )
  }
}
