package micropolisj.presentation.views.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import javax.swing.JOptionPane;
import micropolisj.gameplay.Disaster;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class ConfirmationPromptTest {

  private static final String FILE = "town.cty";
  private static final String REPLACE = "Replace";
  private static final String CANCEL = "Cancel";
  private static final String BUNDLE = "strings.GuiStrings";
  private static final ResourceBundle ENGLISH = ResourceBundle.getBundle(BUNDLE, Locale.ENGLISH);

  private final ConfirmationPrompt prompt = ConfirmationPrompt.replaceCity(ENGLISH, FILE);

  @Test
  void namesTheFile() {
    assertThat(prompt.pane().getMessage()).isEqualTo("town.cty already exists. Replace it?");
  }

  @Test
  void namesTheActionsOnTheButtons() {
    assertThat(prompt.pane().getOptions()).containsExactly(REPLACE, CANCEL);
  }

  @Test
  void makesCancelTheDefault() {
    assertThat(prompt.pane().getInitialValue()).isEqualTo(CANCEL);
  }

  @Test
  void replacesAfterTheReplaceButton() {
    JOptionPane pane = prompt.pane();
    pane.setValue(REPLACE);

    assertThat(prompt.isConfirmed(pane)).isTrue();
  }

  @Test
  void keepsTheFileAfterCancel() {
    JOptionPane pane = prompt.pane();
    pane.setValue(CANCEL);

    assertThat(prompt.isConfirmed(pane)).isFalse();
  }

  @Test
  void keepsTheFileWhenTheDialogIsClosed() {
    assertThat(prompt.isConfirmed(prompt.pane())).isFalse();
  }

  @ParameterizedTest
  @ValueSource(strings = {"bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN"})
  void isTranslated(String language) {
    ConfirmationPrompt translated =
        ConfirmationPrompt.replaceCity(
            ResourceBundle.getBundle(BUNDLE, Locale.forLanguageTag(language)), FILE);

    assertThat(translated.pane().getOptions()).doesNotContain(REPLACE, CANCEL);
  }

  @ParameterizedTest
  @EnumSource(Disaster.class)
  void namesTheDisasterOnItsButton(Disaster disaster) {
    assertThat(ConfirmationPrompt.disaster(ENGLISH, disaster).pane().getOptions())
        .containsExactly(ENGLISH.getString("disaster." + disaster.name() + ".start"), CANCEL);
  }

  @Test
  void namesTheShutdownOnItsButton() {
    assertThat(ConfirmationPrompt.shutdown(ENGLISH).pane().getOptions())
        .containsExactly("Quit", CANCEL);
  }

  @Test
  void asksBeforeBulldozingWithCancelAsDefault() {
    assertThat(ConfirmationPrompt.demolition(ENGLISH).pane().getInitialValue()).isEqualTo(CANCEL);
  }
}
