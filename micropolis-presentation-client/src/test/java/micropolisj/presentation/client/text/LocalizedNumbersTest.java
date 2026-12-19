package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.Test;

/** Numbers and money the way each language of the game writes them. */
class LocalizedNumbersTest {
  private static final int FUNDS = 1_234_567;
  private static final Locale PORTUGUESE_BRAZIL = Locale.forLanguageTag("pt-BR");

  @Test
  void keepsTheClassicDollarLookInEnglish() {
    assertThat(LocalizedNumbers.money(FUNDS, Locale.US)).isEqualTo("$1,234,567");
  }

  @Test
  void putsTheDollarAfterTheAmountInGerman() {
    assertThat(LocalizedNumbers.money(FUNDS, Locale.GERMAN)).isEqualTo("1.234.567 $");
  }

  @Test
  void groupsFrenchAmountsWithNarrowSpaces() {
    assertThat(LocalizedNumbers.money(FUNDS, Locale.FRENCH)).isEqualTo("1 234 567 $");
  }

  @Test
  void putsTheDollarBeforeTheAmountWithASpaceInBrazilianPortuguese() {
    assertThat(LocalizedNumbers.money(FUNDS, PORTUGUESE_BRAZIL)).isEqualTo("$ 1.234.567");
  }

  @Test
  void showsKronorInSwedish() {
    assertThat(LocalizedNumbers.money(FUNDS, Locale.forLanguageTag("sv")))
        .isEqualTo("1 234 567 kr");
  }

  @Test
  void showsJapaneseAmountsLikeEnglishOnes() {
    assertThat(LocalizedNumbers.money(FUNDS, Locale.JAPANESE)).isEqualTo("$1,234,567");
  }

  @Test
  void groupsPopulationsInGerman() {
    assertThat(LocalizedNumbers.number(12_345, Locale.GERMAN)).isEqualTo("12.345");
  }

  @Test
  void writesBengaliDigitsInBengali() {
    assertThat(LocalizedNumbers.number(12_345, Locale.forLanguageTag("bn"))).isEqualTo("১২,৩৪৫");
  }

  @Test
  void spacesThePercentSignInGerman() {
    assertThat(LocalizedNumbers.percent(0.5, Locale.GERMAN)).isEqualTo("50 %");
  }
}
