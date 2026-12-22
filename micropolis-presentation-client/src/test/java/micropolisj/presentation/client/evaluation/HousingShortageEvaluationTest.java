package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.evaluation.CityProblem;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.text.HousingWording;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** With the housing complaint following the demand, the evaluation speaks of a shortage. */
class HousingShortageEvaluationTest {
  private final Locale before = Locale.getDefault();
  private final City city = new City(new Random(1));
  private final FakeEvaluation evaluation = new FakeEvaluation();
  private final EvaluationModel model =
      new EvaluationModel(
          evaluation,
          () -> 0,
          new TripShare(new NoTrips(), () -> false),
          HousingWording.forCity(city::getSettings));

  @BeforeEach
  void startModernInEnglish() {
    Locale.setDefault(Locale.ENGLISH);
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.HOUSING_FROM_DEMAND, /* on= */ true);
  }

  @AfterEach
  void restoreTheLocale() {
    Locale.setDefault(before);
  }

  @Test
  void callsTheProblemAShortage() {
    evaluation.rank(CityProblem.HOUSING, 30);

    assertThat(model.getProblems())
        .extracting(ProblemRow::name)
        .containsExactly("Housing Shortage");
  }

  @Test
  void callsTheProblemCostsOnceTheRuleIsOff() {
    evaluation.rank(CityProblem.HOUSING, 30);
    city.getSettings().switchRule(CityRule.HOUSING_FROM_DEMAND, /* on= */ false);

    assertThat(model.getProblems()).extracting(ProblemRow::name).containsExactly("Housing Costs");
  }

  @Test
  void saysWhatHelpsWhileHousingIsTheTopProblem() {
    evaluation.rank(CityProblem.HOUSING, 30);

    assertThat(model.getHint())
        .contains("Many people want to live here. Zone more residential land.");
  }

  @Test
  void hasNoHintWhileAnotherProblemIsTheTopOne() {
    evaluation.rank(CityProblem.CRIME, 30);
    evaluation.rank(CityProblem.HOUSING, 20);

    assertThat(model.getHint()).isEmpty();
  }

  @Test
  void hasNoHintWhileNobodyVotedForAProblem() {
    evaluation.rank(CityProblem.HOUSING, 0);

    assertThat(model.getHint()).isEmpty();
  }

  @Test
  void hasNoHintInTheClassicMode() {
    evaluation.rank(CityProblem.HOUSING, 30);
    city.getSettings().setMode(GameMode.CLASSIC);

    assertThat(model.getHint()).isEmpty();
  }
}
