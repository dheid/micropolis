package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

/** Each prompt names its kind, for its icon, and the button that destroys something, if any. */
class PromptKindsTest {
  private final PromptSpecs specs =
      new PromptSpecs(ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH));

  @Test
  void anErrorIsAnError() {
    assertThat(specs.plainError("broken").kind()).isEqualTo(PromptKind.ERROR);
  }

  @Test
  void anInformationIsAnInformation() {
    assertThat(specs.information("Title", "text").kind()).isEqualTo(PromptKind.INFORMATION);
  }

  @Test
  void theSaveQuestionIsAQuestion() {
    assertThat(specs.saveChanges().kind()).isEqualTo(PromptKind.QUESTION);
  }

  @Test
  void aConfirmationIsAWarning() {
    assertThat(specs.demolition(new DemolitionWarning(0, /* undoable= */ false)).kind())
        .isEqualTo(PromptKind.WARNING);
  }

  @Test
  void dontSaveDestroysTheChanges() {
    assertThat(specs.saveChanges().destructiveButton()).isZero();
  }

  @Test
  void theConfirmedActionDestroys() {
    assertThat(
            specs.demolition(new DemolitionWarning(0, /* undoable= */ false)).destructiveButton())
        .isZero();
  }

  @Test
  void anInformationDestroysNothing() {
    assertThat(specs.information("Title", "text").destructiveButton()).isEqualTo(PromptSpec.NONE);
  }
}
