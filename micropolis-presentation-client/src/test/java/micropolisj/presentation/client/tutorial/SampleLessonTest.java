package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** A whole lesson, played with tools in a modern city without a window. */
class SampleLessonTest {
  private static final int FRAMES_OF_SOME_YEARS = 20_000;

  private final LessonTown town = new LessonTown();

  /** Plays the lesson up to the growth of the homes, in a game that never runs. */
  private static void build(LessonTown town) {
    town.getTutorial().playerDid(PlayerAction.MOVED_MAP);
    town.getTutorial().move(LessonMove.NEXT);
    town.buildPlant();
    town.getTutorial().move(LessonMove.NEXT);
    town.buildHomes();
    town.getTutorial().move(LessonMove.NEXT);
    town.buildLine();
    town.getTutorial().move(LessonMove.NEXT);
    town.buildRoad();
    town.getTutorial().move(LessonMove.NEXT);
  }

  @Test
  void completesTheStepsAboutBuildingsPowerAndRoadsWhileTheGameIsPaused() {
    town.start(SampleLesson.WHOLE);

    build(town);

    assertThat(town.getTutorial().getStep())
        .contains(new ShownStep(SampleLesson.WHOLE, 6, /* completed= */ false, null));
  }

  @Test
  void finishesOnceTheHomesHaveGrown() {
    town.start(SampleLesson.WHOLE);
    build(town);
    town.run(FRAMES_OF_SOME_YEARS);

    town.getTutorial().move(LessonMove.NEXT);

    assertThat(town.getTutorial().getEnd())
        .contains(new TutorialEnd(SampleLesson.WHOLE, EndReason.FINISHED));
  }

  @Test
  void leavesTheCityAsItIsWithoutATutorial() {
    LessonTown untaught = new LessonTown();
    town.start(SampleLesson.WHOLE);

    playSomeYears(town);
    playSomeYears(untaught);

    assertThat(town.getCity().getStorage().toBytes())
        .isEqualTo(untaught.getCity().getStorage().toBytes());
  }

  @Test
  void drawsNoRandomNumber() {
    LessonTown untaught = new LessonTown();
    town.start(SampleLesson.WHOLE);

    playSomeYears(town);
    playSomeYears(untaught);

    assertThat(town.getCity().getRandom().nextLong())
        .isEqualTo(untaught.getCity().getRandom().nextLong());
  }

  private static void playSomeYears(LessonTown town) {
    build(town);
    town.run(FRAMES_OF_SOME_YEARS);
  }
}
