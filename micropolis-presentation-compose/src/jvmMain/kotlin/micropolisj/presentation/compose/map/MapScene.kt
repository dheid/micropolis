package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.FilterQuality
import micropolisj.foundation.map.PlannedTilesView
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.chalk.ChalkLine
import micropolisj.presentation.client.map.ToolMark

/**
 * What the large map shows at one moment: the part of the map from [originX] and [originY] in
 * pixels of tiles [tileSize] large, the tiles of [layer], the [sprites], the [cursor] of the tool,
 * the tiles a stroke would build ([preview]) and the [chalk] drawn over it; [rowOffset] moves a row
 * of tiles sideways in an earthquake, [filter] scales the pictures.
 */
internal class MapScene(
  val layer: MapLayer,
  val sprites: Array<SpriteView>,
  val originX: Int,
  val originY: Int,
  val tileSize: Int,
  val rowOffset: (Int) -> Int,
  val cursor: ToolMark?,
  val preview: PlannedTilesView?,
  val chalk: List<ChalkLine>,
  val filter: FilterQuality,
)
