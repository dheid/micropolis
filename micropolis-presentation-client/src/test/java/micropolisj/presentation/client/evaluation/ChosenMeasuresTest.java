package micropolisj.presentation.client.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.FakePreferenceStore;
import org.junit.jupiter.api.Test;

class ChosenMeasuresTest {
  private final FakePreferenceStore preferences = new FakePreferenceStore();
  private final ChosenMeasures chosen = new ChosenMeasures(preferences);

  private void chooseThree() {
    chosen.choose(CityMeasure.FUNDS);
    chosen.choose(CityMeasure.CRIME);
    chosen.choose(CityMeasure.TRAFFIC);
  }

  @Test
  void refusesAFourthMeasure() {
    chooseThree();

    assertThat(chosen.choose(CityMeasure.POPULATION)).isFalse();
  }

  @Test
  void keepsTheThreeWhenAFourthIsRefused() {
    chooseThree();

    chosen.choose(CityMeasure.POPULATION);

    assertThat(chosen.get())
        .containsExactly(CityMeasure.FUNDS, CityMeasure.CRIME, CityMeasure.TRAFFIC);
  }

  @Test
  void keepsTheChoiceAcrossGames() {
    chooseThree();
    chosen.remove(CityMeasure.CRIME);

    assertThat(new ChosenMeasures(preferences).get())
        .containsExactly(CityMeasure.FUNDS, CityMeasure.TRAFFIC);
  }

  @Test
  void dropsUnknownNamesDuplicatesAndAFourthMeasureOfTheStore() {
    preferences.store("chosen_measures", "HAPPINESS,CRIME,,CRIME,FUNDS,TRAFFIC,POPULATION");

    assertThat(new ChosenMeasures(preferences).get())
        .containsExactly(CityMeasure.CRIME, CityMeasure.FUNDS, CityMeasure.TRAFFIC);
  }

  @Test
  void hasNoStandingsWithoutAChoice() {
    assertThat(chosen.standings(new YearlyValues())).isEmpty();
  }

  @Test
  void givesTheStandingsInTheOrderChosen() {
    chooseThree();

    assertThat(chosen.standings(new YearlyValues()))
        .extracting(MeasureStanding::measure)
        .containsExactly(CityMeasure.FUNDS, CityMeasure.CRIME, CityMeasure.TRAFFIC);
  }
}
