package micropolisj.presentation.compose.motion

import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asComposeShader
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import micropolisj.presentation.client.map.ToolMark
import micropolisj.presentation.client.maplook.effect.PreviewGlow
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder

// compiled once; the effect holds no state of a drawing
private val previewEffect: RuntimeEffect = RuntimeEffect.makeForShader(TOOL_PREVIEW_SHADER)

private const val BYTE_MAX = 255f
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val BYTE = 0xFF

/**
 * Lets the preview of the tool [cursor] glow on a map of tiles [tileSize] pixels large, [millis]
 * milliseconds into the pulse: an outline around its tiles and, on every tile the tool cannot build
 * on, a hatching and a broken outline (the whole spot, if no tile can be built on). The shader
 * paints over the pictures of the cursor, so a map without the effect draws as before.
 */
internal fun DrawScope.drawPreviewGlow(cursor: ToolMark, tileSize: Int, millis: Int) {
  val area = cursor.area
  val wholeSpotBlocked = PreviewGlow.isBlocked(area.width * area.height, cursor.blocked.size)
  glowRect(
    area.x * tileSize,
    area.y * tileSize,
    area.width * tileSize,
    area.height * tileSize,
    tileSize,
    millis,
    wholeSpotBlocked,
  )
  if (!wholeSpotBlocked) {
    for (tile in cursor.blocked) {
      glowRect(tile.x * tileSize, tile.y * tileSize, tileSize, tileSize, tileSize, millis, true)
    }
  }
}

private fun DrawScope.glowRect(
  left: Int,
  top: Int,
  width: Int,
  height: Int,
  tileSize: Int,
  millis: Int,
  blocked: Boolean,
) {
  val builder = RuntimeShaderBuilder(previewEffect)
  builder.uniform(
    "rect",
    left.toFloat(),
    top.toFloat(),
    (left + width).toFloat(),
    (top + height).toFloat(),
  )
  builder.uniform("outline", PreviewGlow.outlinePixels(tileSize))
  builder.uniform("glow", PreviewGlow.glowPixels(tileSize))
  builder.uniform("opacity", PreviewGlow.opacityAt(millis))
  builder.uniform("blocked", if (blocked) 1f else 0f)
  builder.uniform("spacing", PreviewGlow.hatchSpacingPixels(tileSize))
  builder.uniform("stripe", PreviewGlow.hatchStripePixels(tileSize))
  builder.uniform("gap", PreviewGlow.gapPixels(tileSize))
  builder.uniform("gapPeriod", PreviewGlow.gapPeriodPixels(tileSize))
  builder.uniform(
    "core",
    red(PreviewGlow.CORE_RGB),
    green(PreviewGlow.CORE_RGB),
    blue(PreviewGlow.CORE_RGB),
  )
  builder.uniform(
    "rim",
    red(PreviewGlow.RIM_RGB),
    green(PreviewGlow.RIM_RGB),
    blue(PreviewGlow.RIM_RGB),
  )
  val paint =
    Paint().apply {
      isAntiAlias = false
      shader = builder.makeShader().asComposeShader()
    }
  val reach = PreviewGlow.glowPixels(tileSize)
  drawIntoCanvas {
    it.drawRect(
      left - reach,
      top - reach,
      left + width + reach,
      top + height + reach,
      paint,
    )
  }
}

private fun red(rgb: Int): Float = ((rgb shr RED_SHIFT) and BYTE) / BYTE_MAX

private fun green(rgb: Int): Float = ((rgb shr GREEN_SHIFT) and BYTE) / BYTE_MAX

private fun blue(rgb: Int): Float = (rgb and BYTE) / BYTE_MAX
