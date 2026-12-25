package micropolisj.presentation.client.score.keeping;

import static micropolisj.presentation.client.score.keeping.RecordSamples.entry;
import static micropolisj.presentation.client.score.keeping.RecordSamples.open;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class KeptRecordsForgetTest {

  @TempDir private Path folder;

  private KeptRecords records() {
    return new KeptRecords(folder, Runnable::run);
  }

  @Test
  void forgetsTheRecord() {
    records().keep(entry(1), open(), List.of());

    records().forget(entry(1));

    assertThat(folder.resolve("scores")).isEmptyDirectory();
  }

  @Test
  void forgetsThatTheLogWasClosed() {
    records().keep(entry(1), Optional.empty(), List.of());

    records().forget(entry(1));

    assertThat(folder.resolve("scores")).isEmptyDirectory();
  }

  @Test
  void leavesTheRecordWhenAnAidedResultOfTheRunGoes() {
    records().keep(entry(1), open(), List.of());

    records().forget(entry(1, 100, RecordSamples.board(/* aided= */ true)));

    assertThat(folder.resolve("scores/1-after-10-years.moves")).exists();
  }
}
