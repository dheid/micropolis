package micropolisj.presentation.playtest.answer;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import micropolisj.engine.CensusView;
import micropolisj.engine.CityOptions;
import micropolisj.engine.DemandView;
import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.economy.BudgetView;
import micropolisj.engine.evaluation.EvaluationView;
import micropolisj.engine.simulation.SimulationTime;
import micropolisj.foundation.map.TileView;

/** What the answers tell about a city. */
public record ReportedCity(
    Supplier<SimulationTime> time,
    Supplier<CityOptions> options,
    BudgetView budget,
    Supplier<BudgetNumbers> forecast,
    IntSupplier population,
    DemandView demand,
    EvaluationView evaluation,
    CensusView census,
    TileView map) {}
