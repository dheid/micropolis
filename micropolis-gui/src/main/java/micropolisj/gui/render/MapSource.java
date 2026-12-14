package micropolisj.gui.render;

import java.util.function.Supplier;
import micropolisj.engine.CityOverlays;
import micropolisj.engine.Micropolis;
import micropolisj.engine.map.TileView;
import micropolisj.engine.view.MapEventSource;
import micropolisj.engine.view.SpriteView;

/** What a map view shows of a city and listens to. */
public record MapSource(
    TileView tiles, CityOverlays overlays, Supplier<SpriteView[]> sprites, MapEventSource events) {

  public static MapSource from(Micropolis city) {
    return new MapSource(
        city.getCityMap(), city.getOverlays(), city::getSprites, city.getMapEvents());
  }
}
