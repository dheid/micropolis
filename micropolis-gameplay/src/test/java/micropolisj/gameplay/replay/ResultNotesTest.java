package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

import java.util.List;
import java.util.Set;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunYear;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class ResultNotesTest {

  private static final int START = 100;

  private final ResultNotes notes = new ResultNotes();

  private static RunState run(RunStart start, int years, RunAid... aids) {
    return new RunState(
        1,
        start,
        2,
        START,
        0,
        GameMode.MODERN,
        Set.of(),
        List.of(new RunYear(1, 1), new RunYear(2, 2)).subList(0, years),
        Set.of(aids),
        0);
  }

  @Test
  void countsTheWeeksToAPopulationSinceTheStartOfTheRun() {
    RunState run = run(RunStart.NEW_MAP, 0);

    notes.heard(MicropolisMessage.POP_10K_REACHED, run, START + 30, 0);

    assertThat(notes.result(run, "").weeksToPopulation())
        .containsExactly(
            entry(MicropolisMessage.POP_10K_REACHED, new ReplayedValue(30, /* aided= */ false)));
  }

  @Test
  void keepsTheFirstTimeAPopulationWasReached() {
    notes.heard(MicropolisMessage.POP_50K_REACHED, run(RunStart.CHALLENGE, 0), START + 30, 0);
    RunState aided = run(RunStart.CHALLENGE, 0, RunAid.FUNDS_KEYWORD);
    notes.heard(MicropolisMessage.POP_50K_REACHED, aided, START + 60, 0);

    assertThat(notes.result(aided, "").weeksToPopulation())
        .containsExactly(
            entry(MicropolisMessage.POP_50K_REACHED, new ReplayedValue(30, /* aided= */ false)));
  }

  @Test
  void countsNoRaceOnAMapOfTheWeek() {
    RunState run = run(RunStart.WEEKLY, 0);

    notes.heard(MicropolisMessage.POP_10K_REACHED, run, START + 30, 0);

    assertThat(notes.result(run, "").weeksToPopulation()).isEmpty();
  }

  @Test
  void notesThePointsOfAWonScenario() {
    RunState run = run(RunStart.SCENARIO, 0, RunAid.EASIER_LEVEL);

    notes.heard(MicropolisMessage.SCENARIO_WON, run, START + 30, 4321);

    assertThat(notes.result(run, "").scenarioWin())
        .isEqualTo(new ReplayedValue(4321, /* aided= */ true));
  }

  @Test
  void countsTheYearsClosedBeforeTheFirstAid() {
    notes.ranOn(run(RunStart.NEW_MAP, 1));
    RunState aided = run(RunStart.NEW_MAP, 2, RunAid.FUNDS_KEYWORD);
    notes.ranOn(aided);

    assertThat(notes.result(aided, "").unaidedYears()).isEqualTo(1);
  }
}
