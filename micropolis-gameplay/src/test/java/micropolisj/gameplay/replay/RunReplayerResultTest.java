package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.move.KeywordMove;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.ReloadMove;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class RunReplayerResultTest {

  /** Bern is won by calm streets after ten years, which an empty city has. */
  private static final Scenario WINNABLE = Scenario.BERN;

  private static final long ELEVEN_YEARS = 11L * RandomPlayer.FRAMES_PER_YEAR;

  private static byte[] mapFile() {
    City drawn = new City(new Random(3));
    new MapGenerator(drawn.getCityMap(), drawn.getRandom(), drawn.getMapEvents()).generateNewCity();
    return drawn.getStorage().toBytes();
  }

  private static RunRecord scenario(List<LoggedMove> moves, long framesAfter) {
    return new RunRecord(
        RunStart.SCENARIO, WINNABLE, 12, 13, 0, GameMode.CLASSIC, Set.of(), moves, framesAfter);
  }

  private static RunReplayer replayer() {
    byte[] file = mapFile();
    return new RunReplayer(scenario -> new ByteArrayInputStream(file));
  }

  @Test
  void hearsTheWinOfAScenarioAfterAReload() throws ReplayException {
    RunReplayer replayer = replayer();
    City opened = new City(new Random(0));
    City before = replayer.play(scenario(List.of(), 100), () -> false).getCity();
    ReloadMove reload = reloadOf(before, opened);

    ReplayResult result =
        replayer.replay(scenario(List.of(new LoggedMove(100, reload)), ELEVEN_YEARS), () -> false);

    assertThat(result.scenarioWin()).isNotNull();
  }

  private static ReloadMove reloadOf(City city, City opened) {
    try {
      opened.getStorage().open(new ByteArrayInputStream(ReplayForm.bytesOf(city)));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return ReloadMove.opening(5, ReplayForm.bytesOf(opened));
  }

  @Test
  void givesTheRunWithAllItsYears() throws ReplayException {
    ReplayResult result = replayer().replay(scenario(List.of(), ELEVEN_YEARS), () -> false);

    assertThat(result.run().years()).hasSize(11);
  }

  @Test
  void stopsWhenTheCallerWantsIt() {
    AtomicInteger asked = new AtomicInteger();

    ReplayException stopped =
        catchThrowableOfType(
            ReplayException.class,
            () ->
                replayer()
                    .replay(scenario(List.of(), ELEVEN_YEARS), () -> asked.incrementAndGet() > 10));

    assertThat(stopped.getProblem()).isEqualTo(ReplayProblem.STOPPED);
  }

  @Test
  void asksToStopBetweenTheMovesOfOneFrame() {
    AtomicInteger asked = new AtomicInteger();
    LoggedMove move = new LoggedMove(0, new KeywordMove());

    ReplayException stopped =
        catchThrowableOfType(
            ReplayException.class,
            () ->
                replayer()
                    .replay(
                        scenario(List.of(move, move, move), 0), () -> asked.incrementAndGet() > 2));

    assertThat(stopped.getProblem()).isEqualTo(ReplayProblem.STOPPED);
  }
}
