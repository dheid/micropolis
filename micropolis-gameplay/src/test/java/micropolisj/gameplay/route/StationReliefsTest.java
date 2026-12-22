package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.TRAIN_STATION;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** What a station makes cheaper or opens, so that the distance fields are built anew (#400). */
class StationReliefsTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final TripReliefs reliefs =
      new TripReliefs(parts.getMap(), parts.getScans(), parts.getSettings());

  StationReliefsTest() {
    parts.getSettings().setMode(GameMode.MODERN);
  }

  private boolean isReliefOf(Runnable change) {
    long before = reliefs.getAsLong();
    change.run();
    return reliefs.getAsLong() != before;
  }

  @Test
  void aNewStationIsARelief() {
    assertThat(isReliefOf(() -> parts.getMap().setTile(30, 30, TRAIN_STATION))).isTrue();
  }

  @Test
  void aStationThatGetsPowerIsARelief() {
    parts.getMap().setTile(30, 30, TRAIN_STATION);

    assertThat(isReliefOf(() -> parts.getMap().setTilePower(30, 30, /* power= */ true))).isTrue();
  }

  @Test
  void aStationThatKeepsItsPowerIsNoRelief() {
    parts.getMap().setTile(30, 30, TRAIN_STATION);
    parts.getMap().setTilePower(30, 30, /* power= */ true);

    assertThat(isReliefOf(() -> parts.getMap().setTilePower(30, 30, /* power= */ true))).isFalse();
  }

  @Test
  void switchingTheStationRuleIsARelief() {
    assertThat(
            isReliefOf(
                () -> parts.getSettings().switchRule(CityRule.TRAIN_STATIONS, /* on= */ false)))
        .isTrue();
  }

  @Test
  void lettingPeopleWalkToStationsIsARelief() {
    parts.getSettings().switchRule(CityRule.WALK_TO_STATIONS, /* on= */ false);

    assertThat(
            isReliefOf(
                () -> parts.getSettings().switchRule(CityRule.WALK_TO_STATIONS, /* on= */ true)))
        .isTrue();
  }

  @Test
  void switchingTheCongestionCostsIsARelief() {
    assertThat(
            isReliefOf(
                () -> parts.getSettings().switchRule(CityRule.CONGESTION_COSTS, /* on= */ false)))
        .isTrue();
  }
}
