package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.presentation.client.tutorial.LessonStep;
import micropolisj.presentation.client.tutorial.LessonTown;
import micropolisj.presentation.client.tutorial.SampleLesson;
import org.junit.jupiter.api.Test;

class SafetyConditionsTest {
  private final LessonTown town = new LessonTown();

  @Test
  void doesNotCreditThePoliceWithLowCrimeTheyDidNotBring() {
    town.buildHomes();

    town.start(
        SampleLesson.only(
            new LessonStep("police", null, SafetyConditions.policeStoppedTheCrime(), List.of())));

    assertThat(town.shown().completed()).isFalse();
  }
}
