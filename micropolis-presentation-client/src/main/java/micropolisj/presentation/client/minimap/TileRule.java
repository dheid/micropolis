package micropolisj.presentation.client.minimap;

import micropolisj.foundation.view.MapSource;

/** How a map state chooses what a tile shows. */
@FunctionalInterface
interface TileRule {
  MiniMapCell cell(MapSource city, int x, int y, char tile);
}
