package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ScoreKeeperFollowTest {

  @TempDir private Path folder;

  @Test
  void handsEachCityOnToWhoElseWatchesIt() {
    List<WatchedRun> handedOn = new ArrayList<>();
    ScoreKeeper keeper =
        new ScoreKeeper(
            new KeptScores(folder, Clock.systemUTC(), Runnable::run),
            Clock.systemUTC(),
            result -> {},
            handedOn::add);
    WatchedRun city =
        new WatchedRun(
            new FakeRunCity(folder),
            Optional::empty,
            () -> 0,
            () -> 0L,
            Optional::empty,
            () -> "Springfield",
            state -> {
              throw new UnsupportedOperationException("no result is entered here");
            },
            () -> GameMode.MODERN);

    keeper.follow(city);

    assertThat(handedOn).containsExactly(city);
  }
}
