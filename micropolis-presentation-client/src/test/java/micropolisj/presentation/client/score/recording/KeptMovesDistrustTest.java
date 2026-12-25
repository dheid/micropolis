package micropolisj.presentation.client.score.recording;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import micropolisj.gameplay.move.CloseReason;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.gameplay.replay.SimulationVersion;
import micropolisj.presentation.client.persistence.CompanionFile;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Moves that do not fit the city that is opened are not taken. */
class KeptMovesDistrustTest {

  @TempDir private Path dir;
  private SavedTown town;
  private TownFiles files;
  private File file;
  private Path moves;

  @BeforeEach
  void saveARun() {
    town = new SavedTown(dir).founded();
    files = town.getFiles();
    file = files.file("town.cty");
    town.build(10);
    files.saveAs(file);
    moves = CompanionFile.MOVES.nextTo(file.toPath());
  }

  private void rewrite(int simulation, RunRecord run) throws IOException {
    MoveFile.write(new SavedRun(simulation, run), Files.readAllBytes(file.toPath()), moves);
  }

  private RunRecord keptRun() {
    return KeptRuns.beside(file.toPath()).orElseThrow().run();
  }

  private @Nullable CloseReason closeReasonAfterOpening() {
    files.open(file);
    return town.getRecorder().getLog().orElseThrow().getCloseReason().orElse(null);
  }

  @Test
  void anotherNumberOfTheSimulationClosesTheLog() throws IOException {
    rewrite(SimulationVersion.CURRENT + 1, keptRun());

    assertThat(closeReasonAfterOpening()).isEqualTo(CloseReason.UNKNOWN_CHANGE);
  }

  @Test
  void theMovesOfAnotherCityAreNotUsed() throws IOException {
    Path kept = Files.copy(moves, dir.resolve("kept.moves"));
    town.run(50);
    files.save();
    Files.move(kept, moves, StandardCopyOption.REPLACE_EXISTING);

    assertThat(closeReasonAfterOpening()).isEqualTo(CloseReason.UNKNOWN_CHANGE);
  }

  @Test
  void aDamagedFileDoesNotStopTheCityFromOpening() throws IOException {
    Files.writeString(moves, "MPMV but nothing more");

    assertThat(files.open(file)).isCompletedWithValue(true);
  }

  @Test
  void aCityWhoseRunWasChangedIsNotBelieved() throws IOException {
    RunRecord run = keptRun();
    rewrite(
        SimulationVersion.CURRENT,
        new RunRecord(
            run.start(),
            run.scenario(),
            run.seed() + 1,
            run.id(),
            run.level(),
            run.mode(),
            run.rules(),
            run.moves(),
            run.framesAfter()));

    assertThat(closeReasonAfterOpening()).isEqualTo(CloseReason.UNKNOWN_CHANGE);
  }

  @Test
  void savingAClosedLogRemovesTheMovesFile() throws IOException {
    town.run(50);
    Files.delete(moves);
    files.open(file);
    Files.writeString(moves, "left over");
    files.save();

    assertThat(moves).doesNotExist();
  }
}
