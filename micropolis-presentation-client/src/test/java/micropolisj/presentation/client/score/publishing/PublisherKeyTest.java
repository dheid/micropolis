package micropolisj.presentation.client.score.publishing;

import static micropolisj.presentation.client.score.publishing.Samples.entry;
import static micropolisj.presentation.client.score.publishing.Samples.sender;
import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.hash.Hashing;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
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
import micropolisj.presentation.client.score.ScoreFile;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.keeping.KeptScores;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PublisherKeyTest {

  private final FakeService server = new FakeService();

  @TempDir private Path folder;

  private Publisher publisher;

  @BeforeEach
  void enterAResultWithItsRecord() {
    KeptScores scores = new KeptScores(folder, Clock.systemUTC(), Runnable::run);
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

  private List<Submission> written() {
    return new ScoreFile(folder, Clock.systemUTC()).read().getSubmissions().all();
  }

  private String contentOfTheFile() {
    try {
      return Files.readString(folder.resolve("scores.json"));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Test
  void hasTheKeyOnDiskBeforeTheRunArrives() {
    String[] onDisk = new String[1];
    server.setArrival(parcel -> onDisk[0] = contentOfTheFile());

    publish();

    assertThat(onDisk[0])
        .contains(server.getSent().getFirst().id(), written().getFirst().deletionKey());
  }

  @Test
  void sendsAsKeyTheHashOfTheTextOfTheDeletionKey() {
    publish();

    assertThat(server.getSent().getFirst().key())
        .isEqualTo(
            Hashing.sha256()
                .hashString(written().getFirst().deletionKey(), StandardCharsets.UTF_8)
                .toString());
  }
}
