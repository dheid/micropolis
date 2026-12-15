package micropolisj.presentation.client.text;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.Test;

/** The address of the manual in the language of the player. */
class ManualAddressTest {
  private static final String ENGLISH = "https://micropolis.daniel-heid.de/manual/";

  @Test
  void answersEnglishInEnglish() {
    assertThat(ManualAddress.forLocale(Locale.US)).isEqualTo(ENGLISH);
  }

  @Test
  void answersGermanWithItsOwnFolder() {
    assertThat(ManualAddress.forLocale(Locale.GERMANY))
        .isEqualTo("https://micropolis.daniel-heid.de/de/manual/");
  }

  @Test
  void writesBrazilianPortugueseInLowerCase() {
    assertThat(ManualAddress.forLocale(Locale.forLanguageTag("pt-BR")))
        .isEqualTo("https://micropolis.daniel-heid.de/pt-br/manual/");
  }

  @Test
  void answersSimplifiedChineseWithItsOwnFolder() {
    assertThat(ManualAddress.forLocale(Locale.SIMPLIFIED_CHINESE))
        .isEqualTo("https://micropolis.daniel-heid.de/zh-cn/manual/");
  }

  @Test
  void fallsBackToEnglishForTraditionalChinese() {
    assertThat(ManualAddress.forLocale(Locale.TRADITIONAL_CHINESE)).isEqualTo(ENGLISH);
  }

  @Test
  void fallsBackToEnglishForALanguageWithoutManual() {
    assertThat(ManualAddress.forLocale(Locale.ITALY)).isEqualTo(ENGLISH);
  }
}
