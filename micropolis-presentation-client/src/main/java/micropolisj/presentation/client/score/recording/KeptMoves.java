package micropolisj.presentation.client.score.recording;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.LongSupplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.replay.ReplayForm;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.gameplay.replay.SimulationVersion;
import micropolisj.presentation.client.persistence.CompanionFile;
import micropolisj.presentation.client.persistence.KeptTimeline;
import micropolisj.presentation.client.persistence.TimelineStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Keeps the moves of the played run next to its city file and lets the run go on when the city is
 * opened. A run that cannot go on stays a run, but its log is closed.
 */
@RequiredArgsConstructor
public final class KeptMoves implements TimelineStore {

  private static final Logger LOG = LoggerFactory.getLogger(KeptMoves.class);

  private final MoveRecorder recorder;

  /** The seeds that chance follows after a run was opened again. */
  private final LongSupplier seeds;

  @Override
  public KeptTimeline snapshot() {
    Optional<RunRecord> run = recorder.getRecord();
    return cityFile -> keep(run, cityFile);
  }

  @Override
  public void saved(Path cityFile) {
    keep(recorder.getRecord(), cityFile);
  }

  @Override
  public void opened(Path cityFile) {
    try {
      resume(Files.readAllBytes(cityFile), CompanionFile.MOVES.nextTo(cityFile));
    } catch (IOException e) {
      LOG.warn("Cannot read the moves of {}", cityFile, e);
    }
  }

  private void resume(byte[] city, Path file) throws IOException {
    Optional<SavedRun> saved =
        MoveFile.read(city, file).filter(kept -> kept.simulation() == SimulationVersion.CURRENT);
    if (saved.isPresent()) {
      recorder.resume(saved.get().run(), ReplayForm.reopening(city, seeds.getAsLong()));
    }
  }

  /** The city file must hold the city that the moves lead to. */
  private static void keep(Optional<RunRecord> run, Path cityFile) {
    Path file = CompanionFile.MOVES.nextTo(cityFile);
    try {
      if (run.isPresent()) {
        SavedRun saved = new SavedRun(SimulationVersion.CURRENT, run.get());
        MoveFile.write(saved, Files.readAllBytes(cityFile), file);
      } else {
        Files.deleteIfExists(file);
      }
    } catch (IOException e) {
      // what stays of an earlier save no longer fits the city, so the log is closed when opened
      LOG.warn("Cannot keep the moves in {}", file, e);
    }
  }
}
