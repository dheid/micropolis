package micropolisj.gameplay.tool;

import static micropolisj.gameplay.statistics.ChronicleEvent.TOWN;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** When the landmark tool places nothing, and what it tells the player then (#265). */
class LandmarkRefusalTest {

  private static final int X = 10;
  private static final int Y = 10;

  private final EarnedLandmarks town = new EarnedLandmarks(TOWN);

  @Test
  void saysThatAVillageHasNoLandmark() {
    assertThat(new EarnedLandmarks().preview(X, Y).getProblem())
        .contains(PlacementProblem.NO_LANDMARK_LEFT);
  }

  @Test
  void isRefusedWithTheRuleOff() {
    town.getCity().getSettings().switchRule(CityRule.LANDMARK_REWARDS, /* on= */ false);

    assertThat(town.preview(X, Y).getProblem()).contains(PlacementProblem.RULE_OFF);
  }

  @Test
  void placesNothingInTheClassicMode() {
    town.getCity().getSettings().setMode(GameMode.CLASSIC);
    town.place(X, Y);

    assertThat(town.tileAt(X, Y)).isEqualTo(TileConstants.DIRT);
  }

  @Test
  void doesNotReplaceARoad() {
    town.getCity().getCityMap().setTile(X, Y, TileConstants.ROADS);

    assertThat(town.preview(X, Y).getProblem()).contains(PlacementProblem.OBSTACLE);
  }

  @Test
  void clearsRubbleForThePriceOfTheBulldozer() {
    town.getCity().getCityMap().setTile(X, Y, TileConstants.RUBBLE);

    assertThat(town.preview(X, Y).getCost()).isEqualTo(1);
  }
}
