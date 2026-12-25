package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.TEN_YEARS;
import static micropolisj.presentation.client.score.sharing.Sharing.TODAY;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.listing.OnlineNote;
import micropolisj.presentation.client.score.publishing.CheckState;
import micropolisj.presentation.client.score.publishing.RunCheck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** What can be removed, and what becomes of it. */
class UnpublishingStateTest {

  @TempDir private Path folder;

  private Sharing sharing;

  @BeforeEach
  void start() {
    sharing = new Sharing(folder);
  }

  private OnlineNote note(ScoreEntry entry) {
    return sharing.getShared().detail(entry).orElseThrow();
  }

  @ParameterizedTest
  @EnumSource(names = {"LISTED", "TAKEN", "UNCONFIRMED", "UNANSWERED"})
  void offersToRemoveWhatMayBeOnTheServer(SubmissionState state) {
    assertThat(note(sharing.published(1, 100, state)).removable()).isTrue();
  }

  @ParameterizedTest
  @EnumSource(names = {"REFUSED", "REMOVING"})
  void offersNotToRemoveTheOthers(SubmissionState state) {
    assertThat(note(sharing.published(1, 100, state)).removable()).isFalse();
  }

  @Test
  void offersToAskAgainAfter35Days() {
    ScoreEntry entry =
        sharing.published(1, 100, SubmissionState.REMOVING, TEN_YEARS, TODAY.minusDays(36));

    assertThat(note(entry).removable()).isTrue();
  }

  @Test
  void keepsTheKeyWhileThereIsNoStatus() {
    sharing.published(1, 100, SubmissionState.REMOVING);

    sharing.refresh();

    assertThat(sharing.written())
        .extracting(Submission::state)
        .containsExactly(SubmissionState.REMOVING);
  }

  @Test
  void forgetsItOnceTheCheckerSaysItIsRemoved() {
    sharing.published(1, 100, SubmissionState.REMOVING);
    sharing.getServer().setOtherwise(new RunCheck(CheckState.REMOVED, null));

    sharing.refresh();

    assertThat(sharing.written()).isEmpty();
  }

  @Test
  void keepsItWhileTheStatusSaysListed() {
    sharing.published(1, 100, SubmissionState.REMOVING);
    sharing.getServer().setOtherwise(new RunCheck(CheckState.LISTED, null));

    sharing.refresh();

    assertThat(sharing.written())
        .extracting(Submission::state)
        .containsExactly(SubmissionState.REMOVING);
  }
}
