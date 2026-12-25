package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.listing.OnlineNote;
import micropolisj.presentation.client.score.publishing.ServerAnswer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A removal that fails or still runs. */
class UnpublishingFailureTest {

  @TempDir private Path folder;

  private Sharing sharing;

  private ScoreEntry entry;

  @BeforeEach
  void publishOne() {
    sharing = new Sharing(folder);
    entry = sharing.published(1, 100, SubmissionState.LISTED);
  }

  private void remove() {
    sharing.getShared().getUnpublishing().remove(entry);
  }

  private OnlineNote note() {
    return sharing.getShared().detail(entry).orElseThrow();
  }

  @Test
  void changesNothingWithoutAConnection() {
    sharing.getServer().setAnswer(ServerAnswer.OFFLINE);

    remove();

    assertThat(sharing.written())
        .extracting(Submission::state)
        .containsExactly(SubmissionState.LISTED);
  }

  @Test
  void saysThatTheServerCouldNotBeReached() {
    sharing.getServer().setAnswer(ServerAnswer.OFFLINE);

    remove();

    assertThat(note().sentence()).startsWith("The server could not be reached");
  }

  @Test
  void keepsTheButtonAfterAFailure() {
    sharing.getServer().setAnswer(ServerAnswer.TRY_LATER);

    remove();

    assertThat(note().removable()).isTrue();
  }

  @Test
  void sendsNoSecondRequestWhileOneRuns() {
    sharing.getServer().setRemoval(new CompletableFuture<>());

    remove();
    remove();

    assertThat(sharing.getServer().getRequests()).containsExactly("delete " + idOf(1));
  }

  @Test
  void switchesTheButtonsOffWhileOneRuns() {
    sharing.getServer().setRemoval(new CompletableFuture<>());

    remove();

    assertThat(note().busy()).isTrue();
  }

  @Test
  void givesTheNumberAndTheKeyInOneLine() {
    assertThat(sharing.getShared().getUnpublishing().keyLine(entry))
        .hasValueSatisfying(line -> assertThat(line).contains(idOf(1), "a".repeat(64)));
  }
}
