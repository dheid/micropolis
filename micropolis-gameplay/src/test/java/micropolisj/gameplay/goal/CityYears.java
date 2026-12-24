package micropolisj.gameplay.goal;

/** Years of a city for tests, each with only the numbers that matter to the test. */
final class CityYears {

  private CityYears() {}

  static CityYear people(int population) {
    return new CityYear(population, 0, 0, 0, 0, 0);
  }

  static CityYear zones(int powered, int unpowered) {
    return new CityYear(0, powered, unpowered, 0, 0, 0);
  }

  static CityYear budget(int population, int cashFlow) {
    return new CityYear(population, 0, 0, cashFlow, 0, 0);
  }

  static CityYear treasury(int funds, int debt) {
    return new CityYear(0, 0, 0, 0, funds, debt);
  }
}
