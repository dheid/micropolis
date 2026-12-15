package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Funds and dates as the player reads them. */
class GameFormatsTest {
  private static final int WEEKS_PER_YEAR = 48;
  private static final int WEEKS_PER_MONTH = 4;

  private Locale system;

  @BeforeEach
  void speakEnglish() {
    system = Locale.getDefault();
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreLanguage() {
    Locale.setDefault(system);
  }

  @Test
  void showsFundsInDollars() {
    assertThat(GameFormats.funds(1234)).isEqualTo("$1,234");
  }

  @Test
  void showsAGainOfFundsPerYearWithAPlusSign() {
    assertThat(GameFormats.fundsPerYear(1200)).isEqualTo("+$1,200/Year");
  }

  @Test
  void showsALossOfFundsPerYearWithAMinusSign() {
    assertThat(GameFormats.fundsPerYear(-300)).isEqualTo("-$300/Year");
  }

  @Test
  void showsUnchangedFundsWithoutSign() {
    assertThat(GameFormats.fundsPerYear(0)).isEqualTo("$0/Year");
  }

  @Test
  void showsAGrowthPerYearWithAPlusSign() {
    assertThat(GameFormats.perYear(1500)).isEqualTo("+1,500/Year");
  }

  @Test
  void showsAShrinkingPerYearWithAMinusSign() {
    assertThat(GameFormats.perYear(-20)).isEqualTo("-20/Year");
  }

  @Test
  void startsInJanuary1900() {
    assertThat(GameFormats.date(0)).isEqualTo("Jan 1900");
  }

  @Test
  void countsFourWeeksPerMonthAndTwelveMonthsPerYear() {
    assertThat(GameFormats.date(2 * WEEKS_PER_YEAR + 3 * WEEKS_PER_MONTH + 1))
        .isEqualTo("Apr 1902");
  }
}
