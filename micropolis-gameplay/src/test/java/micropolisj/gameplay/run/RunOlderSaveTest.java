package micropolisj.gameplay.run;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import org.junit.jupiter.api.Test;

/** A run whose city was opened from an older file. */
class RunOlderSaveTest {

  private final CityRun run = new CityRun(new Random(1));

  @Test
  void countsAsGoneBack() {
    run.begin(RunStates.after(5));

    run.openedOlderSave();

    assertThat(run.getState().orElseThrow().aids()).containsExactly(RunAid.WENT_BACK);
  }

  @Test
  void keepsItsYears() {
    run.begin(RunStates.after(5));

    run.openedOlderSave();

    assertThat(run.getState().orElseThrow().years()).hasSize(5);
  }

  @Test
  void isNotBegunByAnOlderFile() {
    run.openedOlderSave();

    assertThat(run.getState()).isEmpty();
  }
}
