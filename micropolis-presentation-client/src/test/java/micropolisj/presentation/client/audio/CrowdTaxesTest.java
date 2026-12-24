package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.audio.SoundPlacement;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrowdTaxesTest {
  private final CrowdFixture fixture = new CrowdFixture();

  @ParameterizedTest
  @CsvSource({"6, cheer", "0, cheer", "8, grumble", "9, grumble", "10, boo", "20, boo"})
  void answersAChangedTaxRate(int rate, String reaction) {
    fixture.tax(7, rate);

    assertThat(fixture.played()).containsExactly("crowd-" + reaction + "-small");
  }

  @Test
  void isSilentIfTheRateIsTheSameAsBefore() {
    fixture.tax(7, 7);

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void waitsForTheWindowToClose() {
    fixture.choose(7);

    fixture.getCrowd().budgetOpened();
    fixture.choose(12);
    fixture.getCrowd().stepped();

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void isNewsFromTheMiddle() {
    fixture.tax(7, 5);

    assertThat(fixture.getCues())
        .singleElement()
        .matches(cue ->
            cue.family() == SoundFamily.NEWS && cue.placement().equals(SoundPlacement.CENTRED));
  }

  @Test
  void theClassicModeHearsNothingFromTheRealFiles() {
    CrowdFixture real = new CrowdFixture(SoundSet::files);
    real.getSet().set(SoundSet.classic());

    real.tax(7, 5);

    assertThat(real.played()).isEmpty();
  }
}
