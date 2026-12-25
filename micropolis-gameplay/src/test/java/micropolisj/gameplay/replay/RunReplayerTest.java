package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.move.CaptureMove;
import micropolisj.gameplay.move.DisasterCaptureMove;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.move.KeywordMove;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.gameplay.move.RedoMove;
import micropolisj.gameplay.move.ReloadMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.move.UndoMove;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** A record of ten years of a player who does a bit of everything. */
class RunReplayerTest {

  private static RecordedPlayer player;
  private static City replayed;

  @BeforeAll
  static void playAndReplay() throws ReplayException {
    player = new RandomPlayer(8).play(10);
    replayed =
        new RunReplayer(scenario -> InputStream.nullInputStream())
            .play(player.record(), () -> false)
            .getCity();
  }

  @Test
  void replaysTenYearsToTheSameCity() {
    assertThat(ReplayForm.bytesOf(replayed)).isEqualTo(ReplayForm.bytesOf(player.getCity()));
  }

  @Test
  void tellsTheHashOfTheFinalCity() throws ReplayException {
    ReplayResult result =
        new RunReplayer(scenario -> InputStream.nullInputStream())
            .replay(player.record(), () -> false);

    assertThat(result.citySha256()).isEqualTo(ReplayForm.sha256Of(player.getCity()));
  }

  @Test
  void computesTheSameRun() {
    assertThat(replayed.getRun().getState()).isEqualTo(player.getCity().getRun().getState());
  }

  @Test
  void playsEveryKindOfMove() {
    assertThat(player.record().moves())
        .extracting(logged -> (Object) logged.move().getClass())
        .contains(
            ToolMove.class,
            UndoMove.class,
            RedoMove.class,
            OptionsMove.class,
            RatesMove.class,
            LoanMove.class,
            DisasterMove.class,
            DisasterCaptureMove.class,
            KeywordMove.class,
            CaptureMove.class,
            ReloadMove.class);
  }
}
