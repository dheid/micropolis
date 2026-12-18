package micropolisj.presentation.window;

import micropolisj.foundation.view.MapSource;
import micropolisj.presentation.client.map.MapViewport;
import micropolisj.presentation.client.minimap.MiniMapModel;
import micropolisj.presentation.compose.map.CityMapState;

/** Builds the model of the small map that frames, moves and pans the large map. */
final class MiniMaps {
  private MiniMaps() {}

  static MiniMapModel forMap(MapSource city, CityMapState map) {
    return new MiniMapModel(city, new MapViewport(map.getView()));
  }
}
