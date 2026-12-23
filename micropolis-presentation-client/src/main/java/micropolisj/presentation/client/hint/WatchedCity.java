package micropolisj.presentation.client.hint;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.gameplay.view.ZoneQuery;

/** The parts of a city that the hints watch. */
public record WatchedCity(
    TileView tiles,
    ZoneQuery zones,
    IntSupplier funds,
    IntSupplier cityTime,
    IntSupplier tripsWithoutDestination,
    Supplier<CityOptions> options,
    CityEventSource events) {}
