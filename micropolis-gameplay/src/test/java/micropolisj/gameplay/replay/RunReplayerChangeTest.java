package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.hash.Hashing;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.ToolMove;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** A record that was changed afterwards does not give the result of the one that was played. */
class RunReplayerChangeTest {

  private static RunRecord played;
  private static String outcome;

  @BeforeAll
  static void play() {
    played = new RandomPlayer(8).play(2).record();
    outcome = outcomeOf(played);
  }

  /** The city that the record leads to, or why it leads to none. */
  private static String outcomeOf(RunRecord record) {
    try {
      ReplayedCity city =
          new RunReplayer(scenario -> InputStream.nullInputStream()).play(record, () -> false);
      return Hashing.sha256().hashBytes(ReplayForm.bytesOf(city.getCity())).toString();
    } catch (ReplayException e) {
      return e.getProblem().name();
    }
  }

  private static RunRecord changed(long seed, List<LoggedMove> moves, long framesAfter) {
    return new RunRecord(
        played.start(),
        played.scenario(),
        seed,
        played.id(),
        played.level(),
        played.mode(),
        played.rules(),
        moves,
        framesAfter);
  }

  private static List<LoggedMove> withTheFirstStrokeShifted() {
    List<LoggedMove> moves = new ArrayList<>(played.moves());
    int first = 0;
    while (!(moves.get(first).move() instanceof ToolMove)) {
      first++;
    }
    LoggedMove logged = moves.get(first);
    ToolMove stroke = (ToolMove) logged.move();
    ToolMove shifted =
        new ToolMove(
            stroke.tool(),
            stroke.startX() + 1,
            stroke.startY() + 1,
            stroke.endX() + 1,
            stroke.endY() + 1,
            stroke.straight());
    moves.set(first, new LoggedMove(logged.framesSince(), shifted));
    return moves;
  }

  @Test
  void seesAChangedCoordinate() {
    RunRecord record = changed(played.seed(), withTheFirstStrokeShifted(), played.framesAfter());

    assertThat(outcomeOf(record)).isNotEqualTo(outcome);
  }

  @Test
  void seesAChangedSeed() {
    RunRecord record = changed(played.seed() + 1, played.moves(), played.framesAfter());

    assertThat(outcomeOf(record)).isNotEqualTo(outcome);
  }

  @Test
  void seesAChangedNumberOfFrames() {
    RunRecord record = changed(played.seed(), played.moves(), played.framesAfter() + 32);

    assertThat(outcomeOf(record)).isNotEqualTo(outcome);
  }
}
