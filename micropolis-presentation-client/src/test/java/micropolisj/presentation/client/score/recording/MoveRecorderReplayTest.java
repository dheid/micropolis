package micropolisj.presentation.client.score.recording;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.util.Optional;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.replay.ReplayException;
import micropolisj.gameplay.replay.ReplayForm;
import micropolisj.gameplay.replay.ReplayResult;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.RunReplayer;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Plays a city through the classes of the game for some years and replays what was noted. */
class MoveRecorderReplayTest {

  private static final int YEAR = 48 * 16 * 2;
  private static final int YEARS = 5;

  private static RecordedTown town;
  private static ReplayResult replayed;

  @BeforeAll
  static void playAndReplay() throws ReplayException {
    town = new RecordedTown().followed();
    for (int year = 0; year < YEARS; year++) {
      playOneYear(year);
    }
    town.run(100);
    replayed =
        new RunReplayer(scenario -> InputStream.nullInputStream()).replay(record(), () -> false);
  }

  private static void playOneYear(int year) {
    int x = 10 + 18 * year;
    build(x);
    town.run(YEAR / 4);
    // one of the two stays taken back, and the city runs on without it
    town.getTools().undo();
    town.getTools().undo();
    town.run(YEAR / 4);
    town.getTools().redo();
    choose(year);
    town.run(YEAR / 4);
    town.getActions().invoke(year % 2 == 0 ? Disaster.FIRE : Disaster.EARTHQUAKE);
    town.run(YEAR / 4);
  }

  private static void build(int x) {
    for (int y = 10; y < 80; y += 14) {
      town.use(MicropolisTool.BULLDOZER, x, y);
      town.use(MicropolisTool.RESIDENTIAL, x, y);
      town.use(MicropolisTool.PARK, x + 3, y);
      town.getTools().apply(town.stroke(MicropolisTool.ROADS, x - 2, y + 3, x + 12, y + 3));
      town.getTools().apply(town.stroke(MicropolisTool.WIRE, x, y - 3, x + 6, y - 3));
      town.getTools().apply(town.stroke(MicropolisTool.BULLDOZER, x + 8, y - 3, x + 11, y + 1));
    }
    town.use(MicropolisTool.POWERPLANT, x + 7, 90);
  }

  private static void choose(int year) {
    switch (year) {
      case 0 -> town.getActions().toggleAutoBulldoze();
      case 1 -> town.getActions().toggleDisasters();
      case 2 -> town.getActions().setDifficulty(2);
      case 3 -> town.getCity().getSettings().switchRule(CityRule.MUNICIPAL_LOAN, /* on= */ false);
      default -> town.getActions().toggleAutoBudget();
    }
    town.getActions().setSpeed(year % 2 == 0 ? Speed.FAST : Speed.SLOW);
  }

  private static RunRecord record() {
    RunState run = town.getCity().getRun().getState().orElseThrow();
    return new RunRecord(
        run.start(),
        null,
        run.seed(),
        run.id(),
        run.level(),
        run.mode(),
        run.rules(),
        town.logged(),
        town.getRecorder().getLog().orElseThrow().getFramesSinceLastMove());
  }

  @Test
  void theNotedMovesGiveTheSameCity() {
    assertThat(replayed.citySha256()).isEqualTo(ReplayForm.sha256Of(town.getCity()));
  }

  @Test
  void theNotedMovesGiveTheSameRun() {
    assertThat(Optional.of(replayed.run())).isEqualTo(town.getCity().getRun().getState());
  }
}
