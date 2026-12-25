package micropolisj.presentation.client.score.publishing;

import static micropolisj.presentation.client.score.publishing.Samples.entry;
import static micropolisj.presentation.client.score.publishing.Samples.sender;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.keeping.KeptScores;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PublisherTest {

  private final FakeService server = new FakeService();

  @TempDir private Path folder;

  private KeptScores scores;

  private Publisher publisher;

  @BeforeEach
  void enterAResultWithItsRecord() {
    scores = new KeptScores(folder, Clock.systemUTC(), Runnable::run);
    scores.add(entry());
    scores
        .getRecords()
        .keep(
            entry(),
            Optional.of(
                new RunRecord(
                    RunStart.NEW_MAP,
                    /* scenario= */ null,
                    /* seed= */ 5,
                    /* id= */ 1,
                    /* level= */ 1,
                    GameMode.MODERN,
                    Set.copyOf(GameMode.MODERN.startingRules()),
                    List.of(),
                    100)),
            List.of());
    publisher =
        new Publisher(
            scores, server, sender(""), new SecureRandom(), Clock.systemUTC(), Runnable::run);
  }

  private PublishOutcome publish() {
    return publisher.publish(entry()).toCompletableFuture().join();
  }

  @Test
  void answersWhatTheServerSaid() {
    assertThat(publish()).isEqualTo(ServerAnswer.TAKEN);
  }

  @Test
  void sendsNothingOfAResultWithoutARecord() {
    scores.getRecords().forget(entry());

    publish();

    assertThat(server.getSent()).isEmpty();
  }

  @Test
  void saysWhyNothingIsSent() {
    scores.getRecords().forget(entry());

    assertThat(publish()).isEqualTo(NotSent.NO_RECORD);
  }

  @Test
  void sendsNothingWhenTheKeyCannotBeWritten() throws IOException {
    Files.deleteIfExists(folder.resolve("scores.json"));
    Files.createDirectories(folder.resolve("scores.json/occupied"));

    publish();

    assertThat(server.getSent()).isEmpty();
  }

  @Test
  void saysThatTheKeyCouldNotBeWritten() throws IOException {
    Files.deleteIfExists(folder.resolve("scores.json"));
    Files.createDirectories(folder.resolve("scores.json/occupied"));

    assertThat(publish()).isEqualTo(NotSent.NOT_SAVED);
  }
}
