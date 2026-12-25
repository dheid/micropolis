package micropolisj.presentation.client.score.sharing;

import static micropolisj.presentation.client.score.sharing.Sharing.TEN_YEARS;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.publishing.ServerAnswer;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** What the answer of the server does to the dialog. */
class PublishAnswerTest {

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

  @Test
  void saysThatItIsBeingChecked() {
    model.publish();

    assertThat(model.view().status())
        .isEqualTo(
            "Sent. It is being checked, which usually takes up to a day. You find the state under"
                + " “My Results”.");
  }

  @Test
  void tellsItsListenersWhenTheAnswerArrives() {
    CompletableFuture<@Nullable Void> arrival = new CompletableFuture<>();
    sharing.getServer().setArrival(arrival);
    model.publish();
    List<String> statuses = new ArrayList<>();
    model.subscribe(() -> statuses.add(model.view().status()));

    arrival.complete(null);

    assertThat(statuses).last().asString().startsWith("Sent.");
  }

  @Test
  void canBePressedAgainAfterNoAnswer() {
    sharing.getServer().setAnswer(ServerAnswer.OFFLINE);

    model.publish();

    assertThat(model.view().canPublish()).isTrue();
  }

  @Test
  void cannotBePressedAfterTheServerRefusedIt() {
    sharing.getServer().setAnswer(ServerAnswer.REFUSED);

    model.publish();

    assertThat(model.view().canPublish()).isFalse();
  }

  @Test
  void isSettledOnceTheServerTookIt() {
    model.publish();

    assertThat(model.view().settled()).isTrue();
  }

  @Test
  void isNotSettledWhileItCanBeSentAgain() {
    sharing.getServer().setAnswer(ServerAnswer.OFFLINE);

    model.publish();

    assertThat(model.view().settled()).isFalse();
  }

  @Test
  void sendsNothingAgainAfterItWasTaken() {
    model.publish();
    sharing.getShared().publishing(entry).publish();

    assertThat(sharing.getServer().getSent()).hasSize(1);
  }
}
