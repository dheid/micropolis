package micropolisj.presentation.compose.query

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.map.TileView
import micropolisj.presentation.client.maplook.terrain.WoodEdges
import micropolisj.presentation.client.query.PlaceArea
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.drawTiles
import micropolisj.presentation.compose.theme.MicropolisTheme

private val EDGE = 40.dp

/**
 * What stood at the place of [answer] in [city] when it was queried, drawn from [sheets]: the
 * building, or the place with its neighbors. It has no words of its own, because the title beside
 * it names the building.
 */
@Composable
internal fun PlacePicture(answer: ZoneAnswer, city: TileView, sheets: TileSheets) {
  val picture = remember(answer, sheets) { draw(answer, city, sheets) }
  val shape = MicropolisTheme.shapes.button
  Image(
    picture,
    contentDescription = null,
    Modifier.size(EDGE)
      .clip(shape)
      .border(MicropolisTheme.sizes.divider, MaterialTheme.colorScheme.outlineVariant, shape)
      .testTag("query.picture"),
    filterQuality = FilterQuality.High,
  )
}

private fun draw(answer: ZoneAnswer, city: TileView, sheets: TileSheets): ImageBitmap {
  val area = PlaceArea.around(city, answer.x, answer.y)
  val tile = sheets.tileSize
  val image = ImageBitmap(area.columns * tile, area.rows * tile)
  CanvasDrawScope().draw(
    Density(1f),
    LayoutDirection.Ltr,
    Canvas(image),
    Size(image.width.toFloat(), image.height.toFloat()),
  ) {
    translate(-area.x.toFloat() * tile, -area.y.toFloat() * tile) {
      drawTiles(
        WoodEdges.shownWith(sheets.set, city),
        TileFrames.load(),
        sheets,
        tile,
        area.x until area.x + area.columns,
        area.y until area.y + area.rows,
      )
    }
  }
  return image
}
