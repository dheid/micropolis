package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import micropolisj.gameplay.Disaster;
import org.junit.jupiter.api.Test;

class ConfirmationSpecsTest {

  private final PromptSpecs specs =
      new PromptSpecs(ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH));

  @Test
  void confirmationNeverDefaultsToTheDestructiveAction() {
    assertThat(specs.disaster(Disaster.FIRE).defaultButton()).isEqualTo(1);
  }

  @Test
  void confirmationEscapeCancels() {
    assertThat(specs.demolition(new DemolitionWarning(0, /* undoable= */ false)).cancelButton())
        .isEqualTo(1);
  }

  @Test
  void replaceCityNamesTheFile() {
    assertThat(specs.replaceCity("city.cty").message()).contains("city.cty");
  }

  @Test
  void shutdownConfirmationEndsWithCancel() {
    assertThat(specs.shutdown().buttons()).last().isEqualTo("Cancel");
  }
}
