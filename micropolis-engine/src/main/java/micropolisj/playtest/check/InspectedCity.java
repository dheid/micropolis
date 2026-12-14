package micropolisj.playtest.check;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import micropolisj.engine.CensusView;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.map.TileView;
import micropolisj.engine.simulation.SimulationTime;

/** What the checks look at in a city. */
public record InspectedCity(
    Supplier<SimulationTime> time,
    CityBudget budget,
    IntSupplier population,
    CensusView census,
    TileView map,
    Supplier<byte[]> saved) {}
