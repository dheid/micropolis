package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

class CheckpointSpecsTest {
  private final ResourceBundle strings =
      ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH);
  private final PromptSpec spec = new CheckpointSpecs(new PromptSpecs(strings), strings).restore();

  @Test
  void warnsThatWhatCameAfterTheCheckpointIsLost() {
    assertThat(spec.kind()).isEqualTo(PromptKind.WARNING);
  }

  @Test
  void makesCancelTheDefault() {
    assertThat(spec.defaultButton()).isEqualTo(1);
  }

  @Test
  void asksAboutTheCheckpoint() {
    assertThat(spec.message()).contains("last disaster");
  }
}
