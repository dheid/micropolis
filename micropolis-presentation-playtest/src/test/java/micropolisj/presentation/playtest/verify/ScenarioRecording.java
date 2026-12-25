package micropolisj.presentation.playtest.verify;

import java.io.IOException;
import micropolisj.gameplay.replay.RunRecord;

/**
 * The record of the scenario of Bern, which the shipped city wins when it is left alone, with its
 * streets calm after ten years. The run is saved and opened again twice on the way, and runs eleven
 * years in all.
 */
final class ScenarioRecording {

  private static final long FIRST_RELOAD_SEED = 21;
  private static final long SECOND_RELOAD_SEED = 22;
  private static final int YEARS_BEFORE_FIRST_RELOAD = 3;
  private static final int YEARS_BEFORE_SECOND_RELOAD = 4;
  private static final int YEARS_AFTER_SECOND_RELOAD = 4;

  private ScenarioRecording() {}

  static RunRecord record() throws IOException {
    PlayedCity city = Foundings.scenario();
    city.run(YEARS_BEFORE_FIRST_RELOAD * Runs.YEAR);
    city = city.reopened(FIRST_RELOAD_SEED);
    city.run(YEARS_BEFORE_SECOND_RELOAD * Runs.YEAR);
    city = city.reopened(SECOND_RELOAD_SEED);
    city.run(YEARS_AFTER_SECOND_RELOAD * Runs.YEAR);
    return city.record();
  }
}
