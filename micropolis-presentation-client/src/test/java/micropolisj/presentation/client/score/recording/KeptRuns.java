package micropolisj.presentation.client.score.recording;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import micropolisj.gameplay.replay.ReplayException;
import micropolisj.gameplay.replay.RunReplayer;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.presentation.client.persistence.CompanionFile;
import micropolisj.presentation.client.scenario.ShippedScenario;

/** Reads what is kept beside city files, as whoever checks a run does. */
final class KeptRuns {

  private KeptRuns() {}

  static Optional<SavedRun> beside(Path cityFile) {
    try {
      return MoveFile.read(Files.readAllBytes(cityFile), CompanionFile.MOVES.nextTo(cityFile));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** The hash of the city that replaying the moves kept beside the file ends with. */
  static String replayed(Path cityFile) throws ReplayException {
    return new RunReplayer(ShippedScenario::shippedFile)
        .replay(beside(cityFile).orElseThrow().run(), () -> false)
        .citySha256();
  }
}
