package micropolisj.presentation.views.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import javax.swing.AbstractButton;
import micropolisj.presentation.client.prompt.SaveChoice;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SavePromptTest {

  private static final String BUNDLE = "strings.GuiStrings";
  private static final ResourceBundle ENGLISH = ResourceBundle.getBundle(BUNDLE, Locale.ENGLISH);

  private final SavePrompt prompt = new SavePrompt(ENGLISH);

  private static void press(ButtonDialog dialog, String label) {
    dialog.getButtons().stream()
        .filter(button -> button.getText().equals(label))
        .findFirst()
        .orElseThrow()
        .doClick(0);
  }

  @Test
  void namesTheActionsWithThePrimaryOneLast() {
    assertThat(prompt.dialog().getButtons())
        .extracting(AbstractButton::getText)
        .containsExactly("Don't Save", "Cancel", "Save");
  }

  @Test
  void makesSaveTheDefault() {
    assertThat(prompt.dialog().getPrimary().getText()).isEqualTo("Save");
  }

  @Test
  void givesDontSaveAMnemonic() {
    assertThat(prompt.dialog().getButtons().get(0).getMnemonic()).isEqualTo('D');
  }

  @ParameterizedTest
  @CsvSource({"Save, SAVE", "Don't Save, DISCARD", "Cancel, CANCEL"})
  void answersWithTheChoiceOfThePressedButton(String label, SaveChoice choice) {
    ButtonDialog dialog = prompt.dialog();
    press(dialog, label);

    assertThat(prompt.choice(dialog)).isEqualTo(choice);
  }

  @Test
  void keepsTheCityWhenTheDialogIsClosed() {
    assertThat(prompt.choice(prompt.dialog())).isEqualTo(SaveChoice.CANCEL);
  }

  @ParameterizedTest
  @ValueSource(strings = {"bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN"})
  void isTranslated(String language) {
    SavePrompt translated =
        new SavePrompt(ResourceBundle.getBundle(BUNDLE, Locale.forLanguageTag(language)));

    assertThat(translated.dialog().getButtons())
        .extracting(AbstractButton::getText)
        .doesNotContain("Don't Save", "Cancel", "Save");
  }
}
