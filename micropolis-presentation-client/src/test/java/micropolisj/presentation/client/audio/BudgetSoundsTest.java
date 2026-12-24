package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.gameplay.economy.CityBudget;
import org.junit.jupiter.api.Test;

class BudgetSoundsTest {
  private static final String SURPLUS = "modern/budget-surplus";
  private final BudgetSoundsFixture fixture = new BudgetSoundsFixture();

  @Test
  void aYearWithASurplusIsHeard() {
    fixture.play(500, 300);

    assertThat(fixture.played()).containsExactly(SURPLUS);
  }

  @Test
  void aYearWithADeficitSoundsDifferent() {
    fixture.play(300, 500);

    assertThat(fixture.played()).containsExactly("modern/budget-deficit");
  }

  @Test
  void equalIncomeAndSpendingIsASurplus() {
    fixture.play(400, 400);

    assertThat(fixture.played()).containsExactly(SURPLUS);
  }

  @Test
  void isNewsFromTheMiddle() {
    fixture.play(500, 300);

    assertThat(fixture.getCues())
        .singleElement()
        .matches(cue ->
            cue.family() == SoundFamily.NEWS && cue.placement().equals(SoundPlacement.CENTRED));
  }

  @Test
  void stepsWithinAYearAreSilent() {
    fixture.close(500, 300);

    fixture.getSounds().stepping();
    fixture.getSounds().stepped();

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void theBooksOfAnotherCityAreNoNewYear() {
    fixture.getSounds().stepping();
    fixture.getSounds().stepped();
    fixture.getBudget().set(new CityBudget());
    fixture.close(500, 300);

    fixture.getSounds().stepping();
    fixture.getSounds().stepped();

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void theClassicModeHearsNothingNewFromTheRealFiles() {
    BudgetSoundsFixture real = new BudgetSoundsFixture(SoundSet::files);
    real.getSet().set(SoundSet.classic());

    real.play(500, 300);

    assertThat(real.played()).isEmpty();
  }
}
