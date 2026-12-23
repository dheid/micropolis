package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asSkiaBitmap
import java.nio.ByteBuffer
import java.nio.ByteOrder
import micropolisj.foundation.view.SpriteKind
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.GamePicture
import micropolisj.presentation.compose.findGamePicture

/** The pictures of the sprites of the graphics [set], each frame loaded once when first drawn. */
internal class SpriteImages(private val set: GraphicsSet = GraphicsSet.classic()) {
  private val frames = mutableMapOf<Pair<SpriteKind, Int>, GamePicture?>()
  private val tinted = mutableMapOf<Triple<SpriteKind, Int, TileTint>, GamePicture?>()

  /** The picture of the [frame] of [kind], counted from 0, or none if the game has none. */
  fun frame(kind: SpriteKind, frame: Int): GamePicture? =
    frames.getOrPut(kind to frame) {
      findGamePicture(set, "sprites", "obj${kind.objectId}-$frame.png")
    }

  /**
   * The picture of the [frame] of [kind] in the light of [tint], recolored once as the tiles of the
   * atlas are. An explosion keeps its color, as the flames of the map do.
   */
  fun frame(kind: SpriteKind, frame: Int, tint: TileTint): GamePicture? {
    if (tint === TileTints.none() || kind == SpriteKind.EXP) return frame(kind, frame)
    return tinted.getOrPut(Triple(kind, frame, tint)) {
      frame(kind, frame)?.let { recolored(it, tint) }
    }
  }

  /**
   * A copy of [picture] in the light of [tint], for a picture that is no tile: the cell 0 is none
   * of the cells a tint treats specially.
   */
  fun recolored(picture: GamePicture, tint: TileTint): GamePicture {
    val image = picture.image
    val copy = ImageBitmap(image.width, image.height)
    Canvas(copy).drawImage(image, Offset.Zero, Paint())
    val skia = copy.asSkiaBitmap()
    val bytes = checkNotNull(skia.readPixels()) { "The picture has no pixels" }
    // a pixel is four bytes in the order BGRA, so a little-endian int is its ARGB value
    val pixels = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asIntBuffer()
    for (index in 0 until pixels.limit()) {
      val argb = pixels[index]
      pixels.put(index, argb and COLOR_MASK.inv() or (tint.colorOf(0, argb) and COLOR_MASK))
    }
    check(skia.installPixels(bytes)) { "The picture takes no pixels" }
    skia.setImmutable()
    return picture.with(copy)
  }

  private companion object {
    const val COLOR_MASK = 0xFFFFFF
  }
}
