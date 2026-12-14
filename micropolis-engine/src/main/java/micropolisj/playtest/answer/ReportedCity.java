package micropolisj.playtest.answer;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import micropolisj.engine.CensusView;
import micropolisj.engine.CityOptions;
import micropolisj.engine.DemandView;
import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.economy.CityBudget;
import micropolisj.engine.evaluation.CityEval;
import micropolisj.engine.map.TileView;
import micropolisj.engine.simulation.SimulationTime;

/** What the answers tell about a city. */
public record ReportedCity(
    Supplier<SimulationTime> time,
    Supplier<CityOptions> options,
    CityBudget budget,
    Supplier<BudgetNumbers> forecast,
    IntSupplier population,
    DemandView demand,
    CityEval evaluation,
    CensusView census,
    TileView map) {}
