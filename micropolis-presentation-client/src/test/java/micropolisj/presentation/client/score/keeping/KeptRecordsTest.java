package micropolisj.presentation.client.score.keeping;

import static com.google.common.base.Preconditions.checkNotNull;
import static micropolisj.presentation.client.score.keeping.RecordSamples.entry;
import static micropolisj.presentation.client.score.keeping.RecordSamples.open;
import static micropolisj.presentation.client.score.keeping.RecordSamples.sent;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import micropolisj.presentation.client.score.ScoreEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KeptRecordsTest {

  @TempDir private Path folder;

  private KeptRecords records() {
    return new KeptRecords(folder, Runnable::run);
  }

  private KeptRecord read(ScoreEntry entry) {
    return records().read(entry).toCompletableFuture().join();
  }

  private byte[] movesOf(ScoreEntry entry) throws IOException {
    return checkNotNull(read(entry).moves()).read();
  }

  @Test
  void keepsTheRecordInAFileNamedByRunAndCategory() {
    records().keep(entry(-4), open(), List.of());

    assertThat(folder.resolve("scores/-4-after-10-years.moves")).exists();
  }

  @Test
  void readsTheRecordAsTheServerTakesIt() throws IOException {
    records().keep(entry(1), open(), List.of());

    assertThat(movesOf(entry(1))).isEqualTo(sent());
  }

  @Test
  void remembersThatTheLogWasClosed() {
    records().keep(entry(1), Optional.empty(), List.of());

    assertThat(read(entry(1))).isEqualTo(new KeptRecord(/* logClosed= */ true, null));
  }

  @Test
  void hasNothingForAResultOfWhichNothingWasKept() {
    assertThat(read(entry(1))).isEqualTo(new KeptRecord(/* logClosed= */ false, null));
  }

  @Test
  void dropsTheEarlierRecordOfAResultWithAClosedLog() throws IOException {
    records().keep(entry(1), open(), List.of());
    records().keep(entry(1), Optional.empty(), List.of());

    assertThat(Files.exists(folder.resolve("scores/1-after-10-years.moves"))).isFalse();
  }
}
