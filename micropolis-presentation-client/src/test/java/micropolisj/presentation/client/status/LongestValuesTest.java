package micropolisj.presentation.client.status;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LongestValuesTest {
  private Locale system;

  @BeforeEach
  void useEnglish() {
    system = Locale.getDefault();
    Locale.setDefault(Locale.US);
  }

  @AfterEach
  void restoreLanguage() {
    Locale.setDefault(system);
  }

  @Test
  void holdsEveryMonthWithAYearOfFourDigits() {
    assertThat(LongestValues.ofDefaultLocale().dates())
        .hasSize(12)
        .contains("Jan 8888", "Sep 8888");
  }

  @Test
  void holdsTheLongestFunds() {
    assertThat(LongestValues.ofDefaultLocale().funds()).containsExactly("$-2,147,483,648");
  }

  @Test
  void holdsTheLongestGainAndLossInAYear() {
    assertThat(LongestValues.ofDefaultLocale().cashFlows())
        .containsExactly("+$2,147,483,647", "\u2212$2,147,483,647");
  }

  @Test
  void holdsAPopulationOfNineDigits() {
    assertThat(LongestValues.ofDefaultLocale().populations()).containsExactly("888,888,888");
  }
}
