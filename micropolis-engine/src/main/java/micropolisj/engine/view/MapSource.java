package micropolisj.engine.view;

import java.util.function.Supplier;
import micropolisj.engine.CityOverlays;
import micropolisj.engine.map.TileView;

/** What a map view shows of a city and listens to. */
public record MapSource(
    TileView tiles, CityOverlays overlays, Supplier<SpriteView[]> sprites, MapEventSource events) {}
