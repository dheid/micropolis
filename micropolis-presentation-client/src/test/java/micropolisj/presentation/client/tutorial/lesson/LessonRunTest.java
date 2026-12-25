package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class LessonRunTest {
  @Test
  void theCityOfALessonHasNoRun() {
    City city = new City(new Random(1));

    LessonCatalog.ALL.getFirst().mapIn(() -> city);

    assertThat(city.getRun().getState()).isEmpty();
  }
}
