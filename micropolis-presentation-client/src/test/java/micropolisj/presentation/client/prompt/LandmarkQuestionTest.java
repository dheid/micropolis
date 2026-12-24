package micropolisj.presentation.client.prompt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.ResourceBundle;
import org.junit.jupiter.api.Test;

/** The question before a landmark is bulldozed (#265). */
class LandmarkQuestionTest {

  private final PromptSpec question = questionFor(/* undoable= */ true);

  private static PromptSpec questionFor(boolean undoable) {
    return new PromptSpecs(ResourceBundle.getBundle("strings.GuiStrings", Locale.ROOT))
        .demolition(new DemolitionWarning(0, undoable, /* landmark= */ true));
  }

  @Test
  void asksForTheLandmark() {
    assertThat(question.message()).isEqualTo("Bulldoze this landmark? You can place it again.");
  }

  @Test
  void doesNotCallTheLossFinalWithoutUndo() {
    assertThat(questionFor(/* undoable= */ false).message())
        .isEqualTo("Bulldoze this landmark? You can place it again.");
  }

  @Test
  void isTitledAfterTheLandmark() {
    assertThat(question.title()).isEqualTo("Bulldoze Landmark");
  }
}
