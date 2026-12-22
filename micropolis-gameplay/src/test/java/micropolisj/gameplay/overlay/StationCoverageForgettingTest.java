package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicBoolean;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

/** What makes the coverage forget the last search of the roads. */
class StationCoverageForgettingTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();
  private final CountingSpread searches = new CountingSpread(map);
  private final AtomicBoolean alongRoads = new AtomicBoolean(true);
  private final StationCoverage coverage = new StationCoverage(map, alongRoads::get, searches);

  private void spreadOneStation() {
    coverage.addStation(16, 16, 1000);
    coverage.spread();
  }

  @Test
  void searchesAgainAfterTheRuleWasOff() {
    spreadOneStation();
    alongRoads.set(false);
    coverage.spread();
    alongRoads.set(true);

    coverage.spread();

    assertThat(searches.getCount()).isEqualTo(2);
  }

  @Test
  void searchesAgainAfterACheckpointWasRestored() {
    spreadOneStation();
    StateCursor written = StateCursor.writing();
    coverage.sync(written);
    coverage.sync(StateCursor.reading(written.written(), StateLayout.CURRENT));

    coverage.spread();

    assertThat(searches.getCount()).isEqualTo(2);
  }

  @Test
  void doesNotSearchAgainAfterACheckpointWasWritten() {
    spreadOneStation();
    coverage.sync(StateCursor.writing());

    coverage.spread();

    assertThat(searches.getCount()).isEqualTo(1);
  }

  @Test
  void searchesAgainAfterItWasCleared() {
    spreadOneStation();
    coverage.clear();

    spreadOneStation();

    assertThat(searches.getCount()).isEqualTo(2);
  }
}
