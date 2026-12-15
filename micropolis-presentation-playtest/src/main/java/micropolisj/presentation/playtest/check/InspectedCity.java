package micropolisj.presentation.playtest.check;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import micropolisj.engine.CensusView;
import micropolisj.engine.economy.BudgetView;
import micropolisj.engine.simulation.SimulationTime;
import micropolisj.foundation.map.TileView;

/** What the checks look at in a city. */
public record InspectedCity(
    Supplier<SimulationTime> time,
    BudgetView budget,
    IntSupplier population,
    CensusView census,
    TileView map,
    Supplier<byte[]> saved) {}
