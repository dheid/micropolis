package micropolisj.presentation.client.score.weekly;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

class WeeklyTextsTest {

  private static final String THIRD = "2027-W03";

  private static WeeklyTexts textsIn(Locale locale) {
    return new WeeklyTexts(ResourceBundle.getBundle("strings.GuiStrings", locale), locale);
  }

  @Test
  void namesAWeekByItsNumberAndYear() {
    assertThat(textsIn(Locale.ROOT).week(THIRD)).isEqualTo("Week 3 of 2027");
  }

  @Test
  void keepsANameThatIsNoWeek() {
    assertThat(textsIn(Locale.ROOT).week("someday")).isEqualTo("someday");
  }

  @Test
  void saysWhatIsFixed() {
    assertThat(textsIn(Locale.ROOT).sentence(THIRD, 1))
        .isEqualTo("Week 3 of 2027, medium difficulty, ten years. Everybody plays this map.");
  }

  @Test
  void saysItInGerman() {
    assertThat(textsIn(Locale.GERMANY).sentence(THIRD, 1))
        .isEqualTo(
            "Woche 3 des Jahres 2027, Schwierigkeit mittel, zehn Jahre. "
                + "Alle spielen diese Karte.");
  }

  @Test
  void leavesTheLetterOfTheMenuKeyOutOfTheSentence() {
    assertThat(textsIn(Locale.JAPAN).sentence(THIRD, 1)).doesNotContain("(M)");
  }
}
