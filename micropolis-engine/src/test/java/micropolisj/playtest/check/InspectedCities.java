package micropolisj.playtest.check;

import micropolisj.engine.CityStorage;
import micropolisj.engine.Micropolis;

/** What the checks look at in a city, as the session builds it. */
final class InspectedCities {

  private InspectedCities() {}

  static InspectedCity from(Micropolis city) {
    return new InspectedCity(
        city.getSimulation()::time,
        city.getBudget(),
        city::getCityPopulation,
        city.getCensus(),
        city.getCityMap(),
        () -> CityStorage.toBytes(city));
  }
}
