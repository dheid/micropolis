package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StationCoverageTest {

  private final StationCoverage coverage = new StationCoverage(40, 40);

  @Test
  void spreadsTheEffectOfAStationToItsNeighbors() {
    coverage.addStation(16, 16, 1000);

    coverage.spread();

    assertThat(coverage.getCoverage().valueAt(24, 16)).isPositive();
  }

  @Test
  void keepsTheCoverageWhileTheStationsAreCountedAgain() {
    coverage.addStation(16, 16, 1000);
    coverage.spread();

    coverage.clearStations();

    assertThat(coverage.getCoverage().valueAt(16, 16)).isPositive();
  }

  @Test
  void losesTheCoverageWithoutStations() {
    coverage.addStation(16, 16, 1000);
    coverage.spread();
    coverage.clearStations();

    coverage.spread();

    assertThat(coverage.getCoverage().valueAt(16, 16)).isZero();
  }
}
