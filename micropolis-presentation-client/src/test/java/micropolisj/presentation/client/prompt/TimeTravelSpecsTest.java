package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

class TimeTravelSpecsTest {
  private final ResourceBundle strings =
      ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH);
  private final PromptSpec spec = new TimeTravelSpecs(new PromptSpecs(strings), strings).restore();

  @Test
  void warnsBeforeTheCityChanges() {
    assertThat(spec.kind()).isEqualTo(PromptKind.WARNING);
  }

  @Test
  void makesCancelTheDefault() {
    assertThat(spec.defaultButton()).isEqualTo(1);
  }

  @Test
  void saysThatTheLeftTimelineIsKept() {
    assertThat(spec.message()).contains("is kept");
  }

  @Test
  void namesTheBranchThatIsDiscarded() {
    PromptSpec discard =
        new TimeTravelSpecs(new PromptSpecs(strings), strings).discard("Timeline B");

    assertThat(discard.message()).contains("Timeline B");
  }
}
