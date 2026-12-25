package micropolisj.presentation.playtest.verify;

import static java.nio.charset.StandardCharsets.UTF_8;
import static micropolisj.presentation.playtest.verify.Runs.YEAR;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import micropolisj.gameplay.economy.CityLoan;
import micropolisj.gameplay.persistence.CityFileFormatException;
import micropolisj.gameplay.replay.MoveCodec;
import micropolisj.gameplay.replay.RunReplayer;
import micropolisj.gameplay.replay.SavedRun;
import micropolisj.gameplay.replay.SimulationVersion;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.scenario.ShippedScenario;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/**
 * Records ten years of a town, for {@code score-server/checker/test.sh}, which needs runs that this
 * very game accepts. Run it with {@code RECORD_CHECKER_RUN=1 ./gradlew
 * :micropolis-presentation-playtest:test --tests '*CheckerRunRecorderTest' --rerun}; it writes
 * {@code town.moves} and {@code town.value} into {@code build/checker-run}, and in {@code
 * town-<n>.moves} the same town played a little longer, because a list takes a record once. Without
 * the variable it is skipped.
 */
@EnabledIfEnvironmentVariable(named = "RECORD_CHECKER_RUN", matches = "1")
class CheckerRunRecorderTest {

  /** Relative to the module, where the tests run. */
  private static final Path OUTPUT = Path.of("build", "checker-run");

  private static final int YEARS = 10;

  private static final int LONGER_RUNS = 15;

  @Test
  void recordsARunForTheTestOfTheChecker() throws Exception {
    PlayedCity town = town();
    byte[] record = encoded(town);
    // the value of the entry that the game would keep, which is what the checker compares
    RunWatcher watcher = new RunWatcher(new TickingClock(Duration.ZERO));
    new RunReplayer(ShippedScenario::shippedFile)
        .replay(MoveCodec.decode(record).run(), () -> false, watcher);
    int points =
        watcher
            .entry(
                new ScoreBoard(
                    ScoreCategory.AFTER_10_YEARS, "", GameMode.MODERN, 0, /* aided= */ false))
            .orElseThrow()
            .value();
    Files.createDirectories(OUTPUT);
    Files.write(OUTPUT.resolve("town.moves"), record);
    Files.writeString(OUTPUT.resolve("town.value"), points + "\n", UTF_8);
    for (int longer = 1; longer <= LONGER_RUNS; longer++) {
      town.run(1);
      Files.write(OUTPUT.resolve("town-" + longer + ".moves"), encoded(town));
    }

    assertThat(points).isPositive();
  }

  private static byte[] encoded(PlayedCity town) throws CityFileFormatException {
    return MoveCodec.encode(new SavedRun(SimulationVersion.CURRENT, town.record()));
  }

  /** The town of {@link TownPlan} for ten years, and one more until the game has seen them. */
  private static PlayedCity town() {
    PlayedCity town = Foundings.newMap();
    town.budget().getLoan().borrow(CityLoan.CREDIT_LIMIT);
    for (int year = 0; year < YEARS; year++) {
      build(town, year);
      town.run(YEAR);
    }
    town.runUntilYears(YEARS);
    town.run(YEAR);
    return town;
  }

  private static void build(PlayedCity town, int year) {
    for (TownStroke stroke : TownPlan.strokes()) {
      if (stroke.year() == year) {
        town.getHand().stroke(stroke.tool(), stroke.x(), stroke.y(), stroke.endX(), stroke.endY());
      }
    }
  }
}
