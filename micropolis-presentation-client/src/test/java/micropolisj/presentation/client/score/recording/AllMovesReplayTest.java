package micropolisj.presentation.client.score.recording;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.move.CaptureMove;
import micropolisj.gameplay.move.DisasterCaptureMove;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.move.KeywordMove;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.gameplay.move.RedoMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.move.UndoMove;
import micropolisj.gameplay.replay.ReplayException;
import micropolisj.gameplay.replay.ReplayForm;
import micropolisj.gameplay.replay.ReplayResult;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.RunReplayer;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.budget.BudgetForm;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Plays with every kind of move there is and replays what was noted after each year. */
class AllMovesReplayTest {

  private static final int QUARTER = 48 * 16 * 2 / 4;
  private static final int YEARS = 4;

  private static final PlayedTown PLAYED = new PlayedTown();
  private static final List<String> CITIES = new ArrayList<>();
  private static final List<RunState> RUNS = new ArrayList<>();
  private static final List<RunRecord> RECORDS = new ArrayList<>();
  private static final List<ReplayResult> REPLAYED = new ArrayList<>();

  @BeforeAll
  static void playAndReplay() throws ReplayException {
    for (int year = 0; year < YEARS; year++) {
      playOneYear(year);
      keep();
    }
    RunReplayer replayer = new RunReplayer(scenario -> InputStream.nullInputStream());
    for (RunRecord record : RECORDS) {
      REPLAYED.add(replayer.replay(record, () -> false));
    }
  }

  private static void playOneYear(int year) {
    int x = 10 + 18 * year;
    PLAYED.getTimelineOn().set(year != 1);
    build(x);
    PLAYED.preview(x + 8, 50);
    PLAYED.run(QUARTER);
    PLAYED.getTown().getTools().undo();
    spend(year);
    PLAYED.run(QUARTER);
    PLAYED.getTown().getTools().redo();
    choose(year);
    PLAYED.run(QUARTER);
    PLAYED.getTown().getActions().invoke(year % 2 == 0 ? Disaster.FIRE : Disaster.EARTHQUAKE);
    PLAYED.run(QUARTER);
  }

  private static void build(int x) {
    RecordedTown town = PLAYED.getTown();
    for (int y = 10; y < 80; y += 14) {
      town.use(MicropolisTool.BULLDOZER, x, y);
      town.use(MicropolisTool.RESIDENTIAL, x, y);
      town.getTools().apply(town.stroke(MicropolisTool.ROADS, x - 2, y + 3, x + 12, y + 3));
      town.getTools().apply(town.stroke(MicropolisTool.WIRE, x, y - 3, x + 6, y - 3));
    }
    town.use(MicropolisTool.POWERPLANT, x + 7, 90);
  }

  /** The budget window: changed, taken back and changed again, the loan and the key word. */
  private static void spend(int year) {
    BudgetForm budget = PLAYED.openBudget();
    budget.model().chooseTaxRate(3 + year);
    budget.model().fundRoads(50);
    budget.model().reset();
    budget.model().chooseTaxRate(9 + year);
    budget.model().fundPoliceStations(60 + year);
    budget.model().fundFireStations(70 + year);
    if (year == 0) {
      // one more than the credit allows
      for (int i = 0; i <= 10; i++) {
        budget.loan().borrow();
      }
    } else {
      budget.loan().repay();
    }
    // every fifth brings an earthquake
    for (int i = 0; i <= year * 2; i++) {
      PLAYED.typeKeyword();
    }
  }

  private static void choose(int year) {
    if (year % 2 == 0) {
      PLAYED.getTown().getActions().toggleAutoBulldoze();
    } else {
      PLAYED.getTown().getActions().toggleDisasters();
    }
  }

  private static void keep() {
    RunState run = PLAYED.getCity().getRun().getState().orElseThrow();
    RUNS.add(run);
    CITIES.add(ReplayForm.sha256Of(PLAYED.getCity()));
    RECORDS.add(
        new RunRecord(
            run.start(),
            null,
            run.seed(),
            run.id(),
            run.level(),
            run.mode(),
            run.rules(),
            PLAYED.getTown().logged(),
            PLAYED.getTown().getRecorder().getLog().orElseThrow().getFramesSinceLastMove()));
  }

  @Test
  void theNotedMovesGiveTheSameCityAfterEveryYear() {
    assertThat(REPLAYED).extracting(ReplayResult::citySha256).containsExactlyElementsOf(CITIES);
  }

  @Test
  void theNotedMovesGiveTheSameRunAfterEveryYear() {
    assertThat(REPLAYED).extracting(ReplayResult::run).containsExactlyElementsOf(RUNS);
  }

  @Test
  void theYearsHoldEveryKindOfMove() {
    assertThat(PLAYED.getTown().moves())
        .hasAtLeastOneElementOfType(ToolMove.class)
        .hasAtLeastOneElementOfType(UndoMove.class)
        .hasAtLeastOneElementOfType(RedoMove.class)
        .hasAtLeastOneElementOfType(OptionsMove.class)
        .hasAtLeastOneElementOfType(RatesMove.class)
        .hasAtLeastOneElementOfType(LoanMove.class)
        .hasAtLeastOneElementOfType(KeywordMove.class)
        .hasAtLeastOneElementOfType(DisasterMove.class)
        .hasAtLeastOneElementOfType(CaptureMove.class)
        .hasAtLeastOneElementOfType(DisasterCaptureMove.class);
  }
}
