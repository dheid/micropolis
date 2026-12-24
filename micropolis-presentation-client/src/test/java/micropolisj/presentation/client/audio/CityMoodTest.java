package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class CityMoodTest {
  private final City city = new City(new Random(5));

  @Test
  void readsTheWeekAndTheTaxRate() {
    CityMood mood = CityMood.reading(city.getEvaluation(), 12, 9);

    assertThat(mood).extracting(CityMood::week, CityMood::taxRate).containsExactly(12, 9);
  }

  @Test
  void aCityBeforeItsFirstSurveyWasNotAsked() {
    assertThat(CityMood.reading(city.getEvaluation(), 0, 7).surveyed()).isFalse();
  }

  @Test
  void aLoadedCityWithInhabitantsHasAnApproval() {
    city.getEvaluation().setCityScore(800);
    city.getEvaluation().showLoadedCity();

    assertThat(CityMood.reading(city.getEvaluation(), 0, 7))
        .extracting(CityMood::surveyed, CityMood::approval)
        .containsExactly(true, 79);
  }
}
