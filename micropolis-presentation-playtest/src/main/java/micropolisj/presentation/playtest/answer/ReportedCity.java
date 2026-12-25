package micropolisj.presentation.playtest.answer;

import java.util.Optional;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.DemandView;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.economy.BudgetView;
import micropolisj.gameplay.economy.LoanView;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.gameplay.view.PowerSupply;
import micropolisj.presentation.playtest.gamescenario.ScenarioStatus;

/** What the answers tell about a city. */
public record ReportedCity(
    Supplier<SimulationTime> time,
    Supplier<CityOptions> options,
    BudgetView budget,
    Supplier<BudgetNumbers> forecast,
    Supplier<LoanView> loan,
    IntSupplier population,
    DemandView demand,
    PowerSupply power,
    EvaluationView evaluation,
    CensusView census,
    TileView map,
    Supplier<Optional<ScenarioStatus>> scenario,
    Supplier<Optional<RunState>> run) {}
