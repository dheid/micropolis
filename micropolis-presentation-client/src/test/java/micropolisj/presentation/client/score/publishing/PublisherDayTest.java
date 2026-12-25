package micropolisj.presentation.client.score.publishing;

import static micropolisj.presentation.client.score.publishing.Samples.entry;
import static micropolisj.presentation.client.score.publishing.Samples.sender;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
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

/** The day of a publication. */
class PublisherDayTest {

  private static final Clock CHRISTMAS =
      Clock.fixed(Instant.parse("2026-12-25T23:30:00Z"), ZoneId.of("Europe/Berlin"));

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
        new Publisher(scores, server, sender(""), new SecureRandom(), CHRISTMAS, Runnable::run);
  }

  private PublishOutcome publish() {
    return publisher.publish(entry()).toCompletableFuture().join();
  }

  private List<Submission> written() {
    return new ScoreFile(folder, Clock.systemUTC()).read().getSubmissions().all();
  }

  @Test
  void notesTheDayItWasSentInUtc() {
    publish();

    assertThat(written()).extracting(Submission::sent).containsExactly(LocalDate.of(2026, 12, 25));
  }
}
