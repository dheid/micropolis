package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.publishing.ScoreParcel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pressing "Publish". */
class PublishSendingTest {

  @TempDir private Path folder;

  private Sharing sharing;

  private ScoreEntry entry;

  private PublishModel model;

  @BeforeEach
  void open() {
    sharing = new Sharing(folder);
    entry = sharing.reached(TEN_YEARS, 1, 1554);
    model = sharing.getShared().publishing(entry);
  }

  private void holdTheServerBack() {
    sharing.getServer().setArrival(new CompletableFuture<>());
  }

  @Test
  void sendsTheResult() {
    model.publish();

    assertThat(sharing.getServer().getSent()).extracting(ScoreParcel::value).containsExactly(1554);
  }

  @Test
  void sendsOnceForTwoPresses() {
    holdTheServerBack();

    model.publish();
    model.publish();

    assertThat(sharing.getServer().getSent()).hasSize(1);
  }

  @Test
  void switchesPublishOffWhileSending() {
    holdTheServerBack();

    model.publish();

    assertThat(model.view().canPublish()).isFalse();
  }

  @Test
  void isNotSettledWhileSending() {
    holdTheServerBack();

    model.publish();

    assertThat(model.view().settled()).isFalse();
  }

  @Test
  void showsTheSendingInADialogThatIsOpenedAgain() {
    holdTheServerBack();
    model.publish();

    assertThat(sharing.getShared().publishing(entry).view().status()).isEqualTo("Sending…");
  }

  @Test
  void saysSendingInTheRow() {
    holdTheServerBack();

    model.publish();

    assertThat(sharing.getShared().word(entry)).contains("Sending");
  }

  @Test
  void sendsTheSameEntryAgainAfterTheGameWasClosed() {
    holdTheServerBack();
    model.publish();
    Sharing later = new Sharing(folder);

    later.getShared().publishing(entry).publish();

    assertThat(later.getServer().getSent())
        .extracting(ScoreParcel::id)
        .containsExactly(sharing.getServer().getSent().getFirst().id());
  }
}
