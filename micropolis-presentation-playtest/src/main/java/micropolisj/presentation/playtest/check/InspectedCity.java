package micropolisj.presentation.playtest.check;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.economy.BudgetView;
import micropolisj.gameplay.simulation.SimulationTime;

/** What the checks look at in a city. */
public record InspectedCity(
    Supplier<SimulationTime> time,
    BudgetView budget,
    IntSupplier population,
    CensusView census,
    TileView map,
    Supplier<byte[]> saved) {}
