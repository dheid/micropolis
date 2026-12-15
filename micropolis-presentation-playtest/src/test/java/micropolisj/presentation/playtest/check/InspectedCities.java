package micropolisj.presentation.playtest.check;

import micropolisj.gameplay.City;

/** What the checks look at in a city, as the session builds it. */
final class InspectedCities {

  private InspectedCities() {}

  static InspectedCity from(City city) {
    return new InspectedCity(
        city.getSimulation()::time,
        city.getBudget(),
        city.getPopulation(),
        city.getCensus(),
        city.getCityMap(),
        () -> city.getStorage().toBytes());
  }
}
