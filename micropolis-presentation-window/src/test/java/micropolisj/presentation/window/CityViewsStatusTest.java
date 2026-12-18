package micropolisj.presentation.window;

import static micropolisj.presentation.window.CityViewsFixture.viewsOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.evaluation.EvaluationModel;
import micropolisj.presentation.client.text.GameFormats;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.Test;

/** The status bar shows a city as soon as it is shown, before the simulation steps. */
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
  void showsTheCategoryOfACityBeforeTheSimulationSteps() {
    CityViews views = viewsOf(city);

    assertThat(views.status().getCityClass())
        .isEqualTo(new EvaluationModel(city.getEvaluation(), () -> 0).getCityClassText());
  }
}
