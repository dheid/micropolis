package micropolisj.presentation.client.score.keeping;

import java.util.Optional;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.run.CityRun;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.gameplay.view.CityEventSource;

/**
 * The parts of a city that its results are read from.
 *
 * @param events tells when to look
 * @param run the run of the city, empty for a city without one
 * @param week the city time
 * @param points the points of the last evaluation
 * @param scenario the scenario being played, empty for an ordinary city
 * @param cityName the name of the city
 */
public record WatchedRun(
    CityEventSource events,
    Supplier<Optional<RunState>> run,
    IntSupplier week,
    LongSupplier points,
    Supplier<Optional<Scenario>> scenario,
    Supplier<String> cityName) {

  /** The parts of a city. */
  public static WatchedRun ofParts(
      CityEventSource events,
      CityRun run,
      CityEval evaluation,
      SimulationTime time,
      Supplier<String> cityName) {
    return new WatchedRun(
        events,
        run::getState,
        time::getCityTime,
        () -> new RunYear(evaluation.getCityPop(), evaluation.getCityScore()).points(),
        evaluation.getScenario()::getScenario,
        cityName);
  }
}
