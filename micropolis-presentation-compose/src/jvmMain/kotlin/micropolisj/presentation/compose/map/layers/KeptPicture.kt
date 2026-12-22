package micropolisj.presentation.compose.map.layers

import androidx.compose.ui.graphics.asComposeCanvas
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.skiaCanvas
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min
import micropolisj.presentation.client.maplook.effect.LayerRest
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.Matrix33
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Picture
import org.jetbrains.skia.PictureRecorder
import org.jetbrains.skia.Rect

// Skia shrinks the texture of a shader tile larger than about 2048 x 2048 pixels, which blurs it
private const val TEXTURE_SIZE = 1024

/**
 * Draws the passes of one group of the map. While they rest ([LayerRest]) they are recorded into a
 * picture and drawn as shaders of it, which Skia rasterizes once and keeps as textures, so that the
 * frames that replay the graphics layer of the group run none of their shaders. A group drawn anew
 * in quick succession is drawn directly, as the textures would cost more than they save.
 */
internal class KeptPicture(private val rest: LayerRest = LayerRest()) {
  /** Draws [passes] at [nowMillis] and tells whether they are kept. */
  fun draw(scope: DrawScope, nowMillis: Long, passes: DrawScope.() -> Unit): Boolean {
    rest.record(nowMillis)
    val target = scope.drawContext.canvas.skiaCanvas
    val matrix = target.localToDeviceAsMatrix33
    if (!rest.isResting || !matrix.isUpright()) {
      scope.passes()
      return false
    }
    val scaleX = matrix.mat[0]
    val scaleY = matrix.mat[4]
    val moveX = matrix.mat[2]
    val moveY = matrix.mat[5]
    // the pixels of the screen that the canvas covers, which the textures match one to one
    val area =
      Rect(
        floor(moveX),
        floor(moveY),
        ceil(scaleX * scope.size.width + moveX),
        ceil(scaleY * scope.size.height + moveY),
      )
    val picture = scope.record(area, matrix, passes)
    target.save()
    target.scale(1 / scaleX, 1 / scaleY)
    target.translate(-moveX, -moveY)
    target.drawTextures(picture, area)
    target.restore()
    // the shaders that drew it hold the picture as long as they need it
    picture.close()
    return true
  }

  // the passes see the matrix of the canvas, by which some choose how to sample
  private fun DrawScope.record(
    area: Rect,
    matrix: Matrix33,
    passes: DrawScope.() -> Unit,
  ): Picture =
    PictureRecorder().use { recorder ->
      val canvas = recorder.beginRecording(area)
      canvas.concat(matrix)
      CanvasDrawScope().draw(this, layoutDirection, canvas.asComposeCanvas(), size, passes)
      recorder.finishRecordingAsPicture()
    }

  private fun Canvas.drawTextures(picture: Picture, area: Rect) {
    Paint().use { paint ->
      paint.isAntiAlias = false
      var top = area.top
      while (top < area.bottom) {
        var left = area.left
        while (left < area.right) {
          val tile =
            Rect(
              left,
              top,
              min(left + TEXTURE_SIZE, area.right),
              min(top + TEXTURE_SIZE, area.bottom),
            )
          // the shader places its tile at the origin, so it is moved back to its place
          picture
            .makeShader(
              FilterTileMode.DECAL,
              FilterTileMode.DECAL,
              FilterMode.NEAREST,
              Matrix33.makeTranslate(tile.left, tile.top),
              tile,
            )
            .use { shader ->
              paint.shader = shader
              drawRect(tile, paint)
            }
          left += TEXTURE_SIZE
        }
        top += TEXTURE_SIZE
      }
    }
  }

  private fun Matrix33.isUpright(): Boolean =
    mat[1] == 0f && mat[3] == 0f && mat[0] > 0f && mat[4] > 0f
}
