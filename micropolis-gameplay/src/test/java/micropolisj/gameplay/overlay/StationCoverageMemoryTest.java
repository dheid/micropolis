package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** When the roads around the stations are searched again. */
class StationCoverageMemoryTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();
  private final CountingSpread searches = new CountingSpread(map);
  private final StationCoverage coverage = new StationCoverage(map, () -> true, searches);

  /** One cycle of the simulation: the stations are counted anew and spread. */
  private int searchesOfCycle(int... strengths) {
    int before = searches.getCount();
    coverage.clearStations();
    for (int i = 0; i < strengths.length; i++) {
      coverage.addStation(16 + 8 * i, 16, strengths[i]);
    }
    coverage.spread();
    return searches.getCount() - before;
  }

  private int searchesAfter(Runnable change, int... strengths) {
    map.setTile(17, 14, TileConstants.ROADS);
    searchesOfCycle(1000);
    change.run();
    return searchesOfCycle(strengths);
  }

  @Test
  void doesNotSearchAgainWhenNothingChanged() {
    assertThat(searchesAfter(() -> {}, 1000)).isZero();
  }

  @Test
  void doesNotSearchAgainForARoadThatOnlyLooksDifferent() {
    assertThat(searchesAfter(() -> map.setTile(17, 14, (char) (TileConstants.ROADS + 16)), 1000))
        .isZero();
  }

  @Test
  void searchesAgainAfterAStationWasAdded() {
    assertThat(searchesAfter(() -> {}, 1000, 1000)).isEqualTo(2);
  }

  @Test
  void searchesAgainAfterAStationChangedItsStrength() {
    assertThat(searchesAfter(() -> {}, 500)).isEqualTo(1);
  }

  @Test
  void forgetsTheCoverageOfARemovedStation() {
    searchesOfCycle(1000);

    searchesOfCycle();

    assertThat(coverage.getCoverage().valueAt(16, 16)).isZero();
  }

  @Test
  void searchesAgainAfterARoadWasBuilt() {
    assertThat(searchesAfter(() -> map.setTile(18, 14, TileConstants.ROADS), 1000)).isEqualTo(1);
  }

  @Test
  void searchesAgainAfterARoadWasBulldozed() {
    assertThat(searchesAfter(() -> map.setTile(17, 14, TileConstants.DIRT), 1000)).isEqualTo(1);
  }

  @Test
  void searchesAgainAfterTheWholeMapChanged() {
    assertThat(searchesAfter(() -> parts.getMapEvents().wholeMapChanged(), 1000)).isEqualTo(1);
  }
}
