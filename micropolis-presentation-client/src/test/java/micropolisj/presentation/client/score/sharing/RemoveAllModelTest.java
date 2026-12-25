package micropolisj.presentation.client.score.sharing;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import micropolisj.presentation.client.prompt.PromptSpec;
import micropolisj.presentation.client.score.SubmissionState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** All published results are removed after one question. */
class RemoveAllModelTest {

  @TempDir private Path folder;

  private Sharing sharing;

  private final List<PromptSpec> asked = new ArrayList<>();

  private int button;

  @BeforeEach
  void start() {
    sharing = new Sharing(folder);
  }

  private void publishThree() {
    sharing.published(1, 100, SubmissionState.LISTED);
    sharing.published(2, 200, SubmissionState.TAKEN);
    sharing.published(3, 300, SubmissionState.UNANSWERED);
  }

  private RemoveAllModel model() {
    return sharing
        .getShared()
        .getUnpublishing()
        .removalOfAll(spec -> {
          asked.add(spec);
          return CompletableFuture.completedStage(button);
        });
  }

  @Test
  void showsNothingWithoutAPublication() {
    sharing.published(1, 100, SubmissionState.REFUSED);

    assertThat(model().view().shown()).isFalse();
  }

  @Test
  void asksWithTheNumber() {
    publishThree();

    model().press();

    assertThat(asked).extracting(PromptSpec::message).first().asString().contains("3 published");
  }

  @Test
  void removesNothingWhenThePlayerCancels() {
    publishThree();
    button = 1;

    model().press();

    assertThat(sharing.getServer().getRequests()).isEmpty();
  }
}
