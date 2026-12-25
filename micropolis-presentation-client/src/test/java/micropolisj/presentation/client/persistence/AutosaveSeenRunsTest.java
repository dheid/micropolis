package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Collections;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.City;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** An autosave counts as much as a save of the player. */
class AutosaveSeenRunsTest {
  private final MutableClock clock = new MutableClock();

  @TempDir private Path dir;

  private static RunState run(int years) {
    return new RunState(
        7,
        RunStart.NEW_MAP,
        5,
        0,
        0,
        GameMode.MODERN,
        Set.of(),
        Collections.nCopies(years, new RunYear(100, 500)));
  }

  private void autosaveAfterEightYears(CityFilesFixture game, Path folder) {
    Autosave autosave =
        new Autosave(
            () -> new AutosaveFolder(folder),
            clock,
            Runnable::run,
            () -> game.getFirst().getStorage(),
            () -> cityFile -> {},
            () -> game.getSeenRuns().savingElsewhere(game.getFirst().getRun()),
            () -> true);
    game.getFirst().getRun().begin(run(8));
    clock.advance(Duration.ofMinutes(5));
    autosave.cityChanged();
  }

  private void restore(CityFilesFixture game, File file) {
    game.getPrompts().setAutosaveToOpen(Optional.of(file));
    new AutosaveRestore(
            game.getFiles(),
            new Autosave(
                () -> new AutosaveFolder(dir),
                clock,
                Runnable::run,
                () -> game.getHost().city().getStorage(),
                () -> cityFile -> {},
                () -> () -> {},
                () -> false),
            new CityReader(() -> new City(new Random(4)), game.getSeenRuns()),
            game.getPrompts(),
            game.getPause(),
            game.getChanges(),
            game.getTimelines())
        .choose();
  }

  private static Set<RunAid> aidsOfTheShownCity(CityFilesFixture game) {
    return game.getHost().city().getRun().getState().orElseThrow().aids();
  }

  @Test
  void takesTheLatestAutosaveAsItIs() {
    CityFilesFixture game = new CityFilesFixture(dir);
    autosaveAfterEightYears(game, dir);

    restore(game, dir.resolve("autosave-1.cty").toFile());

    assertThat(aidsOfTheShownCity(game)).isEmpty();
  }

  @Test
  void countsAnOlderFileAsGoingBackAfterAnAutosave() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    autosaveAfterEightYears(game, dir);
    game.getSecond().getRun().begin(run(5));
    File older = game.file("older.cty");
    CityFilesFixture.writeCity(older, game.getSecond());

    restore(game, older);

    assertThat(aidsOfTheShownCity(game)).containsExactly(RunAid.WENT_BACK);
  }

  @Test
  void doesNotCountAFailedAutosave() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    autosaveAfterEightYears(game, Files.writeString(dir.resolve("blocked"), "a file, no folder"));
    game.getSecond().getRun().begin(run(5));
    File older = game.file("older.cty");
    CityFilesFixture.writeCity(older, game.getSecond());

    restore(game, older);

    assertThat(aidsOfTheShownCity(game)).isEmpty();
  }
}
