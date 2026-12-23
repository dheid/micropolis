package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The way of the player through the steps of a lesson. */
class TutorialMoveTest {
  private static final Lesson PLANT_AND_HOMES =
      SampleLesson.only(SampleLesson.PLANT, SampleLesson.HOMES);

  private final LessonTown town = new LessonTown();
  private final Tutorial tutorial = town.getTutorial();

  @Test
  void beginsWithTheFirstStep() {
    town.start(PLANT_AND_HOMES);

    assertThat(town.shown())
        .isEqualTo(new ShownStep(PLANT_AND_HOMES, 1, /* completed= */ false, null));
  }

  @Test
  void showsACompletedStepUntilThePlayerMovesOn() {
    town.start(PLANT_AND_HOMES);

    town.buildPlant();

    assertThat(town.shown())
        .isEqualTo(new ShownStep(PLANT_AND_HOMES, 1, /* completed= */ true, null));
  }

  @Test
  void completesAStepAtOnceWhoseConditionHoldsAlready() {
    town.buildHomes();
    town.start(PLANT_AND_HOMES);

    tutorial.move(LessonMove.SKIP);

    assertThat(town.shown())
        .isEqualTo(new ShownStep(PLANT_AND_HOMES, 2, /* completed= */ true, null));
  }

  @Test
  void staysAtAnOpenStepOnNext() {
    town.start(PLANT_AND_HOMES);

    tutorial.move(LessonMove.NEXT);

    assertThat(town.shown().number()).isEqualTo(1);
  }

  @Test
  void leavesASkippedStepOpen() {
    town.start(PLANT_AND_HOMES);

    tutorial.move(LessonMove.SKIP);
    tutorial.move(LessonMove.BACK);

    assertThat(town.shown())
        .isEqualTo(new ShownStep(PLANT_AND_HOMES, 1, /* completed= */ false, null));
  }

  @Test
  void remembersACompletedStepAfterItsBuildingIsGone() {
    town.start(PLANT_AND_HOMES);
    town.buildPlant();
    tutorial.move(LessonMove.NEXT);

    town.bulldozePlant();
    tutorial.move(LessonMove.BACK);

    assertThat(town.shown())
        .isEqualTo(new ShownStep(PLANT_AND_HOMES, 1, /* completed= */ true, null));
  }

  @Test
  void staysAtTheFirstStepOnBack() {
    town.start(PLANT_AND_HOMES);

    tutorial.move(LessonMove.BACK);

    assertThat(town.shown().number()).isEqualTo(1);
  }

  @Test
  void forgetsTheCompletedStepsOnRestart() {
    town.start(PLANT_AND_HOMES);
    town.buildPlant();
    tutorial.move(LessonMove.NEXT);
    town.bulldozePlant();

    tutorial.move(LessonMove.RESTART);

    assertThat(town.shown())
        .isEqualTo(new ShownStep(PLANT_AND_HOMES, 1, /* completed= */ false, null));
  }

  @Test
  void forgetsWhatThePlayerDidOnRestart() {
    town.start(SampleLesson.WHOLE);
    tutorial.playerDid(PlayerAction.MOVED_MAP);

    tutorial.move(LessonMove.RESTART);

    assertThat(town.shown().completed()).isFalse();
  }

  @Test
  void finishesWhenTheLastStepIsSkipped() {
    town.start(SampleLesson.only(SampleLesson.PLANT));

    tutorial.move(LessonMove.SKIP);

    assertThat(tutorial.getEnd().orElseThrow().reason()).isEqualTo(EndReason.FINISHED);
  }
}
