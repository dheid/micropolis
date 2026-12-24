package micropolisj.presentation.compose

import java.util.concurrent.ConcurrentHashMap
import micropolisj.presentation.client.maplook.GraphicsSet

/**
 * The tile sheets of the graphics [set], each loaded once, by the name the tile recipe gives it.
 * Any thread may ask, because the atlases of the light of the day are built in the background.
 */
public class TileSheets(internal val set: GraphicsSet = GraphicsSet.classic()) {
  private val sheets = ConcurrentHashMap<String, GamePicture>()

  /** The edge of a tile that is drawn from these sheets with all their pixels. */
  internal val tileSize: Int
    get() = set.tileSize

  /**
   * The sheet [name], for example `roads`; a classic one that stands in has fewer pixels for a tile
   * than the [set].
   */
  internal fun sheet(name: String): GamePicture =
    sheets.computeIfAbsent(name) { loadGamePicture(set, "tiles", "$name.png") }

  /**
   * The heights of the sheet [name], of the same size (docs/ART_DIRECTION.md, "The height
   * pictures"), or none if the [set] has no height picture for it. It is read anew each time,
   * because only the atlas of the heights asks, once.
   */
  internal fun heights(name: String): GamePicture? = findGamePicture(set, "heights", "$name.png")
}
