package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Opening a file that is older than what its run had reached. */
class CityFilesSeenRunsTest {
  private static final String TOWN = "town.cty";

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

  /** A file of the run as it was after five years, which this game never wrote. */
  private static File olderFile(CityFilesFixture game) throws IOException {
    game.getSecond().getRun().begin(run(5));
    File older = game.file("older.cty");
    CityFilesFixture.writeCity(older, game.getSecond());
    return older;
  }

  private static void saveAfterEightYears(CityFilesFixture game, File file) {
    game.getFirst().getRun().begin(run(8));
    game.getPrompts().setFileToSave(Optional.of(file));
    game.getFiles().saveAs();
  }

  private static Set<RunAid> aidsOfTheShownCity(CityFilesFixture game) {
    return game.getHost().city().getRun().getState().orElseThrow().aids();
  }

  @Test
  void countsAnOlderFileAsGoingBack() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    File older = olderFile(game);
    saveAfterEightYears(game, game.file(TOWN));

    game.getFiles().openRecent(older);

    assertThat(aidsOfTheShownCity(game)).containsExactly(RunAid.WENT_BACK);
  }

  @Test
  void takesTheLatestFileAgainAsItIs() {
    CityFilesFixture game = new CityFilesFixture(dir);
    File latest = game.file(TOWN);
    saveAfterEightYears(game, latest);

    game.getFiles().openRecent(latest);

    assertThat(aidsOfTheShownCity(game)).isEmpty();
  }

  @Test
  void countsAnOlderFileAsGoingBackAfterSavingToTheSameFileAgain() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    File older = olderFile(game);
    saveAfterEightYears(game, game.file(TOWN));
    game.getFiles().save();

    game.getFiles().openRecent(older);

    assertThat(aidsOfTheShownCity(game)).containsExactly(RunAid.WENT_BACK);
  }

  @Test
  void doesNotCountAFailedSave() throws IOException {
    CityFilesFixture game = new CityFilesFixture(dir);
    File older = olderFile(game);
    Path blocked = Files.writeString(dir.resolve("blocked"), "a file, no folder");
    saveAfterEightYears(game, blocked.resolve("town.cty").toFile());
    game.getChanges().saved();

    game.getFiles().openRecent(older);

    assertThat(aidsOfTheShownCity(game)).isEmpty();
  }

  @Test
  void showsACityOnlyOnceTheHighscoresAreRead() throws IOException {
    Queue<Runnable> writer = new ArrayDeque<>();
    CityFilesFixture game = new CityFilesFixture(dir, writer::add);

    game.getFiles().openRecent(olderFile(game));

    assertThat(game.getHost().city()).isSameAs(game.getFirst());
  }
}
