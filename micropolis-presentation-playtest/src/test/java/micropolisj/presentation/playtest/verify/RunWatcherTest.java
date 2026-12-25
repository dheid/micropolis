package micropolisj.presentation.playtest.verify;

import static micropolisj.presentation.playtest.verify.Runs.YEAR;
import static micropolisj.presentation.playtest.verify.Runs.newMap;
import static micropolisj.presentation.playtest.verify.Runs.town;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.ReloadMove;
import micropolisj.gameplay.replay.ReplayException;
import micropolisj.gameplay.replay.ReplayForm;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.RunReplayer;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The keeper of the game watches a replay of a city that is opened again. */
class RunWatcherTest {

  private static final RunReplayer REPLAYER =
      new RunReplayer(scenario -> InputStream.nullInputStream());

  private static RunRecord reopened;

  private static RunWatcher watcher;

  private static String watchedHash;

  @BeforeAll
  static void replayWatched() throws ReplayException, IOException {
    List<City> cities = new ArrayList<>();
    REPLAYER.replay(newMap(YEAR, town()), () -> false, cities::add);
    City opened = new City(new Random(0));
    opened.getStorage().open(new ByteArrayInputStream(ReplayForm.bytesOf(cities.getLast())));
    List<LoggedMove> moves = new ArrayList<>(List.of(town()));
    moves.add(new LoggedMove(YEAR, ReloadMove.opening(3, ReplayForm.bytesOf(opened))));
    reopened = newMap(11 * YEAR, moves.toArray(LoggedMove[]::new));
    watcher = new RunWatcher(new TickingClock(Duration.ZERO));
    watchedHash = REPLAYER.replay(reopened, () -> false, watcher).citySha256();
  }

  @Test
  void leavesTheReplayAsItIs() throws ReplayException {
    assertThat(watchedHash).isEqualTo(REPLAYER.replay(reopened, () -> false).citySha256());
  }

  @Test
  void followsTheCityThatIsOpenedAgain() {
    assertThat(
            watcher.entry(
                new ScoreBoard(
                    ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 0, /* aided= */ false)))
        .isPresent();
  }
}
