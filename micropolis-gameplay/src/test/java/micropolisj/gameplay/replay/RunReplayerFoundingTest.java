package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class RunReplayerFoundingTest {

  private static final int FRAMES = 3200;

  private static byte[] scenarioFile() {
    City drawn = new City(new Random(3));
    new MapGenerator(drawn.getCityMap(), drawn.getRandom(), drawn.getMapEvents()).generateNewCity();
    return drawn.getStorage().toBytes();
  }

  private static RunRecord scenarioRecord() {
    return new RunRecord(
        RunStart.SCENARIO,
        Scenario.DULLSVILLE,
        12,
        13,
        GameLevel.MIN_LEVEL,
        GameMode.DEFAULT,
        Set.of(),
        List.of(),
        FRAMES);
  }

  @Test
  void leavesTheCityAsTheGameDoesWithoutMoves() throws ReplayException {
    RecordedPlayer player = new RecordedPlayer(21, GameMode.MODERN, 1);
    player.run(FRAMES);

    City replayed =
        new RunReplayer(scenario -> InputStream.nullInputStream())
            .play(player.record(), () -> false)
            .getCity();

    assertThat(ReplayForm.bytesOf(replayed)).isEqualTo(ReplayForm.bytesOf(player.getCity()));
  }

  @Test
  void computesTheRunOfTheGame() throws ReplayException {
    RecordedPlayer player = new RecordedPlayer(21, GameMode.CLASSIC, 2);
    player.run(FRAMES);

    City replayed =
        new RunReplayer(scenario -> InputStream.nullInputStream())
            .play(player.record(), () -> false)
            .getCity();

    assertThat(replayed.getRun().getState()).isEqualTo(player.getCity().getRun().getState());
  }

  @Test
  void startsAScenarioFromItsFile() throws ReplayException, IOException {
    byte[] file = scenarioFile();
    City played = new City(new Random(99));
    played.getStorage().openScenario(new ByteArrayInputStream(file), Scenario.DULLSVILLE);
    played.getRun().plant(12);
    for (int i = 0; i < FRAMES; i++) {
      played.getSimulation().step().animate();
    }

    City replayed =
        new RunReplayer(scenario -> new ByteArrayInputStream(file))
            .play(scenarioRecord(), () -> false)
            .getCity();

    assertThat(ReplayForm.bytesOf(replayed)).isEqualTo(ReplayForm.bytesOf(played));
  }
}
