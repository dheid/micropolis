package micropolisj.presentation.client.tutorial.lesson;

import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.HOMES_COLUMN;
import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.ROAD_ROW;
import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.ROW;
import static micropolisj.presentation.client.tutorial.lesson.LessonPlayer.SHOPS_COLUMN;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** What does not complete a step of the first lesson. */
class GettingStartedStepsTest {
  private final LessonPlayer player = new LessonPlayer();

  private boolean isDone() {
    return player.getTown().shown().completed();
  }

  @Test
  void keepsThePowerStepOpenWhileTheHomesHaveNoPower() {
    player.playUpTo("power");

    player.getTown().use(MicropolisTool.WIRE, 53, ROW, 54);

    assertThat(isDone()).isFalse();
  }

  @Test
  void keepsTheRoadStepOpenForARoadElsewhere() {
    player.playUpTo("road");

    player.getTown().use(MicropolisTool.ROADS, 66, ROAD_ROW, 68);

    assertThat(isDone()).isFalse();
  }

  @Test
  void keepsTheShopStepOpenForShopsApartFromTheHomes() {
    player.playUpTo("shops");

    player.build(MicropolisTool.COMMERCIAL, SHOPS_COLUMN + 2, ROW);

    assertThat(isDone()).isFalse();
  }

  @Test
  void keepsTheShopStepOpenForShopsBesideTheHomesButNotOnTheRoad() {
    player.playUpTo("shops");

    player.build(MicropolisTool.COMMERCIAL, HOMES_COLUMN, ROW - 3);

    assertThat(isDone()).isFalse();
  }

  @Test
  void keepsTheShopStepOpenForIndustry() {
    player.playUpTo("shops");

    player.build(MicropolisTool.INDUSTRIAL, SHOPS_COLUMN, ROW);

    assertThat(isDone()).isFalse();
  }

  @Test
  void keepsTheIndustryStepOpenForMoreShops() {
    player.playUpTo("industry");

    player.build(MicropolisTool.COMMERCIAL, SHOPS_COLUMN + 3, ROW);

    assertThat(isDone()).isFalse();
  }

  @Test
  void keepsTheIndustryStepOpenForIndustryOnARoadOfItsOwn() {
    player.playUpTo("industry");

    player.getTown().use(MicropolisTool.ROADS, 70, ROAD_ROW, 74);
    player.build(MicropolisTool.INDUSTRIAL, 72, ROW);
    player.getTown().use(MicropolisTool.WIRE, 63, ROW, 70);

    assertThat(isDone()).isFalse();
  }

  @Test
  void keepsTheGrowthStepOpenWithoutAHundredPeople() {
    player.playUpTo("grow");

    assertThat(isDone()).isFalse();
  }
}
