package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/** When a lesson looks at the city again, and what it says while something is missing. */
class TutorialProgressTest {
  private static final int FRAMES_OF_TWO_MONTHS = 400;
  private static final Lesson POWER = SampleLesson.only(SampleLesson.POWER);

  private final LessonTown town = new LessonTown();
  private final Tutorial tutorial = town.getTutorial();

  @Test
  void completesAStepAboutTheTimeWithTheCensus() {
    town.start(
        SampleLesson.only(new LessonStep("time", null, city -> city.cityTime() > 0, List.of())));

    town.run(FRAMES_OF_TWO_MONTHS);

    assertThat(town.shown().completed()).isTrue();
  }

  @Test
  void completesAStepAboutAQuestionOfThePlayer() {
    town.start(
        SampleLesson.only(
            new LessonStep(
                "ask", null, city -> city.hasDone(PlayerAction.ASKED_ABOUT_ZONE), List.of())));

    tutorial.playerDid(PlayerAction.ASKED_ABOUT_ZONE);

    assertThat(town.shown().completed()).isTrue();
  }

  @Test
  void looksAtTheCityOnceForAnActionThatRepeats() {
    AtomicInteger looks = new AtomicInteger();
    town.start(
        SampleLesson.only(
            new LessonStep("look", null, city -> looks.incrementAndGet() < 0, List.of())));

    tutorial.playerDid(PlayerAction.MOVED_MAP);
    tutorial.playerDid(PlayerAction.MOVED_MAP);

    assertThat(looks).hasValue(2);
  }

  @Test
  void saysWhatIsMissing() {
    town.start(POWER);

    assertThat(town.shown().textKey()).isEqualTo(SampleLesson.NO_PLANT);
  }

  @Test
  void saysTheSecondThingThatIsMissing() {
    town.buildPlant();
    town.start(POWER);

    town.getCity().getBudget().setTotalFunds(0);
    tutorial.cityChanged();

    assertThat(town.shown().textKey()).isEqualTo(SampleLesson.NO_MONEY);
  }

  @Test
  void saysAgainWhatToDoOnceNothingIsMissing() {
    town.start(POWER);

    town.buildPlant();

    assertThat(town.shown().textKey()).isEqualTo("sample.power.text");
  }

  @Test
  void noticesAStrokeThatIsTakenBack() {
    town.start(POWER);
    town.buildPlant();

    town.getTools().undo();

    assertThat(town.shown().recoveryKey()).isEqualTo(SampleLesson.NO_PLANT);
  }

  @Test
  void noticesAStrokeThatIsAppliedAgain() {
    town.start(POWER);
    town.buildPlant();
    town.getTools().undo();

    town.getTools().redo();

    assertThat(town.shown().recoveryKey()).isNull();
  }

  @Test
  void missesNothingInACompletedStep() {
    town.buildPlant();
    town.buildHomes();
    town.buildLine();
    town.start(POWER);

    town.bulldozePlant();

    assertThat(town.shown()).isEqualTo(new ShownStep(POWER, 1, /* completed= */ true, null));
  }
}
