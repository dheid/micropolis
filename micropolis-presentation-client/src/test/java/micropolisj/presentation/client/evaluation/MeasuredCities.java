package micropolisj.presentation.client.evaluation;

import micropolisj.gameplay.City;

/** The measured parts of a city, as the window puts them together. */
final class MeasuredCities {
  private MeasuredCities() {}

  static MeasuredCity partsOf(City city) {
    return new MeasuredCity(
        city.getSimulation().time(),
        city.getEvaluation(),
        city.getEvaluation().getAverages(),
        city.getBudget(),
        city.getCityEvents());
  }
}
