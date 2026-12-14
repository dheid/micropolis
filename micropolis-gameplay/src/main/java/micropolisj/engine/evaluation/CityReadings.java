package micropolisj.engine.evaluation;

import java.util.function.IntSupplier;
import micropolisj.engine.CensusView;
import micropolisj.engine.DemandView;
import micropolisj.engine.economy.BudgetView;
import micropolisj.engine.view.CityAverages;

/**
 * The parts of a city the evaluation reads its numbers from.
 *
 * @param census the counts of the last map scan
 * @param averages crime, pollution, land value and traffic over the whole map
 * @param demand the demand for zones and the population it was computed for
 * @param budget the taxes and how well the services are funded
 * @param cityPopulation the population the advisor counted last, as the player sees it
 */
public record CityReadings(
    CensusView census,
    CityAverages averages,
    DemandView demand,
    BudgetView budget,
    IntSupplier cityPopulation) {}
