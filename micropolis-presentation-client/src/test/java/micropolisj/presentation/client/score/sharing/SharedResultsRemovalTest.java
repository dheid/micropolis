package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.idOf;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.publishing.CheckState;
import micropolisj.presentation.client.score.publishing.RunCheck;
import micropolisj.presentation.client.score.publishing.ServerAnswer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** One result per player and board in the lists. */
class SharedResultsRemovalTest {

  @TempDir private Path folder;

  private Sharing sharing;

  @BeforeEach
  void publishABetterResultBesideAListedOne() {
    sharing = new Sharing(folder);
    sharing.published(1, 100, SubmissionState.LISTED);
    sharing.published(2, 200, SubmissionState.TAKEN);
  }

  private void answerForTheSecond(CheckState state, RefusalReason reason) {
    sharing.getServer().answerStatus(idOf(2), new RunCheck(state, reason));
    sharing.refresh();
  }

  private void listTheSecond() {
    sharing.getServer().answerStatus(idOf(2), new RunCheck(CheckState.LISTED, null));
    sharing.refresh();
  }

  @Test
  void removesTheFirstOnceTheBetterOneIsListed() {
    listTheSecond();

    assertThat(sharing.getServer().getRequests())
        .containsExactly("status " + idOf(2), "delete " + idOf(1));
  }

  @Test
  void keepsWhatTheServerRemovesAsBeingRemoved() {
    listTheSecond();

    assertThat(sharing.written())
        .extracting(Submission::state)
        .containsExactly(SubmissionState.REMOVING, SubmissionState.LISTED);
  }

  @Test
  void removesNothingWhenTheBetterOneIsRefused() {
    answerForTheSecond(CheckState.REFUSED, RefusalReason.VALUE_DIFFERS);

    assertThat(sharing.getServer().getRequests()).containsExactly("status " + idOf(2));
  }

  @Test
  void asksForTheRemovalAgainTheNextTime() {
    sharing.getServer().setAnswer(ServerAnswer.TRY_LATER);
    listTheSecond();
    sharing.refresh();

    assertThat(sharing.getServer().getRequests())
        .containsExactly("status " + idOf(2), "delete " + idOf(1), "delete " + idOf(1));
  }

  @Test
  void keepsTheKeyWhileTheRemovalFails() {
    sharing.getServer().setAnswer(ServerAnswer.OFFLINE);

    listTheSecond();

    assertThat(sharing.written()).extracting(Submission::id).containsExactly(idOf(1), idOf(2));
  }
}
