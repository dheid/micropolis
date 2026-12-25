package micropolisj.presentation.client.score.keeping;

import com.google.common.io.ByteSource;
import com.google.common.io.MoreFiles;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.gameplay.replay.MoveCodec;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.gameplay.replay.SimulationVersion;
import micropolisj.presentation.client.score.ScoreCategory;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The records of the runs of the results, kept so that they can be published later, as files {@code
 * scores/<run id>-<category>.moves} in the folder of the game. A file {@code .closed} instead says
 * that the run could no longer be replayed. Aided results have neither. All work is done on the
 * writer of the list, one task after the other.
 */
public final class KeptRecords {

  private static final Logger LOG = LoggerFactory.getLogger(KeptRecords.class);

  private static final int MOST = 50;

  private static final String RECORD = ".moves";

  private static final String CLOSED = ".closed";

  private final Path folder;

  private final Executor writer;

  KeptRecords(Path gameFolder, Executor writer) {
    folder = gameFolder.resolve("scores");
    this.writer = writer;
  }

  /**
   * Keeps what the run of the result was at the moment it was reached.
   *
   * @param record the record of the run, empty if its log is closed
   * @param publications what was published, which decides what is dropped beyond 50 records
   */
  public void keep(
      ScoreEntry entry, Optional<RunRecord> record, Collection<Submission> publications) {
    if (entry.board().aided()) {
      return;
    }
    String name = nameOf(entry.runId(), entry.board().category());
    // records that the server has can go first, those it may not have are needed to send again
    Map<String, Integer> worth =
        publications.stream()
            .collect(
                Collectors.toMap(
                    publication ->
                        nameOf(publication.runId(), publication.board().category()) + RECORD,
                    publication -> publication.state() == SubmissionState.UNCONFIRMED ? 2 : 1,
                    Math::max));
    writer.execute(() -> write(name, record, file -> worth.getOrDefault(file, 0)));
  }

  /** Removes what was kept for the result. */
  public void forget(ScoreEntry entry) {
    if (entry.board().aided()) {
      return;
    }
    String name = nameOf(entry.runId(), entry.board().category());
    writer.execute(() -> delete(name + RECORD, name + CLOSED));
  }

  /** What was kept for the result. */
  public CompletionStage<KeptRecord> read(ScoreEntry entry) {
    String name = nameOf(entry.runId(), entry.board().category());
    return CompletableFuture.supplyAsync(() -> readNow(name), writer);
  }

  private static String nameOf(long runId, ScoreCategory category) {
    return runId + "-" + category.name().toLowerCase(Locale.ROOT).replace('_', '-');
  }

  private void write(String name, Optional<RunRecord> record, ToIntFunction<String> worth) {
    try {
      Files.createDirectories(folder);
      if (record.isEmpty()) {
        delete(name + RECORD);
        AtomicFile.write(folder.resolve(name + CLOSED), out -> {});
        return;
      }
      byte[] moves = MoveCodec.encode(new SavedRun(SimulationVersion.CURRENT, record.get()));
      delete(name + CLOSED);
      AtomicFile.write(folder.resolve(name + RECORD), out -> out.write(moves));
      dropBeyondLimit(name + RECORD, worth);
    } catch (IOException e) {
      LOG.warn("Cannot keep the record of a result", e);
    }
  }

  private void dropBeyondLimit(String written, ToIntFunction<String> worth) throws IOException {
    List<Path> records;
    try (Stream<Path> files = Files.list(folder)) {
      records = files.filter(file -> file.toString().endsWith(RECORD)).toList();
    }
    if (records.size() <= MOST) {
      return;
    }
    Comparator<Path> leastWorthFirst =
        Comparator.comparingInt((Path file) -> worth.applyAsInt(nameOfFile(file)))
            .thenComparing(KeptRecords::changed)
            .thenComparing(KeptRecords::nameOfFile);
    records.stream()
        .filter(file -> !nameOfFile(file).equals(written))
        .sorted(leastWorthFirst)
        .limit(records.size() - (long) MOST)
        .forEach(file -> delete(nameOfFile(file)));
  }

  private static String nameOfFile(Path file) {
    return String.valueOf(file.getFileName());
  }

  private static FileTime changed(Path file) {
    try {
      return Files.getLastModifiedTime(file);
    } catch (IOException e) {
      // an unreadable one is the first to go
      return FileTime.fromMillis(0);
    }
  }

  private void delete(String... names) {
    for (String name : names) {
      try {
        Files.deleteIfExists(folder.resolve(name));
      } catch (IOException e) {
        LOG.warn("Cannot remove the record of a result", e);
      }
    }
  }

  private KeptRecord readNow(String name) {
    Path file = folder.resolve(name + RECORD);
    if (Files.notExists(file)) {
      return new KeptRecord(Files.exists(folder.resolve(name + CLOSED)), null);
    }
    try {
      // one byte more than the server takes shows that it is too large
      byte[] moves = MoreFiles.asByteSource(file).slice(0, MoveCodec.MAX_BYTES + 1L).read();
      return new KeptRecord(/* logClosed= */ false, ByteSource.wrap(moves));
    } catch (IOException e) {
      LOG.warn("Cannot read the record of a result", e);
      return new KeptRecord(/* logClosed= */ false, null);
    }
  }
}
