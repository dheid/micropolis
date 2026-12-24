package micropolisj.presentation.compose.map.tile

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.compose.GamePicture
import micropolisj.presentation.compose.TileSheets

/**
 * All tiles of the game in one unchangeable picture: the tile with the number n at column n % 32
 * and row n / 32, [tileSize] pixels each, recolored by the tint.
 */
internal class TileAtlas
private constructor(private val picture: GamePicture, private val tileCount: Int) {
  constructor(
    frames: TileFrames,
    sheets: TileSheets,
    tint: TileTint,
    withoutCars: Boolean = false,
  ) : this(
    GamePicture(
      AtlasPicture(frames, sheets, withoutCars).drawn(tint),
      sheets.tileSize,
      sheets.set.isAveraged,
    ),
    frames.tileCount,
  )

  val image: ImageBitmap
    get() = picture.image

  /** The edge of a tile in the [image], in pixels. */
  val tileSize: Int
    get() = picture.tileSize

  /** Whether a pixel of the screen that shows several pixels of the [image] shows their mean. */
  val isAveraged: Boolean
    get() = picture.isAveraged

  /**
   * The atlas to draw tiles [tileOnScreen] pixels of the screen large from without the tile shader:
   * this one, or its averaged copy with as many pixels as the screen shows ([GamePicture.shownAt]).
   */
  fun shownAt(tileOnScreen: Double): TileAtlas {
    val shown = picture.shownAt(tileOnScreen)
    return if (shown === picture) this else TileAtlas(shown, tileCount)
  }

  /**
   * The top left pixel of the tile with [number] in [image]; that of dirt for a number above all
   * tiles.
   */
  fun origin(number: Int): IntOffset {
    val shown = if (number < tileCount) number else DIRT.code
    return IntOffset(shown % COLUMNS * tileSize, shown / COLUMNS * tileSize)
  }

  companion object {
    /** The number of tiles in a row of the picture. */
    const val COLUMNS = 32

    /**
     * The heights of every tile, each in the cell its picture has in the atlas of the pictures, or
     * none if the set of the [sheets] has no height picture at all.
     */
    fun ofHeights(frames: TileFrames, sheets: TileSheets): TileAtlas? =
      HeightAtlasPicture(frames, sheets).drawn()?.let {
        TileAtlas(GamePicture(it, sheets.tileSize, isAveraged = false), frames.tileCount)
      }
  }
}
