package micropolisj.presentation.client.game;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import micropolisj.presentation.client.update.UpdateCheck;
import micropolisj.presentation.client.update.UpdateResult;
import micropolisj.presentation.client.update.UpdateStatus;
import org.junit.jupiter.api.Test;

class UpdateAnnouncementCheckTest {

  private static List<UpdateResult> announcedBy(UpdateCheck check) {
    List<UpdateResult> announced = new ArrayList<>();
    UpdateAnnouncement.check(
        check,
        Runnable::run,
        Runnable::run,
        result -> {
          announced.add(result);
          return CompletableFuture.completedStage(null);
        });
    return announced;
  }

  @Test
  void passesTheResultOfTheCheckToTheAnnouncement() {
    assertThat(announcedBy(new UpdateCheck(() -> "{}", "2.9.0")))
        .containsExactly(UpdateResult.failed(UpdateStatus.UNREADABLE));
  }
}
