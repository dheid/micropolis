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

  private final ReplaceCityPrompt prompt =
      new ReplaceCityPrompt(ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH));

  @BeforeAll
  static void headless() {
    System.setProperty("java.awt.headless", "true");
  }

  @Test
  void namesTheFile() {
    assertThat(prompt.pane("town.cty").getMessage())
        .isEqualTo("town.cty already exists. Replace it?");
  }

  @Test
  void namesTheActionsOnTheButtons() {
    assertThat(prompt.pane("town.cty").getOptions()).containsExactly("Replace", "Cancel");
  }

  @Test
  void makesCancelTheDefault() {
    assertThat(prompt.pane("town.cty").getInitialValue()).isEqualTo("Cancel");
  }

  @Test
  void replacesAfterTheReplaceButton() {
    JOptionPane pane = prompt.pane("town.cty");
    pane.setValue("Replace");

    assertThat(prompt.isConfirmed(pane)).isTrue();
  }

  @Test
  void keepsTheFileAfterCancel() {
    JOptionPane pane = prompt.pane("town.cty");
    pane.setValue("Cancel");

    assertThat(prompt.isConfirmed(pane)).isFalse();
  }

  @Test
  void keepsTheFileWhenTheDialogIsClosed() {
    assertThat(prompt.isConfirmed(prompt.pane("town.cty"))).isFalse();
  }

  @ParameterizedTest
  @ValueSource(strings = {"de", "fr", "sv"})
  void isTranslated(String language) {
    ReplaceCityPrompt translated =
        new ReplaceCityPrompt(ResourceBundle.getBundle("strings.GuiStrings", Locale.of(language)));

    assertThat(translated.pane("town.cty").getOptions()).doesNotContain("Replace", "Cancel");
  }
}
