package micropolisj.presentation.client.tutorial;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import org.junit.jupiter.api.Test;

class LessonTest {

  @Test
  void refusesALessonWithoutSteps() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Lesson("empty", List.of()));
  }

  @Test
  void countsItsSteps() {
    assertThat(new ShownStep(SampleLesson.WHOLE, 3, /* completed= */ false, null).total())
        .isEqualTo(6);
  }

  @Test
  void namesTheKeyOfItsTitle() {
    assertThat(SampleLesson.WHOLE.titleKey()).isEqualTo("sample.title");
  }

  @Test
  void namesTheKeyOfTheTitleOfAStep() {
    assertThat(SampleLesson.PLANT.titleKey()).isEqualTo("sample.plant.title");
  }
}
