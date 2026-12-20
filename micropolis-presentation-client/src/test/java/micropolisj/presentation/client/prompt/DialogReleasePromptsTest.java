package micropolisj.presentation.client.prompt;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DialogReleasePromptsTest {

  @Test
  void opensThePageWhenTheFirstButtonIsPressed() {
    assertThat(new DialogReleasePrompts(spec -> completedStage(0)).confirmOpenRelease("2.10.0"))
        .isCompletedWithValue(true);
  }

  @Test
  void allowsTheCheckWhenTheFirstButtonIsPressed() {
    assertThat(new DialogReleasePrompts(spec -> completedStage(0)).confirmStartupChecks())
        .isCompletedWithValue(true);
  }

  @Test
  void keepsTheCheckOffWhenTheQuestionIsClosed() {
    assertThat(new DialogReleasePrompts(spec -> completedStage(1)).confirmStartupChecks())
        .isCompletedWithValue(false);
  }

  @Test
  void opensNothingWhenTheMessageIsClosed() {
    assertThat(new DialogReleasePrompts(spec -> completedStage(1)).confirmOpenRelease("2.10.0"))
        .isCompletedWithValue(false);
  }
}
