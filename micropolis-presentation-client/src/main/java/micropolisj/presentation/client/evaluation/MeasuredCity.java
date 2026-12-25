package micropolisj.presentation.client.evaluation;

import micropolisj.gameplay.economy.BudgetView;
import micropolisj.gameplay.evaluation.EvaluationView;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.gameplay.view.CityAverages;
import micropolisj.gameplay.view.CityEventSource;

/** The parts of a city that the measures are read from. */
public record MeasuredCity(
    SimulationTime time,
    EvaluationView evaluation,
    CityAverages averages,
    BudgetView budget,
    CityEventSource events) {}
