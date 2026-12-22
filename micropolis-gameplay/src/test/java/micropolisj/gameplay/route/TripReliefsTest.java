package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.api.Test;

class TripReliefsTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final TripReliefs reliefs =
      new TripReliefs(parts.getMap(), parts.getScans(), parts.getSettings());

  private boolean isReliefOf(Runnable change) {
    long before = reliefs.getAsLong();
    change.run();
    return reliefs.getAsLong() != before;
  }

  @Test
  void theDecayOfTrafficAndVisitsIsARelief() {
    assertThat(isReliefOf(() -> parts.getScans().decayTraffic())).isTrue();
  }

  @Test
  void aNewRoadIsARelief() {
    assertThat(isReliefOf(() -> parts.getMap().setTile(3, 3, ROADS))).isTrue();
  }

  @Test
  void aNewDestinationIsARelief() {
    assertThat(isReliefOf(() -> parts.getMap().setTile(3, 3, COMBASE))).isTrue();
  }

  @Test
  void anotherLookOfARoadIsNone() {
    parts.getMap().setTile(3, 3, ROADS);

    assertThat(isReliefOf(() -> parts.getMap().setTile(3, 3, (char) (ROADS + 16)))).isFalse();
  }

  @Test
  void aChangeOfTheWholeMapIsARelief() {
    assertThat(isReliefOf(() -> parts.getMapEvents().wholeMapChanged())).isTrue();
  }

  @Test
  void switchingTheCapacityOfRailsIsARelief() {
    parts.getSettings().setMode(GameMode.MODERN);
    boolean wasOn = parts.getSettings().has(CityRule.RAIL_CAPACITY);

    assertThat(isReliefOf(() -> parts.getSettings().switchRule(CityRule.RAIL_CAPACITY, !wasOn)))
        .isTrue();
  }

  @Test
  void switchingTheWideRoadsIsARelief() {
    parts.getSettings().setMode(GameMode.MODERN);
    boolean wasOn = parts.getSettings().has(CityRule.WIDE_ROADS);

    assertThat(isReliefOf(() -> parts.getSettings().switchRule(CityRule.WIDE_ROADS, !wasOn)))
        .isTrue();
  }

  @Test
  void restoringTheOverlaysIsARelief() {
    StateCursor written = StateCursor.writing();
    parts.getScans().sync(written);

    assertThat(
            isReliefOf(() ->
                parts.getScans().sync(StateCursor.reading(written.written(), StateLayout.CURRENT))))
        .isTrue();
  }

  @Test
  void capturingTheOverlaysIsNone() {
    assertThat(isReliefOf(() -> parts.getScans().sync(StateCursor.writing()))).isFalse();
  }
}
