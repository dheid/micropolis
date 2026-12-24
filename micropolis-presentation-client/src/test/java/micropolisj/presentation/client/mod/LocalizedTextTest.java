package micropolisj.presentation.client.mod;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LocalizedTextTest {

  private static final LocalizedText NIGHT =
      LocalizedText.byLanguage(Map.of("en", "Night", "de", "Nacht", "pt-BR", "Noite"));

  @ParameterizedTest
  @CsvSource({"de, Nacht", "de-AT, Nacht", "pt-BR, Noite", "pt, Night", "ja, Night", "und, Night"})
  void showsTheClosestLanguageOrEnglish(String language, String expected) {
    assertThat(NIGHT.inLanguage(Locale.forLanguageTag(language))).isEqualTo(expected);
  }
}
