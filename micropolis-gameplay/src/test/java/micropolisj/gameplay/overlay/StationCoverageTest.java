package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class StationCoverageTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final StationCoverage coverage = new StationCoverage(parts.getMap(), parts.getSettings());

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
