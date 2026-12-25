package micropolisj.presentation.playtest.answer;

import java.util.Optional;
import micropolisj.gameplay.CensusView;
import micropolisj.gameplay.City;
import micropolisj.gameplay.evaluation.EvaluationView;

/** Presents a city of a test to the reports, with the parts a test may replace. */
final class ReportedCities {

  private ReportedCities() {}

  static ReportedCity reported(City city) {
    return reported(city, city.getCensus());
  }

  static ReportedCity reported(City city, CensusView census) {
    return reported(city, census, city.getEvaluation());
  }

  static ReportedCity reported(City city, CensusView census, EvaluationView evaluation) {
    return new ReportedCity(
        city.getSimulation()::time,
        city.getSettings()::getOptions,
        city.getBudget(),
        city.getBudgetNumbers(),
        city.getBudget()::getLoan,
        city.getPopulation(),
        city.getDemand(),
        city.getCensus().getPowerSupply(),
        evaluation,
        census,
        city.getCityMap(),
        Optional::empty,
        city.getRun()::getState);
  }
}
