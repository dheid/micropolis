package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import kotlin.math.ceil
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.maplook.motion.curve.SpritePoses
import micropolisj.presentation.compose.GamePicture
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

/** A dark blue instead of black, 40 % opaque. */
private val SHADOW_COLOR = Color(0x66101828)

/** The soft shadow is blurred by a sixteenth of a tile for every so many units of height. */
private const val HEIGHT_PER_BLURRED_UNIT = 4f

/** At this height the soft shadow would have faded away. */
private const val VANISHING_ALTITUDE = 40f

private val HARD_SHADOW = ColorFilter.tint(SHADOW_COLOR, BlendMode.SrcIn)

// compiled once; the effect holds no state of a drawing
private val softShadow: RuntimeEffect = RuntimeEffect.makeForShader(SPRITE_SHADOW)

private val blurSampling = FilterMipmap(FilterMode.LINEAR, MipmapMode.NONE)

/**
 * Draws the shadow that each flying one of [sprites] casts to its lower right, on a map of tiles
 * [tile] pixels large: the further from the sprite, the higher it flies.
 */
internal fun DrawScope.drawSpriteShadows(
  sprites: Array<SpriteView>,
  images: SpriteImages,
  tile: Int,
  scaling: MapScaling,
  shadow: SpriteShadow,
  glidePermille: Int = 1000,
  poses: SpritePoses = SpritePoses(SpritePoses::straight),
) {
  if (shadow == SpriteShadow.NONE) return
  for (sprite in sprites) {
    if (!sprite.isVisible) continue
    val pose = poses.poseOf(sprite, glidePermille)
    val altitude = pose.altitude()
    if (altitude == 0f) continue
    val image = images.frame(sprite.kind, pose.frame() - 1) ?: continue
    val shift = mapPixels(altitude, tile)
    val area = spriteArea(sprite, pose, image, tile).translate(shift, shift)
    val shown = image.shownAt(onScreen(tile))
    turned(pose.turnDegrees(), area) {
      if (shadow == SpriteShadow.SOFT) {
        drawSoftShadow(shown, area, altitude)
      } else {
        drawHardShadow(shown.image, area, scaling, isTurned = pose.turnDegrees() != 0f)
      }
    }
  }
}

// a turned picture is mixed from its pixels, so that its outline does not break into steps
private fun DrawScope.drawHardShadow(
  image: ImageBitmap,
  area: IntRect,
  scaling: MapScaling,
  isTurned: Boolean,
) {
  if (isTurned) {
    drawImage(
      image,
      IntOffset.Zero,
      IntSize(image.width, image.height),
      area.topLeft,
      area.size,
      colorFilter = HARD_SHADOW,
      filterQuality = FilterQuality.Low,
    )
  } else {
    drawPixels(
      image,
      scaling,
      dstOffset = area.topLeft,
      dstSize = area.size,
      colorFilter = HARD_SHADOW,
    )
  }
}

// the picture of the sprite, blurred into [area] and beyond it by the radius of the blur
private fun DrawScope.drawSoftShadow(picture: GamePicture, area: IntRect, altitude: Float) {
  val image = picture.image
  // the shader counts in the pixels of the picture
  val radius = altitude / HEIGHT_PER_BLURRED_UNIT * picture.tileSize / UNITS_PER_TILE
  val scale = area.width.toFloat() / image.width
  val alpha = SHADOW_COLOR.alpha * (1 - altitude / VANISHING_ALTITUDE)
  val builder = RuntimeShaderBuilder(softShadow)
  builder.child(
    "image",
    image.asSkiaBitmap().makeShader(FilterTileMode.DECAL, FilterTileMode.DECAL, blurSampling, null),
  )
  builder.uniform("radius", radius)
  builder.uniform(
    "color",
    SHADOW_COLOR.red * alpha,
    SHADOW_COLOR.green * alpha,
    SHADOW_COLOR.blue * alpha,
    alpha,
  )
  val placement =
    Matrix33(scale, 0f, area.left.toFloat(), 0f, scale, area.top.toFloat(), 0f, 0f, 1f)
  val margin = ceil(radius * scale)
  drawRect(
    ShaderBrush(builder.makeShader(placement).asComposeShader()),
    topLeft = Offset(area.left - margin, area.top - margin),
    size = Size(area.width + 2 * margin, area.height + 2 * margin),
  )
}
