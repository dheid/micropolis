package micropolisj.gameplay.evaluation;

import java.util.function.IntSupplier;
import java.util.function.Predicate;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.DemandView;
import micropolisj.gameplay.economy.BudgetView;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.view.CityAverages;

/**
 * The parts of a city the evaluation reads its numbers from.
 *
 * @param census the counts of the last map scan
 * @param averages crime, pollution, land value and traffic over the whole map and at the homes
 * @param demand the demand for zones and the population it was computed for
 * @param budget the taxes and how well the services are funded
 * @param cityPopulation the population the advisor counted last, as the player sees it
 * @param gameLevel the difficulty of the game, from 0 (easy) on
 * @param rules whether a rule of the modern mode is on
 */
public record CityReadings(
    CensusView census,
    CityAverages averages,
    DemandView demand,
    BudgetView budget,
    IntSupplier cityPopulation,
    IntSupplier gameLevel,
    Predicate<CityRule> rules) {}
