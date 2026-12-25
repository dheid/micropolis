package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.listing.OnlineNote;
import micropolisj.presentation.client.score.publishing.CheckState;
import micropolisj.presentation.client.score.publishing.RunCheck;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** What can be published again. */
class UnpublishingAgainTest {

  @TempDir private Path folder;

  private Sharing sharing;

  @BeforeEach
  void start() {
    sharing = new Sharing(folder);
  }

  private OnlineNote note(ScoreEntry entry) {
    return sharing.getShared().detail(entry).orElseThrow();
  }

  @Test
  void offersToPublishAgainOnceItIsGone() {
    ScoreEntry entry = sharing.published(1, 100, SubmissionState.REMOVING);

    sharing.getServer().setOtherwise(new RunCheck(CheckState.REMOVED, null));
    sharing.refresh();

    assertThat(note(entry).publishable()).isTrue();
  }

  @ParameterizedTest
  @EnumSource(names = {"LISTED", "TAKEN"})
  void offersNotToPublishOneThatABetterOneWouldReplace(SubmissionState state) {
    sharing.published(2, 200, state);

    assertThat(note(sharing.reached(TEN_YEARS, 1, 100)).publishable()).isFalse();
  }

  @Test
  void saysWhyTheWorseOneCannotBePublished() {
    sharing.published(2, 100, SubmissionState.LISTED);

    assertThat(note(sharing.reached(TEN_YEARS, 1, 100)).sentence())
        .isEqualTo("A better result of yours is already in this list.");
  }

  @Test
  void offersToPublishABetterOne() {
    sharing.published(2, 100, SubmissionState.LISTED);

    assertThat(note(sharing.reached(TEN_YEARS, 1, 200)).publishable()).isTrue();
  }
}
