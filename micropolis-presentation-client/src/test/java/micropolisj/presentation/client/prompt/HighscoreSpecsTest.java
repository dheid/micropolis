package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

class HighscoreSpecsTest {

  private static final String CITY = "Springfield";

  private final ResourceBundle strings =
      ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH);

  private final HighscoreSpecs specs = new HighscoreSpecs(new PromptSpecs(strings), strings);

  @Test
  void removingAResultIsACompactQuestion() {
    assertThat(specs.removal(CITY).compact()).isTrue();
  }

  @Test
  void removingAPublishedResultIsACompactQuestion() {
    assertThat(specs.removalOfPublished(CITY).compact()).isTrue();
  }

  @Test
  void removingAResultFromTheInternetIsACompactQuestion() {
    assertThat(specs.unpublishing(CITY).compact()).isTrue();
  }

  @Test
  void removingAllResultsStandsOverTheSettingsAsAnyOtherQuestion() {
    assertThat(specs.unpublishingAll(2).compact()).isFalse();
  }
}
