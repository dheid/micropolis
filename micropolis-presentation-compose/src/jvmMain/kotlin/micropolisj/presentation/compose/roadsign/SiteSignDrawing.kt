package micropolisj.presentation.compose.roadsign

import androidx.compose.ui.graphics.drawscope.DrawScope
import micropolisj.foundation.map.CityLocation
import micropolisj.gameplay.tool.SiteNeed
import micropolisj.presentation.client.map.ToolMark

/**
 * Draws what a zone would lack into the frame of its tool, on tiles [tile] pixels large: one need
 * on the center tile, two beside it, the bolt left and the road sign right. The bolt is a picture
 * of the tile sheets, so [drawBolt] draws it on the tile it is given.
 */
internal fun DrawScope.drawSiteSigns(
  cursor: ToolMark,
  tile: Int,
  drawBolt: DrawScope.(CityLocation) -> Unit,
) {
  if (cursor.missing.isEmpty()) return
  val x = cursor.area.x + 1
  val y = cursor.area.y + 1
  val aside = if (cursor.missing.size > 1) 1 else 0
  if (SiteNeed.POWER in cursor.missing) {
    drawBolt(CityLocation(x - aside, y))
  }
  if (SiteNeed.ROAD in cursor.missing) {
    drawRoadSign(CityLocation(x + aside, y), tile)
  }
}
