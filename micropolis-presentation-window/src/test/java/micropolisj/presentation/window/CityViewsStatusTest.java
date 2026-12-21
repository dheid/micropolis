package micropolisj.presentation.window;

import static micropolisj.presentation.window.CityViewsFixture.viewsOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.evaluation.EvaluationModel;
import micropolisj.presentation.client.maplook.effect.CityMood;
import micropolisj.presentation.client.text.GameFormats;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

/** The status bar and the messages show a city as soon as it is shown. */
@NullMarked
class CityViewsStatusTest {
  private final City city = new City(new Random(1));

  @Test
  void showsTheDateOfACityBeforeTheSimulationSteps() {
    CityViews views = viewsOf(city);

    assertThat(views.status().getDate())
        .isEqualTo(GameFormats.date(city.getSimulation().time().getCityTime()));
  }

  @Test
  void datesTheMessagesWithTheDateOfTheShownCity() {
    CityViews views = viewsOf(city);

    views.messages().append("A");

    assertThat(views.messages().lines().get(0).date())
        .isEqualTo(GameFormats.date(city.getSimulation().time().getCityTime()));
  }

  @Test
  void showsTheScoreOfTheEvaluationAsTheMoodOfTheMap() {
    CityViews views = viewsOf(city);
    city.getEvaluation().setCityScore(1000);

    views.showCensus(city);

    assertThat(views.map().getMoodTarget()).isEqualTo(CityMood.forScore(1000));
  }

  @Test
  void showsTheCategoryOfACityBeforeTheSimulationSteps() {
    CityViews views = viewsOf(city);

    assertThat(views.status().getCityClass())
        .isEqualTo(new EvaluationModel(city.getEvaluation(), () -> 0).getCityClassText());
  }
}
