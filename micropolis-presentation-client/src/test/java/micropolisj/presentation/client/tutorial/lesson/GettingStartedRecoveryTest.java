package micropolisj.presentation.client.tutorial.lesson;

import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.HOMES_COLUMN;
import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.PLANT_COLUMN;
import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.ROAD_ROW;
import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.ROW;
import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.SHOPS_COLUMN;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** What an open step of the first lesson says when something it needs is missing. */
class GettingStartedRecoveryTest {
  private static final String RECOVERY = "tutorial.getting_started.recovery.";

  private final LessonPlayer player = new LessonPlayer();

  private void bulldoze(int x, int y) {
    player.build(MicropolisTool.BULLDOZER, x, y);
  }

  private String shownText() {
    return player.getTown().shown().textKey();
  }

  @Test
  void asksForABulldozedPowerPlantAgain() {
    player.playUpTo("road");

    bulldoze(PLANT_COLUMN, ROW - 1);

    assertThat(shownText()).isEqualTo(RECOVERY + "no_plant");
  }

  @Test
  void asksToMendACutPowerLine() {
    player.playUpTo("road");

    bulldoze(54, ROW);

    assertThat(shownText()).isEqualTo(RECOVERY + "no_power");
  }

  @Test
  void asksForARemovedRoadAgain() {
    player.playUpTo("industry");

    for (int x = HOMES_COLUMN - 1; x <= HOMES_COLUMN + 1; x++) {
      bulldoze(x, ROAD_ROW);
    }

    assertThat(shownText()).isEqualTo(RECOVERY + "no_road");
  }

  @Test
  void saysWhatToDoWithoutMoney() {
    player.playUpTo("road");

    player.getTown().getCity().getBudget().setTotalFunds(0);
    player.getTown().getTutorial().cityChanged();

    assertThat(shownText()).isEqualTo(RECOVERY + "no_money");
  }

  @Test
  void asksForBulldozedHomesAgain() {
    player.playUpTo("power");

    bulldoze(HOMES_COLUMN, ROW);

    assertThat(shownText()).isEqualTo(RECOVERY + "no_homes");
  }

  @Test
  void asksToMoveShopsThatStandApart() {
    player.playUpTo("shops");

    player.build(MicropolisTool.COMMERCIAL, SHOPS_COLUMN + 2, ROW);

    assertThat(shownText()).isEqualTo(RECOVERY + "shops_apart");
  }

  @Test
  void asksForARoadToShopsThatTouchTheHomes() {
    player.playUpTo("shops");

    player.build(MicropolisTool.COMMERCIAL, HOMES_COLUMN, ROW - 3);

    assertThat(shownText()).isEqualTo(RECOVERY + "shops_no_road");
  }
}
