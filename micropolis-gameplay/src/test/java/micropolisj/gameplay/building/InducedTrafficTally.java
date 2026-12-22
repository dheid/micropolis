package micropolisj.gameplay.building;

/**
 * What runs of {@link InducedTrafficTown} measured: the traffic of the trunk road in the first and
 * the fifth year after the time of the parallel road, and the population after the fifth.
 */
record InducedTrafficTally(int firstYearTraffic, int fifthYearTraffic, int population) {

  InducedTrafficTally plus(InducedTrafficTally other) {
    return new InducedTrafficTally(
        firstYearTraffic + other.firstYearTraffic,
        fifthYearTraffic + other.fifthYearTraffic,
        population + other.population);
  }
}
