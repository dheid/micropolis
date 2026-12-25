package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import micropolisj.presentation.client.prompt.PromptSpec;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.publishing.ServerAnswer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What came of removing all published results. */
class RemoveAllOutcomeTest {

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

  private String pressed() {
    RemoveAllModel model = model();
    model.press();
    return model.view().sentence();
  }

  @Test
  void saysThatAllAreBeingRemoved() {
    publishThree();

    assertThat(pressed()).startsWith("3 published results are being removed.");
  }

  @Test
  void removesTheOthersWhenOneFails() {
    publishThree();
    sharing.getServer().answerRemoval(idOf(2), ServerAnswer.TRY_LATER);

    model().press();

    assertThat(sharing.written())
        .extracting(Submission::state)
        .containsExactly(SubmissionState.REMOVING, SubmissionState.TAKEN, SubmissionState.REMOVING);
  }

  @Test
  void saysThatOneCouldNotBeRemoved() {
    publishThree();
    sharing.getServer().answerRemoval(idOf(2), ServerAnswer.TRY_LATER);

    assertThat(pressed())
        .isEqualTo(
            "2 published results are being removed, 1 could not be removed. Try again later.");
  }

  @Test
  void saysThatNoneCouldBeRemoved() {
    publishThree();
    sharing.getServer().setAnswer(ServerAnswer.OFFLINE);

    assertThat(pressed()).startsWith("None of your 3 published results could be removed.");
  }
}
