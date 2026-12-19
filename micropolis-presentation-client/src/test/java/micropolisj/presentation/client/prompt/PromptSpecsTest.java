package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

class PromptSpecsTest {

  private static final String MESSAGE = "Oops";
  private static final String DETAILS = "trace";

  private final PromptSpecs specs =
      new PromptSpecs(ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH));

  @Test
  void unexpectedErrorOffersQuitAndClose() {
    assertThat(specs.unexpectedError(MESSAGE, DETAILS).buttons())
        .containsExactly("Quit", "Report a Problem…", "Close");
  }

  @Test
  void unexpectedErrorMakesCloseTheDefault() {
    assertThat(specs.unexpectedError(MESSAGE, DETAILS).defaultButton()).isEqualTo(2);
  }

  @Test
  void unexpectedErrorCarriesDetails() {
    assertThat(specs.unexpectedError(MESSAGE, DETAILS).hasDetails()).isTrue();
  }

  @Test
  void plainErrorHasNoDetails() {
    assertThat(specs.plainError(MESSAGE).hasDetails()).isFalse();
  }

  @Test
  void plainErrorOffersClose() {
    assertThat(specs.plainError(MESSAGE).buttons()).containsExactly("Close");
  }

  @Test
  void saveChangesOffersThreeButtons() {
    assertThat(specs.saveChanges().buttons()).containsExactly("Don't Save", "Cancel", "Save");
  }

  @Test
  void saveChangesMakesSaveTheDefault() {
    assertThat(specs.saveChanges().defaultButton()).isEqualTo(2);
  }

  @Test
  void informationShowsItsTitleAndText() {
    assertThat(specs.information("Secrets", "list"))
        .extracting(PromptSpec::title, PromptSpec::message)
        .containsExactly("Secrets", "list");
  }

  @Test
  void informationOffersClose() {
    assertThat(specs.information("Secrets", "list").buttons()).containsExactly("Close");
  }

  @Test
  void saveChangesCancelsOnEscape() {
    assertThat(specs.saveChanges().cancelButton()).isEqualTo(1);
  }
}
