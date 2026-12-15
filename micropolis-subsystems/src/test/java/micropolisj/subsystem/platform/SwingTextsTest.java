package micropolisj.subsystem.platform;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import javax.swing.UIManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SwingTextsTest {

  private static final String YES = "OptionPane.yesButtonText";

  @AfterEach
  void removeInstalledTexts() {
    SwingTexts.install(Locale.ENGLISH);
  }

  @ParameterizedTest
  @ValueSource(strings = {"hi", "bn"})
  void translatesTheTextsTheJdkHasNot(String language) {
    SwingTexts.install(Locale.forLanguageTag(language));

    assertThat(UIManager.getString(YES)).isNotEqualTo("Yes");
  }

  @ParameterizedTest
  @ValueSource(strings = {"hi", "bn"})
  void translatesEveryDialogText(String language) {
    assertThat(SwingTexts.translatedKeys(language))
        .containsExactlyInAnyOrderElementsOf(SwingTexts.KEYS);
  }

  @Test
  void leavesLanguagesOfTheJdkAlone() {
    SwingTexts.install(Locale.forLanguageTag("hi"));
    SwingTexts.install(Locale.GERMAN);

    assertThat(UIManager.getDefaults().get(YES, Locale.GERMAN)).isEqualTo("Ja");
  }
}
