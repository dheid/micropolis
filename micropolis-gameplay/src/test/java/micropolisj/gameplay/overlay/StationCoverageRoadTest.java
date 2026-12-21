package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

/** A road from the station at 16,16 ends at a river without a bridge. */
class StationCoverageRoadTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();
  private final StationCoverage coverage = new StationCoverage(map, parts.getSettings());

  private void buildRiverRoad() {
    for (int x = 17; x <= 40; x++) {
      map.setTile(x, 14, x >= 20 && x <= 22 ? TileConstants.RIVER : TileConstants.ROADS);
    }
  }

  private int acrossTheRiver() {
    coverage.addStation(16, 16, 1000);
    coverage.spread();
    return coverage.getCoverage().valueAt(32, 16);
  }

  @Test
  void stopsAtARiverInTheModernMode() {
    parts.getSettings().setMode(GameMode.MODERN);
    buildRiverRoad();

    assertThat(acrossTheRiver()).isZero();
  }

  @Test
  void crossesTheRiverInTheClassicMode() {
    buildRiverRoad();

    assertThat(acrossTheRiver()).isPositive();
  }

  @Test
  void crossesTheRiverWithTheRuleSwitchedOff() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.ROAD_BOUND_COVERAGE, /* on= */ false);
    buildRiverRoad();

    assertThat(acrossTheRiver()).isPositive();
  }

  @Test
  void forgetsTheStationsOfTheLastScan() {
    parts.getSettings().setMode(GameMode.MODERN);
    coverage.addStation(16, 16, 1000);
    coverage.clearStations();

    coverage.spread();

    assertThat(coverage.getCoverage().valueAt(16, 16)).isZero();
  }

  @Test
  void keepsManyStations() {
    parts.getSettings().setMode(GameMode.MODERN);
    for (int i = 0; i < 100; i++) {
      coverage.addStation(i, 50, 1000);
    }

    coverage.spread();

    assertThat(coverage.getCoverage().valueAt(99, 50)).isEqualTo(1000);
  }

  @Test
  void restoresTheStationsOfACheckpoint() {
    parts.getSettings().setMode(GameMode.MODERN);
    coverage.addStation(16, 16, 1000);
    StateCursor written = StateCursor.writing();
    coverage.sync(written);
    coverage.clearStations();

    coverage.sync(StateCursor.reading(written.written(), StateLayout.CURRENT));
    coverage.spread();

    assertThat(coverage.getCoverage().valueAt(16, 16)).isEqualTo(1000);
  }
}
