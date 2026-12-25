package micropolisj.presentation.client.score.keeping;

import static micropolisj.presentation.client.score.keeping.RecordSamples.TEN_YEARS;
import static micropolisj.presentation.client.score.keeping.RecordSamples.entry;
import static micropolisj.presentation.client.score.keeping.RecordSamples.open;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class KeptRecordsLimitTest {

  @TempDir private Path folder;

  private static Submission published(long runId, SubmissionState state) {
    return new Submission(
        runId,
        TEN_YEARS,
        100,
        "11111111-2222-3333-4444-" + String.format(Locale.ROOT, "%012d", runId),
        "a".repeat(64),
        state);
  }

  /** Fills the folder with the records of the runs 1 to 50, run 1 the oldest. */
  private KeptRecords full(List<Submission> publications) throws IOException {
    KeptRecords records = new KeptRecords(folder, Runnable::run);
    for (int run = 1; run <= 50; run++) {
      records.keep(entry(run), open(), publications);
      Files.setLastModifiedTime(file(run), FileTime.from(Instant.ofEpochSecond(run)));
    }
    return records;
  }

  private Path file(long run) {
    return folder.resolve("scores/" + run + "-after-10-years.moves");
  }

  private List<Long> missing() {
    List<Long> missing = new ArrayList<>();
    for (long run = 1; run <= 51; run++) {
      if (Files.notExists(file(run))) {
        missing.add(run);
      }
    }
    return missing;
  }

  @Test
  void dropsTheOldestBeyondFifty() throws IOException {
    full(List.of()).keep(entry(51), open(), List.of());

    assertThat(missing()).containsExactly(1L);
  }

  @Test
  void dropsTheOldestThatIsNotPublished() throws IOException {
    List<Submission> publications =
        List.of(published(1, SubmissionState.TAKEN), published(2, SubmissionState.UNCONFIRMED));

    full(publications).keep(entry(51), open(), publications);

    assertThat(missing()).containsExactly(3L);
  }

  @ParameterizedTest
  @EnumSource(names = "UNCONFIRMED", mode = EnumSource.Mode.EXCLUDE)
  void dropsOneOfWhichTheServerAnsweredBeforeOneItMayNotHave(SubmissionState state)
      throws IOException {
    List<Submission> publications = new ArrayList<>();
    publications.add(published(1, SubmissionState.UNCONFIRMED));
    for (int run = 2; run <= 50; run++) {
      publications.add(published(run, state));
    }

    full(publications).keep(entry(51), open(), publications);

    assertThat(missing()).containsExactly(2L);
  }

  @Test
  void dropsOneThatTheServerHasIfAllArePublished() throws IOException {
    List<Submission> publications = new ArrayList<>();
    publications.add(published(1, SubmissionState.UNCONFIRMED));
    for (int run = 2; run <= 50; run++) {
      publications.add(published(run, SubmissionState.TAKEN));
    }

    full(publications).keep(entry(51), open(), publications);

    assertThat(missing()).containsExactly(2L);
  }
}
