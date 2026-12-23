package micropolisj.presentation.compose.effect

import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.IntSize
import micropolisj.presentation.compose.map.SMOG_SHADER
import micropolisj.presentation.compose.map.UNITS_PER_TILE
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

/** A cloud of the haze is about this many tiles wide. */
private const val SMOG_GRAIN_TILES = 3

/** The share of the haze that the thinnest place of a cloud keeps. */
private const val SMOG_THINNEST = 0.55f

// compiled once; the effect holds no state of a drawing
private val smogEffect: RuntimeEffect = RuntimeEffect.makeForShader(SMOG_SHADER)

private val linear = FilterMipmap(FilterMode.LINEAR, MipmapMode.NONE)

/**
 * Draws the haze [smog] over a map of [columns] by [rows] tiles [tileSize] large as uneven clouds,
 * which stay at their place on the map. It runs for the pixels on the screen only, so the map must
 * clip to its box.
 */
internal fun DrawScope.drawSmogByShader(
  smog: ImageBitmap,
  columns: Int,
  rows: Int,
  tileSize: Int,
) {
  val s = tileSize / UNITS_PER_TILE.toFloat()
  val builder = RuntimeShaderBuilder(smogEffect)
  builder.child(
    "haze",
    smog.asSkiaBitmap().makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, linear, null),
  )
  builder.uniform(
    "cell",
    columns * UNITS_PER_TILE / smog.width.toFloat(),
    rows * UNITS_PER_TILE / smog.height.toFloat(),
  )
  builder.uniform("grain", (SMOG_GRAIN_TILES * UNITS_PER_TILE).toFloat())
  builder.uniform("thinnest", SMOG_THINNEST)
  val paint =
    Paint().apply {
      isAntiAlias = false
      shader = builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f)).asComposeShader()
    }
  drawIntoCanvas {
    it.drawRect(0f, 0f, (columns * tileSize).toFloat(), (rows * tileSize).toFloat(), paint)
  }
}

/** Draws the haze [smog] stretched over the map, its cells blending into each other. */
internal fun DrawScope.drawSmogPicture(
  smog: ImageBitmap,
  columns: Int,
  rows: Int,
  tileSize: Int,
) {
  drawImage(
    smog,
    dstSize = IntSize(columns * tileSize, rows * tileSize),
    filterQuality = FilterQuality.Medium,
  )
}
