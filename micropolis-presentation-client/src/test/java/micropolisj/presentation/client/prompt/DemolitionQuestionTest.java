package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DemolitionQuestionTest {

  @Test
  void namesTheZonesThatLoseTheirPower() {
    assertThat(question(Locale.ENGLISH, 18, /* undoable= */ false))
        .isEqualTo(
            "Bulldoze this large building? 18 zones will lose their power. This cannot be undone.");
  }

  @Test
  void namesOneZoneInTheSingular() {
    assertThat(question(Locale.ENGLISH, 1, /* undoable= */ false))
        .isEqualTo(
            "Bulldoze this large building? 1 zone will lose its power. This cannot be undone.");
  }

  @Test
  void leavesTheFinalSentenceOutIfItCanBeUndone() {
    assertThat(question(Locale.ENGLISH, 18, /* undoable= */ true))
        .isEqualTo("Bulldoze this large building? 18 zones will lose their power.");
  }

  @Test
  void asksOnlyTheQuestionIfItCanBeUndoneAndNoZoneLosesPower() {
    assertThat(question(Locale.ENGLISH, 0, /* undoable= */ true))
        .isEqualTo("Bulldoze this large building?");
  }

  /** The text of the classic game, word for word as it was before the question named zones. */
  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "en|Bulldoze this large building? This cannot be undone.",
        "bn|এই বড় ভবনটি ভেঙে ফেলবেন? এটি আর ফেরানো যাবে না।",
        "de|Dieses große Gebäude abreißen? Das lässt sich nicht rückgängig machen.",
        "es|¿Demoler este edificio grande? No se puede deshacer.",
        "fr|Démolir ce grand bâtiment ? Cette action est irréversible.",
        "hi|इस बड़ी इमारत को गिराएँ? इसे वापस नहीं लिया जा सकता।",
        "ja|この大きな建物を取り壊しますか？元に戻すことはできません。",
        "pt-BR|Demolir este prédio grande? Não é possível desfazer.",
        "sv|Riva den här stora byggnaden? Det går inte att ångra.",
        "zh-CN|要拆除这座大型建筑吗？此操作无法撤销。"
      })
  void keepsTheClassicText(String language, String text) {
    assertThat(question(Locale.forLanguageTag(language), 0, /* undoable= */ false)).isEqualTo(text);
  }

  private static String question(Locale locale, int zones, boolean undoable) {
    ResourceBundle strings =
        ResourceBundle.getBundle(
            "strings.GuiStrings",
            locale,
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_DEFAULT));
    return new PromptSpecs(strings).demolition(new DemolitionWarning(zones, undoable)).message();
  }
}
