package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.time.InstantSource;
import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AutosaveTimelineTest {

  @TempDir private Path dir;

  /** An autosave of a city with one kept moment. */
  private void autosave() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    game.getTimelines().stepped();
    new AutosaveFolder(dir)
        .write(game.getFirst().getStorage().toBytes(), game.getTimelines().snapshot());
  }

  private boolean timelineAfterRestoring(String autosave) {
    CityFilesFixture later = new CityFilesFixture(dir);
    later.getPrompts().setAutosaveToOpen(Optional.of(later.file(autosave)));
    Autosave none =
        new Autosave(
            () -> new AutosaveFolder(dir),
            InstantSource.system(),
            Runnable::run,
            () -> later.getHost().city().getStorage(),
            () -> cityFile -> {},
            () -> () -> {},
            () -> false);
    new AutosaveRestore(
            later.getFiles(),
            none,
            new CityReader(() -> new City(new Random(4)), later.getSeenRuns()),
            later.getPrompts(),
            later.getPause(),
            later.getChanges(),
            later.getTimelines())
        .choose();
    return !later.getTimelines().travel().getTimeline().isEmpty();
  }

  @Test
  void restoringAnAutosaveTakesUpItsTimeline() throws IOException {
    autosave();

    assertThat(timelineAfterRestoring("autosave-1.cty")).isTrue();
  }

  @Test
  void anOlderAutosaveKeepsItsTimelineWhenTheNextIsWritten() throws IOException {
    autosave();
    new AutosaveFolder(dir).write(new City(new Random(9)).getStorage().toBytes(), cityFile -> {});

    assertThat(timelineAfterRestoring("autosave-2.cty")).isTrue();
  }
}
