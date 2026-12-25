package micropolisj.presentation.client.score.recording;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import micropolisj.gameplay.replay.ReplayException;
import micropolisj.gameplay.replay.SimulationVersion;
import micropolisj.presentation.client.persistence.CompanionFile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A run that is saved, closed and continued. */
class KeptMovesTest {

  @TempDir private Path dir;
  private SavedTown town;
  private TownFiles files;
  private File file;

  @BeforeEach
  void saveARun() {
    town = new SavedTown(dir).founded();
    files = town.getFiles();
    file = files.file("town.cty");
    town.build(10);
    files.saveAs(file);
  }

  @Test
  void theFileIsReplayedFromTheFirstWeekAfterTwoReloads() throws ReplayException {
    files.open(file);
    town.build(30);
    files.save();
    files.open(file);
    town.build(50);
    files.save();

    assertThat(KeptRuns.replayed(file.toPath())).isEqualTo(town.played());
  }

  @Test
  void theFramesPlayedAfterTheLastSaveStayInTheFramesOfTheNext() throws ReplayException {
    town.run(123);
    files.save();
    files.open(file);
    town.run(77);
    files.save();

    assertThat(KeptRuns.replayed(file.toPath())).isEqualTo(town.played());
  }

  @Test
  void savingUnderAnotherNameKeepsTheMovesWithBothFiles() throws ReplayException {
    File copy = files.file("copy.cty");
    files.open(file);
    files.saveAs(copy);

    assertThat(
            KeptRuns.beside(file.toPath()).isPresent()
                && KeptRuns.beside(copy.toPath()).isPresent())
        .isTrue();
  }

  @Test
  void anAutosaveHasTheMovesOfItsCity() throws ReplayException {
    town.run(100);
    Path autosave = files.autosaved();

    assertThat(KeptRuns.replayed(autosave)).isEqualTo(town.played());
  }

  @Test
  void aScenarioIsReplayedAfterAReload() throws ReplayException {
    files.getCityFiles().getScenarios().load();
    town.build(10);
    File scenario = files.file("bern.cty");
    files.saveAs(scenario);
    files.open(scenario);
    town.build(30);
    files.save();

    assertThat(KeptRuns.replayed(scenario.toPath())).isEqualTo(town.played());
  }

  @Test
  void theMovesFileHoldsTheNumberOfTheSimulation() {
    assertThat(KeptRuns.beside(file.toPath()))
        .get()
        .satisfies(saved -> assertThat(saved.simulation()).isEqualTo(SimulationVersion.CURRENT));
  }

  @Test
  void aCopyOfBothFilesGoesOnWithTheRun() throws IOException {
    File copy = files.file("renamed.cty");
    Files.copy(file.toPath(), copy.toPath());
    Files.copy(
        CompanionFile.MOVES.nextTo(file.toPath()),
        CompanionFile.MOVES.nextTo(copy.toPath()),
        StandardCopyOption.REPLACE_EXISTING);

    files.open(copy);

    assertThat(town.getRecorder().getRecord()).isPresent();
  }
}
