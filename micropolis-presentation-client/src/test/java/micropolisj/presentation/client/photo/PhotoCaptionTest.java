package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PhotoCaptionTest {
  private static final String NAME = "Springfield";
  private static final int IN_1994 = 94 * 48 + 13;
  private static final PhotoCaption CITY = new PhotoCaption(NAME, IN_1994, 23_400, 2);

  @Test
  void namesCityYearPopulationAndClass() {
    assertThat(CITY.line(Locale.US)).isEqualTo("Springfield · 1994 · 23,400 people · City");
  }

  @Test
  void countsOnePersonInTheSingular() {
    PhotoCaption hamlet = new PhotoCaption(NAME, IN_1994, 1, 0);

    assertThat(hamlet.line(Locale.US)).isEqualTo("Springfield · 1994 · 1 person · Village");
  }

  @Test
  void leavesOutTheNameOfACityWithoutOne() {
    PhotoCaption unnamed = new PhotoCaption("", IN_1994, 23_400, 2);

    assertThat(unnamed.line(Locale.US)).isEqualTo("1994 · 23,400 people · City");
  }

  @Test
  void groupsTheNumberAsGermanDoes() {
    assertThat(CITY.line(Locale.GERMANY))
        .isEqualTo("Springfield · 1994 · 23.400 Einwohner · Stadt");
  }

  @Test
  void separatesWithTheMiddleDotOfJapanese() {
    assertThat(CITY.line(Locale.JAPAN)).isEqualTo("Springfield・1994年・人口 23,400人・市");
  }

  @Test
  void writesTheYearAndThePeopleInChinese() {
    assertThat(CITY.line(Locale.SIMPLIFIED_CHINESE))
        .isEqualTo("Springfield · 1994年 · 23,400人 · 城市");
  }

  @ParameterizedTest
  @ValueSource(strings = {"bn", "es", "fr", "hi", "pt-BR", "sv"})
  void fillsEveryPlaceInTheOtherLanguages(String language) {
    String line = CITY.line(Locale.forLanguageTag(language));

    assertThat(line).contains(NAME, "1994", " · ").doesNotContain("{", "Village");
  }
}
