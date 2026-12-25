package micropolisj.presentation.client.score.sharing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class CountryChoicesTest {

  private static final List<CountryChoice> GERMAN = CountryChoices.all(Locale.GERMAN);

  @Test
  void offersNoCountryFirst() {
    assertThat(GERMAN).first().extracting(CountryChoice::code).isEqualTo("");
  }

  @Test
  void sortsTheNamesAsTheLanguageDoes() {
    assertThat(GERMAN.stream().map(CountryChoice::name).toList())
        .containsSubsequence("Norwegen", "Österreich", "Pakistan");
  }

  @Test
  void findsACountryByAPartOfItsName() {
    assertThat(CountryChoices.matching(GERMAN, "österr", Locale.GERMAN))
        .extracting(CountryChoice::code)
        .containsExactly("AT");
  }

  @Test
  void matchesEveryCountryWithoutASearch() {
    assertThat(CountryChoices.matching(GERMAN, " ", Locale.GERMAN)).isEqualTo(GERMAN);
  }
}
