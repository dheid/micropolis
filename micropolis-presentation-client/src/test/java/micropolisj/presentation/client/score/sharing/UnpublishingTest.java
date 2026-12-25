package micropolisj.presentation.client.score.sharing;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.listing.OnlineNote;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The player takes a published result back. */
class UnpublishingTest {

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
  void sendsTheKeyWithTheRequest() {
    remove();

    assertThat(sharing.getServer().getKeys()).containsExactly("a".repeat(64));
  }

  @Test
  void keepsItAsBeingRemoved() {
    remove();

    assertThat(sharing.written())
        .extracting(Submission::state)
        .containsExactly(SubmissionState.REMOVING);
  }

  @Test
  void saysInTheRowThatItIsBeingRemoved() {
    remove();

    assertThat(sharing.getShared().word(entry)).contains("Being Removed");
  }

  @Test
  void saysWhenItDisappears() {
    remove();

    assertThat(note().sentence()).contains("It disappears within about a day.");
  }
}
