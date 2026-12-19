package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.evaluation.EvaluationModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StatusBarRankTest {
  private final City city = new City(new Random(1));
  private final StatusBarModel model = new StatusBarModel();

  @BeforeEach
  void useEnglish() {
    Locale.setDefault(Locale.ENGLISH);
  }

  @Test
  void showsTheCategoryOfTheCity() {
    model.showRank(new EvaluationModel(city.getEvaluation(), () -> 0));

    assertThat(model.getCityClass()).isEqualTo("Village");
  }

  @Test
  void tellsSubscribersOnceForTheSameRank() {
    AtomicInteger calls = new AtomicInteger();
    model.subscribe(calls::incrementAndGet);
    EvaluationModel evaluation = new EvaluationModel(city.getEvaluation(), () -> 1);

    model.showRank(evaluation);
    model.showRank(evaluation);

    assertThat(calls).hasValue(1);
  }

  @Test
  void showsTheGameLevel() {
    model.showRank(new EvaluationModel(city.getEvaluation(), () -> 2));

    assertThat(model.getGameLevel()).isEqualTo("Hard");
  }
}
