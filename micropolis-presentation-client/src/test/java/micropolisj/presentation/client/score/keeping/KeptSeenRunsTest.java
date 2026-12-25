package micropolisj.presentation.client.score.keeping;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.run.CityRun;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** When the runs seen are compared and written. */
class KeptSeenRunsTest {

  @TempDir private Path folder;

  private final Queue<Runnable> writer = new ArrayDeque<>();

  private final Queue<Runnable> ui = new ArrayDeque<>();

  private static CityRun run(int years) {
    CityRun run = new CityRun(new Random(1));
    run.begin(
        new RunState(
            7,
            RunStart.NEW_MAP,
            5,
            0,
            0,
            GameMode.MODERN,
            Set.of(),
            Collections.nCopies(years, new RunYear(100, 500))));
    return run;
  }

  private KeptSeenRuns memory() {
    return new KeptSeenRuns(new KeptScores(folder, Clock.systemUTC(), writer::add), ui::add);
  }

  private static void runAll(Queue<Runnable> tasks) {
    while (!tasks.isEmpty()) {
      tasks.remove().run();
    }
  }

  private void fileThatSaw(int years) throws IOException {
    LocalScores scores = new LocalScores();
    scores.getSeenRuns().keep(7, years);
    new ScoreFile(folder, Clock.systemUTC()).write(scores);
  }

  @Test
  void addsTheAidOnTheUserInterfaceOnceTheFileIsRead() throws IOException {
    fileThatSaw(8);
    CityRun opened = run(5);
    memory().opened(opened);

    runAll(writer);
    runAll(ui);

    assertThat(opened.getState().orElseThrow().aids()).isNotEmpty();
  }

  @Test
  void isNotDoneBeforeTheFileIsRead() {
    assertThat(memory().opened(run(5)).toCompletableFuture()).isNotDone();
  }

  @Test
  void isDoneAtOnceForACityWithoutARun() {
    assertThat(memory().opened(new CityRun(new Random(1))).toCompletableFuture()).isDone();
  }

  @Test
  void writesTheFileWhenTheNumberRises() {
    KeptSeenRuns memory = memory();
    runAll(writer);

    memory.saving(run(8)).run();
    runAll(writer);

    assertThat(new ScoreFile(folder, Clock.systemUTC()).read().getSeenRuns().isBehind(7, 7))
        .isTrue();
  }

  @Test
  void writesNothingWhenTheNumberDoesNotRise() throws IOException {
    fileThatSaw(8);
    KeptSeenRuns memory = memory();
    runAll(writer);

    memory.saving(run(8)).run();

    assertThat(writer).isEmpty();
  }

  @Test
  void takesTheYearsOfTheMomentTheCityWasTaken() {
    KeptSeenRuns memory = memory();
    runAll(writer);
    CityRun played = run(5);
    Runnable written = memory.saving(played);
    played.begin(run(8).getState().orElseThrow());

    written.run();
    memory.opened(played);

    assertThat(played.getState().orElseThrow().aids()).isEmpty();
  }

  @Test
  void leavesRememberingFromTheWriterToTheUserInterface() {
    KeptSeenRuns memory = memory();
    runAll(writer);

    memory.savingElsewhere(run(8)).run();

    assertThat(ui).hasSize(1);
  }
}
