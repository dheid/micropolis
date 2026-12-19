package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

class PromptAnswersTest {

  private static final String MESSAGE = "message";
  private static final String DETAILS = "details";

  private final PromptSpecs specs =
      new PromptSpecs(ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH));

  @Test
  void firstButtonOfAnUnexpectedErrorQuits() {
    assertThat(PromptAnswers.errorChoice(specs.unexpectedError(MESSAGE, DETAILS), 0))
        .isEqualTo(ErrorChoice.SHUT_DOWN);
  }

  @Test
  void secondButtonOfAnUnexpectedErrorReports() {
    assertThat(PromptAnswers.errorChoice(specs.unexpectedError(MESSAGE, DETAILS), 1))
        .isEqualTo(ErrorChoice.REPORT);
  }

  @Test
  void lastButtonOfAnUnexpectedErrorCloses() {
    assertThat(PromptAnswers.errorChoice(specs.unexpectedError(MESSAGE, DETAILS), 2))
        .isEqualTo(ErrorChoice.CLOSE);
  }

  @Test
  void onlyButtonOfAPlainErrorCloses() {
    assertThat(PromptAnswers.errorChoice(specs.plainError(MESSAGE), 0))
        .isEqualTo(ErrorChoice.CLOSE);
  }

  @Test
  void lastSaveButtonSaves() {
    assertThat(PromptAnswers.saveChoice(2)).isEqualTo(SaveChoice.SAVE);
  }

  @Test
  void firstSaveButtonDiscards() {
    assertThat(PromptAnswers.saveChoice(0)).isEqualTo(SaveChoice.DISCARD);
  }

  @Test
  void middleSaveButtonCancels() {
    assertThat(PromptAnswers.saveChoice(1)).isEqualTo(SaveChoice.CANCEL);
  }

  @Test
  void firstButtonConfirms() {
    assertThat(PromptAnswers.isConfirmed(0)).isTrue();
  }
}
