package micropolisj.foundation.view;

import java.util.function.Supplier;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.timing.WindDirection;

/**
 * What a map view shows of a city and listens to; {@code wind} tells where the wind of the month
 * blows to, when asked.
 */
public record MapSource(
    TileView tiles,
    CityOverlays overlays,
    Supplier<SpriteView[]> sprites,
    MapEventSource events,
    Supplier<WindDirection> wind) {}
