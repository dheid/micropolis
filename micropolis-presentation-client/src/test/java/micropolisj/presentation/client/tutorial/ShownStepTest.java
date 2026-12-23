package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** What the player can do with a step and with the end of a lesson. */
class ShownStepTest {
  private static final Lesson LESSON = SampleLesson.WHOLE;

  @Test
  void skipsAnOpenStep() {
    assertThat(new ShownStep(LESSON, 1, /* completed= */ false, null).forward())
        .isEqualTo(LessonMove.SKIP);
  }

  @Test
  void goesOnAfterACompletedStep() {
    assertThat(new ShownStep(LESSON, 1, /* completed= */ true, null).forward())
        .isEqualTo(LessonMove.NEXT);
  }

  @Test
  void cannotGoBackFromTheFirstStep() {
    assertThat(new ShownStep(LESSON, 1, /* completed= */ false, null).canGoBack()).isFalse();
  }

  @Test
  void canGoBackFromALaterStep() {
    assertThat(new ShownStep(LESSON, 2, /* completed= */ false, null).canGoBack()).isTrue();
  }

  @Test
  void saysThatTheLessonIsFinished() {
    assertThat(new TutorialEnd(LESSON, EndReason.FINISHED).textKey())
        .contains("tutorial.end.finished");
  }

  @Test
  void saysThatAnotherCityIsPlayed() {
    assertThat(new TutorialEnd(LESSON, EndReason.CITY_REPLACED).textKey())
        .contains("tutorial.end.city_replaced");
  }

  @Test
  void saysThatTheCityLeftTheModernRules() {
    assertThat(new TutorialEnd(LESSON, EndReason.MODERN_RULES_LEFT).textKey())
        .contains("tutorial.end.modern_rules_left");
  }

  @Test
  void saysNothingToAPlayerWhoEndedTheLesson() {
    assertThat(new TutorialEnd(LESSON, EndReason.STOPPED).textKey()).isEmpty();
  }
}
