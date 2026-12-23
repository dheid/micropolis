package micropolisj.presentation.client.tutorial.lesson;

import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.HOMES_COLUMN;
import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.INDUSTRY_COLUMN;
import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.ROAD_ROW;
import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.ROW;
import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.SHOPS_COLUMN;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.tutorial.LessonMove;
import org.junit.jupiter.api.Test;

/** What the first lesson says when industry, work or power is missing. */
class GettingStartedSupplyRecoveryTest {
  private static final String RECOVERY = "tutorial.getting_started.recovery.";

  private final LessonPlayer player = new LessonPlayer();

  private String shownText() {
    return player.getTown().shown().textKey();
  }

  @Test
  void asksToConnectIndustryWithoutPower() {
    player.playUpTo("industry");

    player.build(MicropolisTool.INDUSTRIAL, INDUSTRY_COLUMN, ROW);

    assertThat(shownText()).isEqualTo(RECOVERY + "industry_no_power");
  }

  @Test
  void asksForARoadToIndustry() {
    player.playUpTo("industry");

    player.build(MicropolisTool.INDUSTRIAL, SHOPS_COLUMN, ROW - 3);

    assertThat(shownText()).isEqualTo(RECOVERY + "industry_no_road");
  }

  @Test
  void asksForWorkWhenShopsAndIndustryAreGone() {
    player.playUpTo("grow");

    player.build(MicropolisTool.BULLDOZER, SHOPS_COLUMN, ROW);
    player.build(MicropolisTool.BULLDOZER, INDUSTRY_COLUMN, ROW);

    assertThat(shownText()).isEqualTo(RECOVERY + "no_jobs");
  }

  @Test
  void asksForASecondPlantWhenASmallOneDoesNotReachTheShops() {
    player.playUpTo("plant");
    // a wind turbine supplies 30 tiles: the homes and a long line, not the shops as well
    player.build(MicropolisTool.WIND, 34, ROW);
    player.getTown().getTutorial().move(LessonMove.NEXT);
    player.play("homes");
    player.getTown().getTutorial().move(LessonMove.NEXT);
    player.getTown().use(MicropolisTool.WIRE, 35, ROW, 56);
    player.getTown().getTutorial().move(LessonMove.NEXT);
    player.getTown().use(MicropolisTool.ROADS, 56, ROAD_ROW, 68);
    player.getTown().getTutorial().move(LessonMove.NEXT);

    player.build(MicropolisTool.COMMERCIAL, HOMES_COLUMN + 3, ROW);

    assertThat(shownText()).isEqualTo(RECOVERY + "shops_no_power");
  }
}
