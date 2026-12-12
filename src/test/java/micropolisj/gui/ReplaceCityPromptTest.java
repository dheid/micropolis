package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import javax.swing.JOptionPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ReplaceCityPromptTest {

  private static final String FILE = "town.cty";
  private static final String REPLACE = "Replace";
  private static final String CANCEL = "Cancel";

  private final ReplaceCityPrompt prompt =
      new ReplaceCityPrompt(ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH));

  @BeforeAll
  static void headless() {
    System.setProperty("java.awt.headless", "true");
  }

  @Test
  void namesTheFile() {
    assertThat(prompt.pane(FILE).getMessage()).isEqualTo("town.cty already exists. Replace it?");
  }

  @Test
  void namesTheActionsOnTheButtons() {
    assertThat(prompt.pane(FILE).getOptions()).containsExactly(REPLACE, CANCEL);
  }

  @Test
  void makesCancelTheDefault() {
    assertThat(prompt.pane(FILE).getInitialValue()).isEqualTo(CANCEL);
  }

  @Test
  void replacesAfterTheReplaceButton() {
    JOptionPane pane = prompt.pane(FILE);
    pane.setValue(REPLACE);

    assertThat(prompt.isConfirmed(pane)).isTrue();
  }

  @Test
  void keepsTheFileAfterCancel() {
    JOptionPane pane = prompt.pane(FILE);
    pane.setValue(CANCEL);

    assertThat(prompt.isConfirmed(pane)).isFalse();
  }

  @Test
  void keepsTheFileWhenTheDialogIsClosed() {
    assertThat(prompt.isConfirmed(prompt.pane(FILE))).isFalse();
  }

  @ParameterizedTest
  @ValueSource(strings = {"de", "fr", "sv"})
  void isTranslated(String language) {
    ReplaceCityPrompt translated =
        new ReplaceCityPrompt(ResourceBundle.getBundle("strings.GuiStrings", Locale.of(language)));

    assertThat(translated.pane(FILE).getOptions()).doesNotContain(REPLACE, CANCEL);
  }
}
