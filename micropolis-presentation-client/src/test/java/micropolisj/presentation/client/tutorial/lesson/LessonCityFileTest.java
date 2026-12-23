package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LessonCityFileTest {

  @ParameterizedTest
  @ValueSource(strings = {"money", "safety", "smog"})
  void listsItsProblemsWithoutBeingSimulated(String name) {
    City city = new City(new Random(1));

    new LessonCityFile(name).load(city);

    assertThat(CityNumbers.problems(city)).isNotEmpty();
  }
}
