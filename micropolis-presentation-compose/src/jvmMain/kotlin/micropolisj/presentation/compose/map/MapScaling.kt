package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.skiaCanvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.google.common.base.Preconditions.checkState
import kotlin.math.hypot
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.map.TileLoops
import micropolisj.presentation.client.maplook.UpscaleChoice
import micropolisj.presentation.client.maplook.light.WindowLights
import micropolisj.presentation.client.maplook.terrain.FrameBlend
import micropolisj.presentation.client.maplook.terrain.Surf
import micropolisj.presentation.client.maplook.terrain.TreeSway
import micropolisj.presentation.client.maplook.terrain.ZoomOutSampling
import micropolisj.presentation.compose.effect.bindSoftBorders
import micropolisj.presentation.compose.map.tile.TileAtlas
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.ImageInfo
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import org.jetbrains.skia.Shader

/** How the map scales its pictures to the size of its tiles on the screen. */
internal enum class MapScaling {
  /** Every pixel of the picture becomes a block of whole pixels of the screen. */
  PIXELATED,

  /** As crisp as [PIXELATED], but the borders between two pixels are smoothed. */
  SMOOTH,
}

// compiled once; the effects hold no state of a drawing
private val sharpBilinear: RuntimeEffect = RuntimeEffect.makeForShader(SHARP_BILINEAR)
private val nearestPixel: RuntimeEffect = RuntimeEffect.makeForShader(NEAREST_PIXEL)
private val spriteUpscale: RuntimeEffect = RuntimeEffect.makeForShader(SPRITE_UPSCALE)

private val linear = FilterMipmap(FilterMode.LINEAR, MipmapMode.NONE)
private val nearest = FilterMipmap(FilterMode.NEAREST, MipmapMode.NONE)

/**
 * How many pixels of the screen a tile of [tile] pixels of the map is wide, because the display and
 * the zoom of the map scale the canvas before it reaches the screen.
 */
internal fun DrawScope.onScreen(tile: Int): Double {
  val device = drawContext.canvas.skiaCanvas.localToDeviceAsMatrix33.mat
  return tile * hypot(device[0], device[3]).toDouble()
}

/**
 * Draws the part [srcOffset], [srcSize] of [image] into [dstOffset], [dstSize] by [scaling], with
 * the opacity [alpha].
 */
internal fun DrawScope.drawPixels(
  image: ImageBitmap,
  scaling: MapScaling,
  srcOffset: IntOffset = IntOffset.Zero,
  srcSize: IntSize = IntSize(image.width, image.height),
  dstOffset: IntOffset = IntOffset.Zero,
  dstSize: IntSize = srcSize,
  colorFilter: ColorFilter? = null,
  alpha: Float = 1f,
) {
  if (scaling == MapScaling.PIXELATED) {
    drawImage(
      image,
      srcOffset,
      srcSize,
      dstOffset,
      dstSize,
      alpha = alpha,
      colorFilter = colorFilter,
      filterQuality = FilterQuality.None,
    )
    return
  }
  drawRect(
    ShaderBrush(
      sharpShader(image, IntOffset.Zero, srcOffset, srcSize, dstOffset, dstSize).asComposeShader()
    ),
    topLeft = Offset(dstOffset.x.toFloat(), dstOffset.y.toFloat()),
    size = Size(dstSize.width.toFloat(), dstSize.height.toFloat()),
    alpha = alpha,
    colorFilter = colorFilter,
  )
}

/**
 * Draws all of [image] into [dstOffset], [dstSize] with smooth edges, redrawn by the xBR upscaler
 * of the tile shader, with the opacity [alpha].
 */
internal fun DrawScope.drawUpscaled(
  image: ImageBitmap,
  dstOffset: IntOffset,
  dstSize: IntSize,
  alpha: Float,
) {
  val srcSize = IntSize(image.width, image.height)
  val device = drawContext.canvas.skiaCanvas.localToDeviceAsMatrix33.mat
  val builder = RuntimeShaderBuilder(spriteUpscale)
  builder.uniform(
    "scale",
    dstSize.width.toFloat() / srcSize.width * hypot(device[0], device[3]),
    dstSize.height.toFloat() / srcSize.height * hypot(device[1], device[4]),
  )
  builder.uniform("imageSize", srcSize.width.toFloat(), srcSize.height.toFloat())
  val shader =
    placed(builder, image, nearest, IntOffset.Zero, IntOffset.Zero, srcSize, dstOffset, dstSize)
  drawRect(
    ShaderBrush(shader.asComposeShader()),
    topLeft = Offset(dstOffset.x.toFloat(), dstOffset.y.toFloat()),
    size = Size(dstSize.width.toFloat(), dstSize.height.toFloat()),
    alpha = alpha,
  )
}

// the picture placed so that its part fills the target; [origin] is where the picture starts in
// the pixels that [srcOffset] counts, so that a part of a larger picture is placed by the same
// numbers as that picture, and is mixed exactly as it
private fun DrawScope.sharpShader(
  image: ImageBitmap,
  origin: IntOffset,
  srcOffset: IntOffset,
  srcSize: IntSize,
  dstOffset: IntOffset,
  dstSize: IntSize,
): org.jetbrains.skia.Shader {
  val scaleX = dstSize.width.toFloat() / srcSize.width
  val scaleY = dstSize.height.toFloat() / srcSize.height
  // the display and the zoom of the map scale the canvas before it reaches the screen
  val device = drawContext.canvas.skiaCanvas.localToDeviceAsMatrix33.mat
  val builder = RuntimeShaderBuilder(sharpBilinear)
  builder.uniform(
    "scale",
    scaleX * hypot(device[0], device[3]),
    scaleY * hypot(device[1], device[4]),
  )
  return placed(builder, image, linear, origin, srcOffset, srcSize, dstOffset, dstSize)
}

// the nearest pixel, found in the pixels of the larger picture as [sharpShader] finds it
private fun nearestShader(
  image: ImageBitmap,
  origin: IntOffset,
  srcOffset: IntOffset,
  srcSize: IntSize,
  dstOffset: IntOffset,
  dstSize: IntSize,
): org.jetbrains.skia.Shader =
  placed(
    RuntimeShaderBuilder(nearestPixel),
    image,
    nearest,
    origin,
    srcOffset,
    srcSize,
    dstOffset,
    dstSize,
  )

// [builder] with [image] as its child, placed by the part of the picture and its target
private fun placed(
  builder: RuntimeShaderBuilder,
  image: ImageBitmap,
  sampling: FilterMipmap,
  origin: IntOffset,
  srcOffset: IntOffset,
  srcSize: IntSize,
  dstOffset: IntOffset,
  dstSize: IntSize,
): org.jetbrains.skia.Shader {
  val scaleX = dstSize.width.toFloat() / srcSize.width
  val scaleY = dstSize.height.toFloat() / srcSize.height
  builder.child(
    "image",
    image.asSkiaBitmap().makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, sampling, null),
  )
  builder.uniform("origin", origin.x.toFloat(), origin.y.toFloat())
  val placement =
    Matrix33(
      scaleX,
      0f,
      dstOffset.x - srcOffset.x * scaleX,
      0f,
      scaleY,
      dstOffset.y - srcOffset.y * scaleY,
      0f,
      0f,
      1f,
    )
  return builder.makeShader(placement)
}

/**
 * Draws as [drawPixels] does, but gives every pixel of the screen wholly to one picture, so that
 * pictures side by side leave no seam where their border falls inside a pixel of the screen.
 * [image] is a part of a larger picture that starts at [origin] of it, and [srcOffset] counts the
 * pixels of the larger picture; the pixels come out as if the larger picture were drawn.
 */
internal fun DrawScope.drawSeamless(
  image: ImageBitmap,
  origin: IntOffset,
  scaling: MapScaling,
  srcOffset: IntOffset,
  srcSize: IntSize,
  dstOffset: IntOffset,
  dstSize: IntSize,
) {
  val shader =
    if (scaling == MapScaling.PIXELATED) {
      nearestShader(image, origin, srcOffset, srcSize, dstOffset, dstSize)
    } else {
      sharpShader(image, origin, srcOffset, srcSize, dstOffset, dstSize)
    }
  val paint =
    Paint().apply {
      isAntiAlias = false
      this.shader = shader.asComposeShader()
    }
  drawIntoCanvas {
    it.drawRect(
      dstOffset.x.toFloat(),
      dstOffset.y.toFloat(),
      (dstOffset.x + dstSize.width).toFloat(),
      (dstOffset.y + dstSize.height).toFloat(),
      paint,
    )
  }
}

/**
 * The blue byte of a pixel of the numbers holds the kind of surface below this value and the phase
 * of the loop in steps of it; `TileShader` reads both with it.
 */
internal const val PHASE_STEP: Int = 8

private const val BYTE_VALUES = 256

/** The largest phase plus one that the blue byte of a pixel of the numbers can hold. */
private const val MOST_PHASES = BYTE_VALUES / PHASE_STEP - 1
private const val BYTE_MASK = 0xff
private const val BYTE_BITS = 8
private const val BYTES_PER_PIXEL = 4

/**
 * The images of the loops as a picture for the tile shader: the row of a tile holds in its column
 * `k` the tile it shows `k` frames later (`TileLoops`), the low byte of the number in red, the high
 * one in green, and in blue 1 if that image blends into the next one (`FrameBlend`). The shader
 * reads the columns up to the frame of the period, plus the phase of a place, plus one for the next
 * image, so two periods are enough. Made once, because the loops never change.
 */
private val LOOP_TABLE: Bitmap by lazy { loopTable(TileFrames.load()) }

private fun loopTable(frames: TileFrames): Bitmap {
  val period = TileLoops.period()
  checkState(period <= MOST_PHASES, "a period of %s frames does not fit the numbers", period)
  val width = 2 * period
  val bytes = ByteArray(width * frames.tileCount * BYTES_PER_PIXEL)
  var at = 0
  for (tile in 0 until frames.tileCount) {
    for (column in 0 until width) {
      val image = TileLoops.imageAfter(tile, column)
      val number = frames.tileNumber(image)
      // BGRA, so blue is the first byte, green the second and red the third
      bytes[at] = if (FrameBlend.blends(image)) 1 else 0
      bytes[at + 1] = (number shr BYTE_BITS).toByte()
      bytes[at + 2] = (number and BYTE_MASK).toByte()
      bytes[at + 3] = BYTE_MASK.toByte()
      at += BYTES_PER_PIXEL
    }
  }
  val info = ImageInfo(width, frames.tileCount, ColorType.BGRA_8888, ColorAlphaType.PREMUL)
  return Bitmap().apply {
    installPixels(info, bytes, info.minRowBytes)
    setImmutable()
  }
}

private const val PERMILLE = 1000f

internal fun atlasShader(atlas: TileAtlas): Shader =
  atlas.image.asSkiaBitmap().makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, nearest, null)

// compiled once; the effect holds no state of a drawing
private val tileMap: RuntimeEffect = RuntimeEffect.makeForShader(TILE_MAP_SHADER)

/**
 * Draws all tiles of [layer] with one shader call, from the picture of their numbers and the atlas;
 * the map looks as when its chunks are drawn. It runs for the pixels on the screen only, so the map
 * must clip to its box.
 */
internal fun DrawScope.drawTilesByShader(scene: MapScene) {
  val layer = scene.layer
  val tileSize = scene.tileSize
  val pictured = layer.atlas.tileSize
  // the shader counts in the pixels of the atlas
  val s = tileSize / pictured.toFloat()
  val columns = layer.columns
  val rows = layer.rows
  val device = drawContext.canvas.skiaCanvas.localToDeviceAsMatrix33.mat
  val builder = RuntimeShaderBuilder(tileMap)
  val numbers = bindNumbers(builder, layer)
  val light = scene.light
  builder.child(
    "atlas",
    atlasShader(if (light == null) layer.atlas else layer.lightAtlas(light.from)),
  )
  builder.child(
    "atlasTo",
    atlasShader(if (light == null) layer.atlas else layer.lightAtlas(light.to)),
  )
  builder.uniform("lightMix", (light?.toPermille ?: 0) / PERMILLE)
  val scaleX = s * hypot(device[0], device[3])
  val scaleY = s * hypot(device[1], device[4])
  builder.uniform("scale", scaleX, scaleY)
  bindAtlasSize(builder, layer)
  val tileOnScreen = (pictured * minOf(scaleX, scaleY)).toDouble()
  val upscaled = scene.smoothPixelArt && UpscaleChoice.isUpscaledAt(tileOnScreen, pictured)
  // the smooth pixel art falls back to sharp bilinear where it does not upscale
  val sharp = scene.scaling == MapScaling.SMOOTH || scene.smoothPixelArt
  builder.uniform("sharp", if (sharp) 1f else 0f)
  builder.uniform("water", if (scene.waterShimmer) 1f else 0f)
  builder.uniform("flood", if (scene.floodAnimation) 1f else 0f)
  builder.uniform("waterPhase", layer.waterPhase)
  bindSoftBorders(builder, layer, scene.softBorders, numbers)
  builder.uniform("sway", if (scene.swayingTrees && !layer.isReducedMotion) 1f else 0f)
  builder.uniform("swayShift", TreeSway.MAX_SHIFT)
  builder.uniform("swayWave", TreeSway.WAVE_TILES.toFloat())
  builder.uniform("swayLean", scene.treeLean.toFloat())
  builder.uniform("surf", if (scene.surf) 1f else 0f)
  builder.uniform("surfWidth", Surf.FOAM_WIDTH.toFloat())
  builder.uniform("surfMax", Surf.MAX_FOAM)
  builder.uniform("surfStill", if (layer.isReducedMotion) 1f else 0f)
  builder.uniform("area", samplesPerAxis(scene, tileOnScreen))
  bindUpscale(builder, layer, upscaled, numbers)
  val blend = if (scene.blendedAnimations && !layer.isReducedMotion) scene.blendShare else 0f
  builder.uniform("blend", blend)
  bindWindows(builder, layer, scene, numbers)
  val paint =
    Paint().apply {
      isAntiAlias = false
      shader = builder.makeShader(Matrix33(s, 0f, 0f, 0f, s, 0f, 0f, 0f, 1f)).asComposeShader()
    }
  drawIntoCanvas {
    it.drawRect(0f, 0f, (columns * tileSize).toFloat(), (rows * tileSize).toFloat(), paint)
  }
}

/**
 * Gives a shader that reads which tile lies where ([DRAWN_GROUND]) the numbers of [layer], the
 * images of its loops and their frame; the result is the shader of the numbers.
 */
internal fun bindNumbers(builder: RuntimeShaderBuilder, layer: MapLayer): Shader {
  val numbers =
    layer.numbers().makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, nearest, null)
  builder.child("numbers", numbers)
  builder.child(
    "loops",
    LOOP_TABLE.makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, nearest, null),
  )
  builder.uniform("loopFrame", layer.loopFrameInPeriod.toFloat())
  return numbers
}

/**
 * Gives a shader that reads the atlas ([DRAWN_GROUND]) the size of its tiles and of the map of
 * [layer] in its pixels.
 */
internal fun bindAtlasSize(builder: RuntimeShaderBuilder, layer: MapLayer) {
  val tile = layer.atlas.tileSize.toFloat()
  builder.uniform("tileSize", tile)
  builder.uniform("mapSize", layer.columns * tile, layer.rows * tile)
  builder.uniform("atlasColumns", TileAtlas.COLUMNS.toFloat())
}

// the samples per axis the tile shader averages for tiles [tileOnScreen] pixels wide: 1 for the
// classic pictures while the calm zoom-out is off, but a finer picture never loses a line
private fun samplesPerAxis(scene: MapScene, tileOnScreen: Double): Float {
  val atlas = scene.layer.atlas
  val averages = scene.calmZoomOut || atlas.isAveraged
  return if (averages) ZoomOutSampling.samplesPerAxis(tileOnScreen, atlas.tileSize).toFloat()
  else 1f
}

// the smooth pixel art: the mask of the tiles that are upscaled, or the tile numbers again (which
// the shader does not read) while nothing is upscaled
private fun bindUpscale(
  builder: RuntimeShaderBuilder,
  layer: MapLayer,
  upscaled: Boolean,
  numbers: Shader,
) {
  val mask =
    if (upscaled) {
      layer.upscaleMask().makeShader(FilterTileMode.CLAMP, FilterTileMode.CLAMP, nearest, null)
    } else {
      numbers
    }
  builder.child("upscale", mask)
  builder.uniform("smooth", if (upscaled) 1f else 0f)
}

// the windows without power: the picture of the dark windows and the level of the night, or the
// tile
// numbers again (which the shader does not read at level 0) while the effect is off
private fun bindWindows(
  builder: RuntimeShaderBuilder,
  layer: MapLayer,
  scene: MapScene,
  numbers: Shader,
) {
  val level = if (scene.darkWindows) scene.lightLevel else 0f
  builder.child("windows", if (level > 0f) layer.windows.shader() else numbers)
  builder.uniform("windowDark", level)
  builder.uniform("windowLuma", WindowLights.WINDOW_LUMA)
  builder.uniform(
    "windowUnlit",
    WindowLights.UNLIT_RED,
    WindowLights.UNLIT_GREEN,
    WindowLights.UNLIT_BLUE,
  )
}
