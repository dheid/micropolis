package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Watching the cities of a replay, of a record that opens its city again. */
class RunReplayerWatcherTest {

  private static final List<City> WATCHED = new ArrayList<>();
  private static ReplayResult result;

  @BeforeAll
  static void replayWatched() throws ReplayException {
    RunRecord record = new RandomPlayer(8).play(10).record();
    result =
        new RunReplayer(scenario -> InputStream.nullInputStream())
            .replay(record, () -> false, WATCHED::add);
  }

  @Test
  void handsOutEveryCityThatIsOpenedAgain() {
    assertThat(WATCHED).hasSizeGreaterThan(1).doesNotHaveDuplicates();
  }

  @Test
  void handsOutTheCityThatEndsTheReplay() {
    assertThat(WATCHED).last().extracting(ReplayForm::sha256Of).isEqualTo(result.citySha256());
  }
}
